package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.contacts.ContactRepository
import com.lukeneedham.bar.nicknames.NicknameRepository
import com.lukeneedham.bar.nicknames.NicknameText
import com.lukeneedham.bar.voice.taste.TasteHintChooser
import com.lukeneedham.bar.voice.taste.TasteSource
import com.lukeneedham.bar.voice.wishlist.WishlistApps
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/**
 * The words that the speech engines are told to expect: the trigger words of the language model command (above all) and a few command
 * words come from the command book, the user's own names from the aliases and the app nicknames. Whisper takes them as its prompt, which
 * is short (about 224 tokens) and works better as a list of words than as sentences, so the list is capped and the most important words
 * come first: the book's hints of the first command (the trigger words), then the names (the aliases, the names of the saved contacts, the app nicknames and the names of the
 * user's apps, which the wishlist command needs spelt right), then the greetings, then the names of the user's own music (a few top artists
 * and songs, see [TasteHintChooser]), then the other command words. The music names only go to the speech engine, which for Whisper is a
 * hosted service: they are names only, a short list, and never part of what is sent to the language model.
 *
 * Hints bias the spelling and the vocabulary of a transcript; they do not force a match.
 */
class SpeechHints(
    private val settings: SettingsRepository,
    private val nicknames: NicknameRepository,
    private val scope: CoroutineScope,
    commandBookJson: String = CommandDefinitions.json,
    private val wishlistApps: WishlistApps? = null,
    private val taste: TasteSource? = null,
    private val tasteHints: TasteHintChooser = TasteHintChooser(),
    private val contacts: ContactRepository? = null,
) {
    private val book = Json.decodeFromString<CommandBookDto>(commandBookJson)

    /**
     * The hints as of the last [refresh], to start a listening at once (starting a listening cannot wait for the settings to load). Until the
     * first refresh has finished it holds the words of the command book only, with no names.
     */
    var latest: List<String> = order(names = emptyList(), music = emptyList())
        private set

    init {
        refreshSoon()
    }

    /** Loads the names again in the background, for the next listening: they change when the user edits the aliases or the nicknames. */
    fun refreshSoon() {
        // The lists of the user's music are fetched in the background (about once a day) and are used by the next listening after that
        taste?.let { source ->
            scope.launch {
                try {
                    source.refreshIfStale()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logger.e("Could not fetch the user's music", e, tag = "Voice")
                }
            }
        }
        scope.launch {
            try {
                refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Could not load the names for the speech hints", e, tag = "Voice")
            }
        }
    }

    /** The hints for one listening, most important first, with no word twice. Also becomes [latest]. */
    suspend fun refresh(): List<String> = order(names(), music()).also { latest = it }

    private fun order(names: List<String>, music: List<String>): List<String> {
        val triggers = book.commands.firstOrNull { it.action == CommandAction.askLlm }?.hints.orEmpty()
        val commandWords = book.commands.filter { it.action != CommandAction.askLlm }.flatMap { it.hints }
        val ordered = triggers + names + book.greetings + music + commandWords
        val seen = mutableSetOf<String>()
        val unique = ordered.map { it.trim() }.filter { it.isNotEmpty() && seen.add(it.lowercase()) }
        return capped(unique)
    }

    /** The names of the user's own music: nothing when the lists are not there (or the permission is missing). */
    private suspend fun music(): List<String> = taste?.let { tasteHints.choose(it.current()) }.orEmpty()

    private suspend fun names(): List<String> {
        val aliasNames = AliasBook.parse(settings.load().aliasesText).spokenNames
        // The full name and the first name of each contact: "message Abdul" is said with the first name
        val contactNames = contacts?.contacts?.first().orEmpty().flatMap { listOf(it.name, it.name.trim().substringBefore(' ')) }
        val appNames = nicknames.nicknames.first().values.flatMap { NicknameText.split(it) }
        // Read in the background, like the rest: a list that cannot be had now is tried again at the next refresh
        val ownApps = wishlistApps?.list().orEmpty().map { it.name }
        return aliasNames + contactNames + appNames + ownApps
    }

    private fun capped(words: List<String>): List<String> {
        val kept = mutableListOf<String>()
        var length = 0
        for (word in words) {
            if (kept.size >= maxWords) break
            // The word and the ", " that joins it to the one before
            if (length + word.length + 2 > maxCharacters) break
            kept += word
            length += word.length + 2
        }
        return kept
    }

    companion object {
        /** Words, not tokens: a rough bound that keeps the prompt of Whisper well under its limit of about 224 tokens. */
        const val maxWords = 40

        /** Characters of the joined list: about 4 per token, so this is about 125 of the 224 tokens. */
        const val maxCharacters = 500
    }
}
