package com.Pennuni1.Mazxik.presentation.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.RoundSummary
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import com.Pennuni1.Mazxik.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ResultsUiState(
    val summary: RoundSummary = RoundSummary(),
    val bestScore: Int = 0,
    val newBest: Boolean = false,
    val nextStage: Int = -1
)

class ResultsViewModel(
    private val progress: ProgressRepository,
    private val session: SessionRepository
) : ViewModel() {

    private val state = MutableStateFlow(ResultsUiState())

    val uiState: StateFlow<ResultsUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(session.lastSummary, progress.progress) { summary, saved ->
                val round = summary ?: RoundSummary()
                val next = round.stageIndex + 1
                ResultsUiState(
                    summary = round,
                    bestScore = saved.bestScore,
                    newBest = round.score > 0 && round.score >= saved.bestScore,
                    nextStage = if (next < saved.stagesUnlocked && next < GameConfig.STAGE_COUNT) next else -1
                )
            }.collect { next -> state.value = next }
        }
    }

    fun playAgain() {
        session.requestRoute(state.value.summary.stageIndex)
    }

    fun nextRoute() {
        val next = state.value.nextStage
        if (next < 0) return
        progress.update { saved -> saved.copy(currentStage = next) }
        session.requestRoute(next)
    }
}
