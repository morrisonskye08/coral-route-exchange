package com.Pennuni1.Mazxik.presentation.game

import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.RunState
import com.Pennuni1.Mazxik.domain.model.StageTheme
import com.Pennuni1.Mazxik.domain.usecase.ExecutePlanUseCase

enum class GamePhase {
    PLANNING,
    RUNNING,
    ENDED
}

enum class GameHint {
    PLAN,
    NOT_ADJACENT,
    RUNNING,
    SAFE,
    FULL
}

data class GameUiState(
    val stageIndex: Int = 0,
    val theme: StageTheme = StageTheme.HARBOUR_QUAY,
    val run: RunState = RunState(),
    val plan: List<Int> = emptyList(),
    val secondsLeft: Int = 0,
    val totalSeconds: Int = 0,
    val parcelsTotal: Int = 0,
    val phase: GamePhase = GamePhase.PLANNING,
    val hint: GameHint = GameHint.PLAN,
    val safeCharges: Int = GameConfig.SAFE_HOP_CHARGES,
    val safeArmed: Boolean = false,
    val rejectedIndex: Int = -1,
    val stalledIndex: Int = -1,
    val reachable: Set<Int> = emptySet(),
    val planFee: Int = 0,
    val planGain: Int = 0,
    val routeHints: Boolean = true,
    val colourLabels: Boolean = false,
    val paused: Boolean = false,
    val ready: Boolean = false
) {
    val canRun: Boolean get() = ready && phase == GamePhase.PLANNING && !paused
    val canUndo: Boolean get() = plan.isNotEmpty() && phase == GamePhase.PLANNING
    val parcelsDelivered: Int get() = run.delivered.size
    val streakMultiplier: Int get() = ExecutePlanUseCase.streakMultiplier(run.streak)
}
