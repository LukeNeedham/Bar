package com.lukeneedham.bar.voice

import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.bar.contacts.ContactDevice
import com.lukeneedham.bar.contacts.PickResult
import com.lukeneedham.bar.contacts.SavedContact
import com.lukeneedham.bar.contacts.ui.ContactsViewModel
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.ChatLink
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

class ContactsViewModelTest {

    private class FakeDevice(var result: PickResult) : ContactDevice {
        override suspend fun pick(): PickResult = result
        override suspend fun photo(path: String): ImageBitmap? = null
    }

    private val abdul = SavedContact("+447700900123", "Abdul Karim", ChatApp.Signal)

    private val chats = BikeModeTestRig.FakeChatLauncher()

    private fun viewModel(device: FakeDevice, repository: BikeModeTestRig.FakeContactRepository = BikeModeTestRig.FakeContactRepository()) =
        ContactsViewModel(repository, device, chats) to repository

    @Test
    fun aPickedContactIsSavedAndListed() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val (viewModel, repository) = viewModel(FakeDevice(PickResult.Picked(abdul)))
            viewModel.onAddContact()
            advanceUntilIdle()
            assertEquals(listOf(abdul), repository.contacts.first())
            assertEquals(listOf("Abdul Karim"), viewModel.uiState.value.contacts.map { it.name })
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aRefusedPermissionIsShownAndNothingIsSaved() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val (viewModel, _) = viewModel(FakeDevice(PickResult.PermissionDenied))
            viewModel.onAddContact()
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.permissionDenied)
            assertTrue(viewModel.uiState.value.contacts.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun theAppIsChangedAndTheContactRemoved() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val (viewModel, _) = viewModel(FakeDevice(PickResult.Picked(abdul)))
            viewModel.onAddContact()
            advanceUntilIdle()
            viewModel.onAppChange(abdul.number, ChatApp.WhatsApp)
            advanceUntilIdle()
            assertEquals(ChatApp.WhatsApp, viewModel.uiState.value.contacts.single().app)
            viewModel.onRemove(abdul.number)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.contacts.isNotEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun theChatAndTheCallOpenInTheAppOfTheContact() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val (viewModel, _) = viewModel(FakeDevice(PickResult.Picked(abdul)))
            viewModel.onAddContact()
            advanceUntilIdle()
            viewModel.onChat(abdul.number)
            viewModel.onCall(abdul.number)
            assertEquals(listOf(ChatLink(ChatApp.Signal, abdul.number)), chats.opened)
            assertEquals(listOf(ChatLink(ChatApp.Signal, abdul.number)), chats.called)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
