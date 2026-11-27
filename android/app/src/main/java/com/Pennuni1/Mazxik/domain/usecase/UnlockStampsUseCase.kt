package com.Pennuni1.Mazxik.domain.usecase

import com.Pennuni1.Mazxik.domain.model.PlayerProgress
import com.Pennuni1.Mazxik.domain.model.StampCondition
import com.Pennuni1.Mazxik.domain.model.StampDef
import com.Pennuni1.Mazxik.domain.model.StampId

object UnlockStampsUseCase {

    fun satisfied(condition: StampCondition, progress: PlayerProgress): Boolean = when (condition) {
        StampCondition.FIRST_ROUTE -> progress.routesFinished >= 1
        StampCondition.FINISH_QUAY -> progress.stagesUnlocked > 3
        StampCondition.FINISH_MARKET -> progress.stagesUnlocked > 6
        StampCondition.FINISH_SKYLINE -> progress.stars.getOrElse(8) { 0 } >= 1
        StampCondition.CLAIM_ONE_MISSION -> progress.missionsClaimed >= 1
        StampCondition.CLAIM_TWO_MISSIONS -> progress.missionsClaimed >= 2
        StampCondition.CLAIM_FOUR_MISSIONS -> progress.missionsClaimed >= 4
        StampCondition.CLAIM_SIX_MISSIONS -> progress.missionsClaimed >= 6
        StampCondition.SCORE_FIVE_HUNDRED -> progress.bestScore >= 500
        StampCondition.SCORE_FIFTEEN_HUNDRED -> progress.bestScore >= 1500
        StampCondition.STREAK_THREE -> progress.bestStreak >= 3
        StampCondition.THREE_STARS -> progress.stars.any { it >= 3 }
    }

    fun apply(progress: PlayerProgress, catalogue: List<StampDef>): Pair<PlayerProgress, List<StampId>> {
        val earned = catalogue
            .filter { !progress.stamps.contains(it.id) && satisfied(it.condition, progress) }
            .map { it.id }
        if (earned.isEmpty()) return Pair(progress, emptyList())
        return Pair(progress.copy(stamps = progress.stamps + earned), earned)
    }
}
