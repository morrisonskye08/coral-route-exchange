package com.Pennuni1.Mazxik.domain.model

data class RunState(
    val districts: List<District> = emptyList(),
    val hubIndex: Int = 0,
    val vanIndex: Int = 0,
    val wallet: Int = 0,
    val activeColor: TokenColor = TokenColor.CORAL,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val visited: Set<Int> = emptySet(),
    val spent: Set<Int> = emptySet(),
    val delivered: Set<Int> = emptySet(),
    val deliveredColors: Set<TokenColor> = emptySet(),
    val tokensEarned: Int = 0,
    val exchanges: Int = 0,
    val tollsPaid: Int = 0,
    val longestDispatch: Int = 0
)

data class HopResult(
    val run: RunState,
    val delta: Int,
    val broken: Boolean,
    val boostSeconds: Int,
    val delivery: Boolean
)
