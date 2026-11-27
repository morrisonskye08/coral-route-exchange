package com.Pennuni1.Mazxik.presentation.levelmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Pennuni1.Mazxik.data.sample.SampleData
import com.Pennuni1.Mazxik.domain.model.PlanningPace
import com.Pennuni1.Mazxik.domain.model.StageTheme
import com.Pennuni1.Mazxik.domain.model.stageSeconds
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import com.Pennuni1.Mazxik.domain.repository.SessionRepository
import com.Pennuni1.Mazxik.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class StageCard(
    val index: Int,
    val theme: StageTheme,
    val depots: Int,
    val seconds: Int,
    val stars: Int,
    val unlocked: Boolean,
    val current: Boolean
)

data class LevelMapUiState(
    val cards: List<StageCard> = emptyList()
)

class LevelMapViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val session: SessionRepository
) : ViewModel() {

    private val state = MutableStateFlow(LevelMapUiState())

    val uiState: StateFlow<LevelMapUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(progress.progress, settings.settings) { saved, options ->
                LevelMapUiState(
                    cards = SampleData.stages.map { stage ->
                        StageCard(
                            index = stage.index,
                            theme = stage.theme,
                            depots = stage.depots,
                            seconds = paceSeconds(stage.timerSeconds, options.pace),
                            stars = saved.stars.getOrElse(stage.index) { 0 },
                            unlocked = stage.index < saved.stagesUnlocked,
                            current = stage.index == saved.currentStage
                        )
                    }
                )
            }.collect { next -> state.value = next }
        }
    }

    fun choose(index: Int) {
        val card = state.value.cards.getOrNull(index) ?: return
        if (!card.unlocked) return
        progress.update { saved -> saved.copy(currentStage = index) }
        session.requestRoute(index)
    }

    private fun paceSeconds(base: Int, pace: PlanningPace): Int = stageSeconds(base, pace)
}
