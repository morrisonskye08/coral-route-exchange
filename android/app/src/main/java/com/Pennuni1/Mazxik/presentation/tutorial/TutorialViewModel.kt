package com.Pennuni1.Mazxik.presentation.tutorial

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TutorialUiState(
    val step: Int = 0,
    val total: Int = 4
) {
    val isFirst: Boolean get() = step == 0
    val isLast: Boolean get() = step == total - 1
}

class TutorialViewModel : ViewModel() {

    private val state = MutableStateFlow(TutorialUiState())

    val uiState: StateFlow<TutorialUiState> = state.asStateFlow()

    fun next() {
        val current = state.value
        if (current.isLast) return
        state.value = current.copy(step = current.step + 1)
    }

    fun back() {
        val current = state.value
        if (current.isFirst) return
        state.value = current.copy(step = current.step - 1)
    }

    fun restart() {
        state.value = TutorialUiState()
    }
}
