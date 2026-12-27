package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.taste.FakeTasteSource
import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteHintChooser
import com.lukeneedham.bar.voice.taste.TasteStatus
import com.lukeneedham.bar.voice.taste.TasteTrack
import com.lukeneedham.bar.voice.ui.MusicTasteViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

// Names without spaces: a test of commonTest also runs on the targets that do not allow them
@OptIn(ExperimentalCoroutinesApi::class)
class MusicTasteViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun theKeptListsAreShownAsLinesAndNothingIsFetchedByLooking() = runTest {
        val source = FakeTasteSource(
            MusicTaste(
                topArtists = listOf("Rosalía"),
                topTracks = listOf(TasteTrack("spotify:track:1", "Despechá", "Rosalía")),
                recentTracks = listOf(TasteTrack("spotify:track:2", "Odio", "")),
                status = TasteStatus.Ready,
            ),
        )
        val viewModel = MusicTasteViewModel(source, TasteHintChooser())
        settle()
        val state = viewModel.uiState.value
        assertEquals(listOf("Rosalía"), state.topArtists)
        assertEquals(listOf("Despechá - Rosalía"), state.topTracks)
        assertEquals(listOf("Odio"), state.recentTracks)
        assertEquals(0, source.refreshes)
    }

    @Test
    fun nothingKeptShowsEmptyListsAndNoAge() = runTest {
        val viewModel = MusicTasteViewModel(FakeTasteSource(), TasteHintChooser())
        settle()
        assertEquals(TasteStatus.Empty, viewModel.uiState.value.status)
        assertNull(viewModel.uiState.value.updatedHoursAgo)
    }

    @Test
    fun fetchingAgainAsksTheSourceOnceAndEnds() = runTest {
        val source = FakeTasteSource()
        val viewModel = MusicTasteViewModel(source, TasteHintChooser())
        settle()
        viewModel.onRefresh()
        settle()
        assertEquals(1, source.refreshes)
        assertEquals(false, viewModel.uiState.value.isRefreshing)
    }
}
