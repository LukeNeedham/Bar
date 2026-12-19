package com.lukeneedham.bar.voice.platform

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import com.lukeneedham.bar.voice.dictation.FieldInserter
import com.lukeneedham.bar.voice.dictation.FieldRef
import com.lukeneedham.bar.voice.dictation.InsertMethod
import com.lukeneedham.bar.voice.dictation.InsertReceipt
import com.lukeneedham.bar.voice.dictation.InsertStrategy
import com.lukeneedham.bar.voice.dictation.TextSplicer
import com.lukeneedham.bar.voice.notes.ClipboardGateway
import com.lukeneedham.common.logger.Logger

/**
 * Types into the focused field of another app through the accessibility service, which is [attach]ed while it runs: Bar is not an
 * input method. The first way is paste, from the clipboard; if the field refuses it, the text is spliced and written back.
 */
class AccessibilityFieldInserter(private val clipboard: ClipboardGateway) : FieldInserter {

    private var finder: FocusedFieldFinder? = null

    fun attach(service: AccessibilityService) {
        finder = FocusedFieldFinder(service)
    }

    fun detach() {
        finder = null
    }

    override fun focusedField(): FieldRef? {
        val finder = finder ?: return null
        return finder.find()?.let(finder::refOf)
    }

    override fun insert(field: FieldRef, text: String): InsertReceipt? {
        val finder = finder ?: return null
        val node = finder.find()?.takeIf { finder.refOf(it) == field } ?: return null
        val before = finder.textOf(node)
        val selectionStart = node.textSelectionStart
        val selectionEnd = node.textSelectionEnd
        val spliced = TextSplicer.splice(before, selectionStart, selectionEnd, text)
        val start = if (selectionStart >= 0 && selectionEnd >= 0) minOf(selectionStart, selectionEnd, before.length) else before.length
        val method = InsertStrategy.run(
            paste = {
                clipboard.copy(text)
                node.performAction(AccessibilityNodeInfo.ACTION_PASTE)
            },
            setText = { writeText(node, spliced.text, spliced.cursor) },
        )
        Logger.i("Dictation inserted by $method", tag = "Dictation")
        if (method == null) return null
        node.refresh()
        val after = if (method == InsertMethod.SetText) spliced.text else finder.textOf(node)
        return InsertReceipt(field = field, before = before, after = after, start = start)
    }

    override fun undo(receipt: InsertReceipt): Boolean {
        val finder = finder ?: return false
        val node = finder.find()?.takeIf { finder.refOf(it) == receipt.field } ?: return false
        if (finder.textOf(node) != receipt.after) return false
        return writeText(node, receipt.before, receipt.start)
    }

    /** Writes [text] as the whole text of [node], with the cursor at [cursor]. */
    private fun writeText(node: AccessibilityNodeInfo, text: String, cursor: Int): Boolean {
        val arguments = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
        if (!node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) return false
        val selection = Bundle().apply {
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, cursor)
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, cursor)
        }
        node.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, selection)
        return true
    }
}
