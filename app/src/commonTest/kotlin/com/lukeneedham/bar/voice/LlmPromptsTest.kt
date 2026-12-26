package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.llm.LlmPrompts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LlmPromptsTest {
    private val prompt = LlmPrompts.routing

    @Test
    fun theModelIsToBeBrief() {
        assertTrue("Be brief" in prompt)
        assertTrue("one short sentence" in prompt)
    }

    @Test
    fun theModelIsToUseTheMetricSystem() {
        assertTrue("metric system" in prompt)
        assertTrue("kilometres" in prompt && "never miles" in prompt)
        assertTrue("degrees Celsius" in prompt && "never Fahrenheit" in prompt)
    }

    @Test
    fun theShippedRulesAreUsedUnlessTheSettingsHoldOtherText() {
        assertEquals(prompt, LlmPrompts.effective(""))
        assertEquals(prompt, LlmPrompts.effective("  \n "))
        assertEquals("Answer in French.", LlmPrompts.effective("Answer in French."))
    }

    @Test
    fun theModelStillCallsToolsForWhatTheyDo() {
        assertTrue("call that tool" in prompt)
    }
}
