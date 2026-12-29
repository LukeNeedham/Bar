package com.lukeneedham.bar.voice

import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.bar.contacts.ContactDevice
import com.lukeneedham.bar.contacts.PickResult
import com.lukeneedham.bar.contacts.SavedContact
import com.lukeneedham.bar.contacts.ui.ContactsError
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
        var phoneNow: Map<String, SavedContact> = emptyMap()
        override suspend fun refresh(contacts: List<SavedContact>): List<SavedContact> = contacts.map { phoneNow[it.number]?.copy(app = it.app) ?: it }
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
            assertEquals(ContactsError.PermissionDenied, viewModel.uiState.value.error)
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
            viewModel.onAppChange(abdul.key, ChatApp.WhatsApp)
            advanceUntilIdle()
            assertEquals(ChatApp.WhatsApp, viewModel.uiState.value.contacts.single().app)
            viewModel.onRemove(abdul.key.copy(app = ChatApp.WhatsApp))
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
            viewModel.onChat(abdul.key)
            viewModel.onCall(abdul.key)
            assertEquals(listOf(ChatLink(ChatApp.Signal, abdul.number)), chats.opened)
            assertEquals(listOf(ChatLink(ChatApp.Signal, abdul.number)), chats.called)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aNumberWithNoCountryCodeShowsAnErrorAndSavesNothing() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val (viewModel, _) = viewModel(FakeDevice(PickResult.NoCountryCode))
            viewModel.onAddContact()
            advanceUntilIdle()
            assertEquals(ContactsError.NoCountryCode, viewModel.uiState.value.error)
            assertTrue(viewModel.uiState.value.contacts.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun theSameNumberCanBeSavedInTwoAppsButNotTwiceInOne() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = BikeModeTestRig.FakeContactRepository()
            repository.save(abdul)
            repository.save(abdul.copy(name = "Abdul WhatsApp", app = ChatApp.WhatsApp))
            val (viewModel, _) = viewModel(FakeDevice(PickResult.Cancelled), repository)
            advanceUntilIdle()
            assertEquals(2, viewModel.uiState.value.contacts.size)
            assertEquals(listOf(setOf(ChatApp.WhatsApp), setOf(ChatApp.Signal)), viewModel.uiState.value.contacts.map { it.takenApps })
            viewModel.onAppChange(abdul.key, ChatApp.WhatsApp)
            advanceUntilIdle()
            assertEquals(ContactsError.AlreadySaved, viewModel.uiState.value.error)
            assertEquals(2, viewModel.uiState.value.contacts.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun theNameAndPhotoAreReadFromThePhoneAgainWhenThePageLoads() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = BikeModeTestRig.FakeContactRepository()
            repository.save(abdul)
            val device = FakeDevice(PickResult.Cancelled)
            device.phoneNow = mapOf(abdul.number to abdul.copy(name = "Abdul Q", photoPath = "new.jpg"))
            val (viewModel, _) = viewModel(device, repository)
            advanceUntilIdle()
            assertEquals(listOf("Abdul Q"), viewModel.uiState.value.contacts.map { it.name })
            assertEquals("new.jpg", repository.contacts.first().single().photoPath)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
