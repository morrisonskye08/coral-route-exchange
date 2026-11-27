package com.Pennuni1.Mazxik.presentation.menu

import com.Pennuni1.Mazxik.domain.model.PlanningPace
import com.Pennuni1.Mazxik.domain.model.StageTheme

data class MenuUiState(
    val bestScore: Int = 0,
    val stagesUnlocked: Int = 1,
    val stageCount: Int = 9,
    val currentStage: Int = 0,
    val currentTheme: StageTheme = StageTheme.HARBOUR_QUAY,
    val lifetimeTokens: Int = 0,
    val stampsUnlocked: Int = 0,
    val stampsTotal: Int = 12,
    val missionsActive: Int = 3,
    val missionsClaimable: Int = 0,
    val pace: PlanningPace = PlanningPace.STANDARD,
    val firstRun: Boolean = true
)
