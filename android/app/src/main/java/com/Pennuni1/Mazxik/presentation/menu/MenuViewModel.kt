package com.Pennuni1.Mazxik.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.data.sample.SampleData
import com.Pennuni1.Mazxik.domain.model.PlayerProgress
import com.Pennuni1.Mazxik.domain.model.target
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import com.Pennuni1.Mazxik.domain.repository.SessionRepository
import com.Pennuni1.Mazxik.domain.repository.SettingsRepository
import com.Pennuni1.Mazxik.domain.usecase.EvaluateMissionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val session: SessionRepository
) : ViewModel() {

    private val state = MutableStateFlow(MenuUiState())

    val uiState: StateFlow<MenuUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(progress.progress, settings.settings) { saved, options ->
                compose(saved, options.pace)
            }.collect { next -> state.value = next }
        }
    }

    fun play() {
        session.requestRoute(state.value.currentStage)
    }

    private fun compose(
        saved: PlayerProgress,
        pace: com.Pennuni1.Mazxik.domain.model.PlanningPace
    ): MenuUiState {
        val stage = saved.currentStage.coerceIn(0, saved.stagesUnlocked - 1)
        val claimable = EvaluateMissionsUseCase
            .activeMissions(saved, SampleData.missionPool)
            .count { it.progress >= it.kind.target }
        return MenuUiState(
            bestScore = saved.bestScore,
            stagesUnlocked = saved.stagesUnlocked,
            stageCount = GameConfig.STAGE_COUNT,
            currentStage = stage,
            currentTheme = SampleData.stages[stage].theme,
            lifetimeTokens = saved.lifetimeTokens,
            stampsUnlocked = saved.stamps.size,
            stampsTotal = GameConfig.STAMP_COUNT,
            missionsActive = GameConfig.MISSION_SLOTS,
            missionsClaimable = claimable,
            pace = pace,
            firstRun = saved.firstRun
        )
    }
}
