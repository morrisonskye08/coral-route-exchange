package com.Pennuni1.Mazxik.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Pennuni1.Mazxik.data.sample.SampleData
import com.Pennuni1.Mazxik.domain.model.GameSettings
import com.Pennuni1.Mazxik.domain.model.PlanningPace
import com.Pennuni1.Mazxik.domain.model.stageSeconds
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import com.Pennuni1.Mazxik.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SettingsUiState(
    val options: GameSettings = GameSettings(),
    val previewStage: Int = 0,
    val previewSeconds: Int = 0
)

class SettingsViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val state = MutableStateFlow(SettingsUiState())

    val uiState: StateFlow<SettingsUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(settings.settings, progress.progress) { options, saved ->
                val stage = saved.currentStage.coerceIn(0, SampleData.stages.lastIndex)
                SettingsUiState(
                    options = options,
                    previewStage = stage,
                    previewSeconds = stageSeconds(SampleData.stages[stage].timerSeconds, options.pace)
                )
            }.collect { next -> state.value = next }
        }
    }

    fun toggleHints(value: Boolean) {
        settings.update { current -> current.copy(routeHints = value) }
    }

    fun toggleLabels(value: Boolean) {
        settings.update { current -> current.copy(colourLabels = value) }
    }

    fun choosePace(pace: PlanningPace) {
        settings.update { current -> current.copy(pace = pace) }
    }

    fun resetProgress() {
        progress.reset()
    }
}
