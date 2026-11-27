package com.Pennuni1.Mazxik.domain.model

enum class RoundOutcome {
    COMPLETE,
    BROKEN,
    EXPIRED
}

data class RoundSummary(
    val stageIndex: Int = 0,
    val theme: StageTheme = StageTheme.HARBOUR_QUAY,
    val outcome: RoundOutcome = RoundOutcome.EXPIRED,
    val score: Int = 0,
    val parcelsDelivered: Int = 0,
    val parcelsTotal: Int = 0,
    val tokensEarned: Int = 0,
    val secondsLeft: Int = 0,
    val totalSeconds: Int = 0,
    val stars: Int = 0,
    val stallHop: Int = 0,
    val bestStreak: Int = 0,
    val exchanges: Int = 0,
    val tollsPaid: Int = 0,
    val longestDispatch: Int = 0,
    val deliveredColors: Set<TokenColor> = emptySet(),
    val completedMissions: List<MissionKind> = emptyList(),
    val newStamps: List<StampId> = emptyList(),
    val nextStageUnlocked: Boolean = false
)
