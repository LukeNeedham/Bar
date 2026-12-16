package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import com.lukeneedham.bar.voice.bike.CommandSheet
import com.lukeneedham.bar.voice.bike.CommandSheetBuilder
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CommandsViewModel(commandSheetBuilder: CommandSheetBuilder) : ViewModel() {

    private val _uiState = MutableStateFlow(sheet(commandSheetBuilder).let { CommandsUiState(items = it.items, politeWords = it.politeWords) })
    val uiState: StateFlow<CommandsUiState> = _uiState.asStateFlow()

    private fun sheet(builder: CommandSheetBuilder) = try {
        builder.build()
    } catch (e: Exception) {
        Logger.e("The command book could not be read", e, tag = "BikeMode")
        CommandSheet(items = emptyList(), politeWords = emptyList())
    }
}
