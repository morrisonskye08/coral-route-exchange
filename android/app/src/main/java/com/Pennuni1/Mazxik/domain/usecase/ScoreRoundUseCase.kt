package com.Pennuni1.Mazxik.domain.usecase

import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.GameSettings
import com.Pennuni1.Mazxik.domain.model.RoundOutcome
import com.Pennuni1.Mazxik.domain.model.RoundSummary
import com.Pennuni1.Mazxik.domain.model.RunState
import com.Pennuni1.Mazxik.domain.model.StageConfig
import com.Pennuni1.Mazxik.domain.model.scoreFactor

object ScoreRoundUseCase {

    fun stars(outcome: RoundOutcome, secondsLeft: Int, totalSeconds: Int): Int {
        if (outcome != RoundOutcome.COMPLETE || totalSeconds <= 0) return 0
        val ratio = secondsLeft.toFloat() / totalSeconds.toFloat()
        return when {
            ratio >= 0.5f -> 3
            ratio >= 0.3f -> 2
            else -> 1
        }
    }

    fun summarise(
        config: StageConfig,
        run: RunState,
        outcome: RoundOutcome,
        secondsLeft: Int,
        totalSeconds: Int,
        parcelsTotal: Int,
        settings: GameSettings
    ): RoundSummary {
        val bonus = if (outcome == RoundOutcome.COMPLETE) {
            secondsLeft * GameConfig.TIME_BONUS_PER_SECOND
        } else {
            0
        }
        val raw = run.score + bonus
        val paced = (raw * settings.pace.scoreFactor).toInt()
        return RoundSummary(
            stageIndex = config.index,
            theme = config.theme,
            outcome = outcome,
            score = paced,
            parcelsDelivered = run.delivered.size,
            parcelsTotal = parcelsTotal,
            tokensEarned = run.tokensEarned,
            secondsLeft = secondsLeft,
            totalSeconds = totalSeconds,
            stars = stars(outcome, secondsLeft, totalSeconds),
            bestStreak = run.bestStreak,
            exchanges = run.exchanges,
            tollsPaid = run.tollsPaid,
            longestDispatch = run.longestDispatch,
            deliveredColors = run.deliveredColors
        )
    }
}
