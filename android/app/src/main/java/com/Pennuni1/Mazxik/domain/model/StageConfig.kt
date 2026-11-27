package com.Pennuni1.Mazxik.domain.model

enum class StageTheme {
    HARBOUR_QUAY,
    MARKET_ROWS,
    SKYLINE_MILE
}

data class StageConfig(
    val index: Int,
    val theme: StageTheme,
    val depots: Int,
    val demandEach: Int,
    val checkpoints: Int,
    val tolls: Int,
    val boosts: Int,
    val timerSeconds: Int,
    val startTokens: Int
)
