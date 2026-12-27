package com.lukeneedham.bar.voice.wishlist

import com.lukeneedham.bar.voice.BikeModeTestRig
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.common.wishlist.WishlistRequestStatus
import com.lukeneedham.common.wishlist.WishlistText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class WishlistFlowTest {

    @Test
    fun anAppNamedAloneWaitsForTheDictation() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("lyric tutor")

        assertTrue(flow.isDictating)
        assertEquals(listOf(Phrase.WishlistDictate), rig.speaker.said)
        assertEquals(listOf<Any>("LyricTutor"), rig.speaker.args.single())
        assertEquals(1, rig.gateway.retries)
        assertTrue(rig.gateway.submitted.isEmpty())
    }

    @Test
    fun theDictationIsWrittenUpAddedAndTheQuestionIsAsked() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.llm.completion = "Pink back button\n\nShow the back button in pink."
        flow.begin("lyric tutor")
        flow.handle("i want it to show the back button in pink")

        val request = rig.gateway.submitted.single()
        assertEquals("LukeNeedham/LyricTutor", request.repo)
        assertEquals("Pink back button", request.title)
        assertEquals("Show the back button in pink.", request.text)
        assertEquals(listOf(Phrase.WishlistDictate, Phrase.WishlistAdded), rig.speaker.said)
        assertFalse(flow.isDictating)
        assertTrue(flow.hasPending)
    }

    @Test
    fun whatIsSaidAfterTheNameInTheSameBreathIsTheItem() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("lyric tutor i want it to show the back button in pink")

        assertEquals("i want it to show the back button in pink", rig.gateway.submitted.single().text)
        assertEquals(listOf(Phrase.WishlistAdded), rig.speaker.said)
    }

    @Test
    fun theTextThatTheModelGivesApartFromTheNameIsTheItemToo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("Lyric Tutor", "show the back button in pink")

        assertEquals("show the back button in pink", rig.gateway.submitted.single().text)
    }

    @Test
    fun yesOpensClaudeCodeOnTheItemWithItsPrompt() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("lyric tutor show the back button in pink")
        flow.handle("yes please")

        val prompt = WishlistText.prompt("LukeNeedham/LyricTutor", "show-the-back-button-in-pink.md")
        assertEquals(listOf(WishlistText.claudeUrl("LukeNeedham/LyricTutor", prompt) to prompt), rig.wishlistLauncher.started)
        assertEquals(Phrase.WishlistStarting, rig.speaker.said.last())
        assertFalse(flow.hasPending)
    }

    @Test
    fun noLeavesItOnTheWishlist() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("lyric tutor show the back button in pink")
        flow.handle("no")

        assertTrue(rig.wishlistLauncher.started.isEmpty())
        assertEquals(Phrase.WishlistLeft, rig.speaker.said.last())
        assertFalse(flow.hasPending)
    }

    @Test
    fun anAnswerThatIsNotUnderstoodIsHelpedOnceAndThenLetGo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("lyric tutor show the back button in pink")
        flow.handle("banana")
        assertTrue(flow.hasPending)
        assertEquals(Phrase.WishlistAnswerHelp, rig.speaker.said.last())

        flow.handle("banana")
        assertFalse(flow.hasPending)
        assertEquals(Phrase.WishlistLeft, rig.speaker.said.last())
    }

    @Test
    fun aFailureToOpenClaudeCodeIsSaid() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.wishlistLauncher.opens = false
        flow.begin("lyric tutor show the back button in pink")
        flow.handle("yes")

        assertEquals(Phrase.WishlistStartFailed, rig.speaker.said.last())
    }

    @Test
    fun theRequestIsAskedAboutUntilAppHubHasAddedIt() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.gateway.pendingAsks = 2
        flow.begin("lyric tutor show the back button in pink")

        assertEquals(listOf(Phrase.WishlistAdded), rig.speaker.said)
    }

    @Test
    fun aRequestThatAppHubHasNotTakenIsSavedOnThePhoneAndNoQuestionIsAsked() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.gateway.outcome = WishlistRequestStatus.Pending
        flow.begin("lyric tutor show the back button in pink")

        assertEquals(listOf(Phrase.WishlistQueued), rig.speaker.said)
        assertEquals(listOf<Any>("LyricTutor"), rig.speaker.args.single())
        assertFalse(flow.hasPending)
    }

    @Test
    fun aFailureIsSaidWithItsReason() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.gateway.outcome = WishlistRequestStatus.Failed
        rig.gateway.error = "Not an app of apps.json"
        flow.begin("lyric tutor show the back button in pink")

        assertEquals(listOf(Phrase.WishlistFailed), rig.speaker.said)
        assertEquals(listOf<Any>("Not an app of apps.json"), rig.speaker.args.single())
        assertFalse(flow.hasPending)
    }

    @Test
    fun aFailureWithNoReasonIsSaidToo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.gateway.outcome = WishlistRequestStatus.Failed
        flow.begin("lyric tutor show the back button in pink")

        assertEquals(listOf(Phrase.WishlistFailedNoReason), rig.speaker.said)
    }

    @Test
    fun aRequestThatCouldNotBeKeptIsSaid() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.gateway.submitFails = true
        flow.begin("lyric tutor show the back button in pink")

        assertEquals(listOf(Phrase.WishlistFailed), rig.speaker.said)
        assertFalse(flow.hasPending)
    }

    @Test
    fun anAppThatIsNotClearIsNotGuessed() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("tutor")

        assertEquals(listOf(Phrase.WishlistAppUnclear), rig.speaker.said)
        assertFalse(flow.hasPending)
        assertTrue(rig.gateway.submitted.isEmpty())
    }

    @Test
    fun anUnknownAppIsSaid() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("banana split")

        assertEquals(listOf(Phrase.WishlistAppUnknown), rig.speaker.said)
        assertEquals(listOf<Any>("banana split"), rig.speaker.args.single())
    }

    @Test
    fun noListOfAppsIsSaid() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        rig.wishlistApps.apps = null
        flow.begin("lyric tutor")

        assertEquals(listOf(Phrase.WishlistAppsFailed), rig.speaker.said)
        assertFalse(flow.hasPending)
    }

    @Test
    fun nothingHeardAsTheItemEndsTheFlow() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("lyric tutor")
        flow.handle(null)

        assertEquals(Phrase.NotUnderstood, rig.speaker.said.last())
        assertFalse(flow.hasPending)
        assertTrue(rig.gateway.submitted.isEmpty())
    }

    @Test
    fun discardDropsWhatWaits() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val flow = rig.wishlist
        flow.begin("lyric tutor")
        flow.discard()

        assertFalse(flow.hasPending)
        assertNull(rig.gateway.submitted.firstOrNull())
    }
}
