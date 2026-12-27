package com.lukeneedham.bar.voice.wishlist

import com.lukeneedham.bar.voice.BikeModeTestRig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class WishlistItemWriterTest {

    private val llm = BikeModeTestRig.FakeLlm()
    private val writer = WishlistItemWriter(llm)

    @Test
    fun theModelsTitleAndTextAreTheItem() = runTest {
        llm.completion = "Pink back button\n\nShow the back button in pink.\n"
        val item = writer.write("i want it to show the back button in pink")
        assertEquals(WishlistItem("Pink back button", "Show the back button in pink."), item)
        assertEquals(listOf("i want it to show the back button in pink"), llm.completed)
    }

    @Test
    fun aTitleWithHeadingMarksQuotesOrALabelIsCleaned() = runTest {
        llm.completion = "## \"Title: Pink back button\"\n\n- Pink\n- Back button"
        assertEquals(WishlistItem("Pink back button", "- Pink\n- Back button"), writer.write("pink back button"))
    }

    @Test
    fun withNoModelTheWordsThemselvesAreTheItem() = runTest {
        llm.completion = null
        val item = writer.write("  Show the back button in pink, please. ")
        assertEquals(WishlistItem("Show the back button in pink", "Show the back button in pink, please."), item)
    }

    @Test
    fun anAnswerWithNoTextFallsBackToTheWords() = runTest {
        llm.completion = "Only a title"
        assertEquals(WishlistItem("dark mode", "dark mode"), writer.write("dark mode"))
    }
}
