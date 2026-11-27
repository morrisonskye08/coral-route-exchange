package com.Pennuni1.Mazxik.domain.model

import com.Pennuni1.Mazxik.core.config.GameConfig

data class PlayerProgress(
    val bestScore: Int = 0,
    val stagesUnlocked: Int = 1,
    val stars: List<Int> = List(GameConfig.STAGE_COUNT) { 0 },
    val lifetimeTokens: Int = 0,
    val stamps: Set<StampId> = emptySet(),
    val missionsClaimed: Int = 0,
    val missionOffsets: List<Int> = listOf(0, 1, 2),
    val missionProgress: List<Int> = List(GameConfig.MISSION_SLOTS) { 0 },
    val startTokenBonus: Int = 0,
    val routesFinished: Int = 0,
    val bestStreak: Int = 0,
    val currentStage: Int = 0
) {
    val firstRun: Boolean get() = routesFinished == 0 && bestScore == 0
}
