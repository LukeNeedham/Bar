package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.CapturingSpeaker
import com.lukeneedham.bar.voice.bike.CommandStage
import com.lukeneedham.bar.voice.bike.ExecutionOutcome
import com.lukeneedham.bar.voice.bike.ManualCommandRunner
import com.lukeneedham.bar.voice.bike.RunReport
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import com.lukeneedham.bar.voice.wishlist.WishlistAnswerParser
import com.lukeneedham.bar.voice.wishlist.WishlistAppMatcher
import com.lukeneedham.bar.voice.wishlist.WishlistFlow
import com.lukeneedham.bar.voice.wishlist.WishlistItemWriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ManualCommandRunnerTest {

    private class Setup(val rig: BikeModeTestRig) {
        val capture = CapturingSpeaker { resource, args -> "${resource.key}${args.joinToString(prefix = "(", postfix = ")")}" }
        val flow = WishlistFlow(
            rig.wishlistApps, WishlistAppMatcher(), WishlistItemWriter(rig.llm), rig.gateway, rig.wishlistLauncher, WishlistAnswerParser(), capture,
            pollMillis = 10, maxPolls = 3,
        )
        val runner = ManualCommandRunner(rig.executor, capture, rig.focus, rig.speaker, VoiceCommandParameters(), flow)
    }

    @Test
    fun aWishlistItemSaidWithTheAppIsAddedAtOnceAndTheQuestionIsTheNextStage() = runTest {
        val setup = Setup(BikeModeTestRig(backgroundScope))

        val report = setup.runner.carryOut(VoiceCommand.AddWishlistItem("lyric tutor show the back button in pink"), "")

        assertIs<RunReport.Ran>(report)
        assertEquals(CommandStage.WishlistAnswer, report.nextStage)
        assertEquals(ExecutionOutcome.Done, report.outcome)
        assertEquals("show the back button in pink", setup.rig.gateway.submitted.single().text)
        assertEquals(listOf("speak_wishlist_added(LyricTutor)"), report.said)
    }

    @Test
    fun anItemWithoutWordsWaitsForThemAndTheStagesAreCarriedOutOneByOne() = runTest {
        val setup = Setup(BikeModeTestRig(backgroundScope))

        val first = setup.runner.carryOut(VoiceCommand.AddWishlistItem("lyric tutor"), "")
        assertIs<RunReport.Ran>(first)
        assertEquals(CommandStage.WishlistItem, first.nextStage)
        assertEquals(ExecutionOutcome.WishlistNeedsItem, first.outcome)
        assertTrue(setup.rig.gateway.submitted.isEmpty())

        val item = setup.runner.carryOutStage("show the back button in pink")
        assertIs<RunReport.Ran>(item)
        assertEquals(listOf("heard" to "show the back button in pink"), item.parameters)
        assertEquals(CommandStage.WishlistAnswer, item.nextStage)
        assertEquals("LukeNeedham/LyricTutor", setup.rig.gateway.submitted.single().repo)

        val answer = setup.runner.carryOutStage("yes")
        assertIs<RunReport.Ran>(answer)
        assertNull(answer.nextStage)
        assertEquals(1, setup.rig.wishlistLauncher.started.size)
    }

    @Test
    fun aNewCommandDropsTheStageThatWaited() = runTest {
        val setup = Setup(BikeModeTestRig(backgroundScope))
        setup.runner.carryOut(VoiceCommand.AddWishlistItem("lyric tutor"), "")

        setup.runner.carryOut(VoiceCommand.PauseMusic, "")

        assertEquals(RunReport.Failed("No stage waits"), setup.runner.carryOutStage("show the back button in pink"))
        assertTrue(setup.rig.gateway.submitted.isEmpty())
    }

    @Test
    fun droppingTheStageLeavesNothingToCarryOut() = runTest {
        val setup = Setup(BikeModeTestRig(backgroundScope))
        setup.runner.carryOut(VoiceCommand.AddWishlistItem("lyric tutor"), "")

        setup.runner.dropStage()

        assertEquals(RunReport.Failed("No stage waits"), setup.runner.carryOutStage("show the back button in pink"))
    }
}
