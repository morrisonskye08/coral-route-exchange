package com.Pennuni1.Mazxik.domain.model

enum class PlanningPace {
    RELAXED,
    STANDARD,
    EXPRESS
}

val PlanningPace.timerFactor: Float
    get() = when (this) {
        PlanningPace.RELAXED -> 1.25f
        PlanningPace.STANDARD -> 1.0f
        PlanningPace.EXPRESS -> 0.8f
    }

val PlanningPace.scoreFactor: Float
    get() = when (this) {
        PlanningPace.RELAXED -> 0.8f
        PlanningPace.STANDARD -> 1.0f
        PlanningPace.EXPRESS -> 1.3f
    }

data class GameSettings(
    val routeHints: Boolean = true,
    val colourLabels: Boolean = false,
    val pace: PlanningPace = PlanningPace.STANDARD
)

fun stageSeconds(base: Int, pace: PlanningPace): Int = (base * pace.timerFactor).toInt()
