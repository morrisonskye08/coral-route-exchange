package com.Pennuni1.Mazxik.domain.usecase

import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.Mission
import com.Pennuni1.Mazxik.domain.model.MissionKind
import com.Pennuni1.Mazxik.domain.model.PlayerProgress
import com.Pennuni1.Mazxik.domain.model.RoundOutcome
import com.Pennuni1.Mazxik.domain.model.RoundSummary
import com.Pennuni1.Mazxik.domain.model.TokenColor
import com.Pennuni1.Mazxik.domain.model.target

object EvaluateMissionsUseCase {

    fun activeMissions(progress: PlayerProgress, pool: List<MissionKind>): List<Mission> =
        (0 until GameConfig.MISSION_SLOTS).map { slot ->
            Mission(
                slot = slot,
                kind = kindFor(progress, pool, slot),
                progress = progress.missionProgress.getOrElse(slot) { 0 }
            )
        }

    fun kindFor(progress: PlayerProgress, pool: List<MissionKind>, slot: Int): MissionKind {
        val offset = progress.missionOffsets.getOrElse(slot) { slot }
        return pool[((offset % pool.size) + pool.size) % pool.size]
    }

    fun achieved(kind: MissionKind, summary: RoundSummary): Int = when (kind) {
        MissionKind.DELIVER_THREE -> summary.parcelsDelivered
        MissionKind.EXCHANGE_TWICE -> summary.exchanges
        MissionKind.FINISH_WITH_TIME ->
            if (summary.outcome == RoundOutcome.COMPLETE) summary.secondsLeft else 0
        MissionKind.STREAK_THREE -> summary.bestStreak
        MissionKind.NO_TOLL_ROUTE ->
            if (summary.outcome == RoundOutcome.COMPLETE && summary.tollsPaid == 0) 1 else 0
        MissionKind.COLLECT_TWELVE -> summary.tokensEarned
        MissionKind.THREE_STARS -> summary.stars
        MissionKind.SIX_HOP_DISPATCH -> summary.longestDispatch
        MissionKind.TWO_COLOUR_DELIVERY ->
            if (summary.deliveredColors.contains(TokenColor.MINT) &&
                summary.deliveredColors.contains(TokenColor.CORAL)
            ) {
                2
            } else {
                summary.deliveredColors.size.coerceAtMost(1)
            }
    }

    fun applyRound(
        progress: PlayerProgress,
        pool: List<MissionKind>,
        summary: RoundSummary
    ): Pair<PlayerProgress, List<MissionKind>> {
        val completed = ArrayList<MissionKind>()
        val updated = (0 until GameConfig.MISSION_SLOTS).map { slot ->
            val kind = kindFor(progress, pool, slot)
            val before = progress.missionProgress.getOrElse(slot) { 0 }
            val after = maxOf(before, achieved(kind, summary)).coerceAtMost(kind.target)
            if (before < kind.target && after >= kind.target) completed.add(kind)
            after
        }
        return Pair(progress.copy(missionProgress = updated), completed)
    }

    fun claim(progress: PlayerProgress, pool: List<MissionKind>, slot: Int): PlayerProgress {
        val kind = kindFor(progress, pool, slot)
        if (progress.missionProgress.getOrElse(slot) { 0 } < kind.target) return progress
        val offsets = progress.missionOffsets.toMutableList()
        while (offsets.size <= slot) offsets.add(offsets.size)
        offsets[slot] = offsets[slot] + GameConfig.MISSION_SLOTS
        val amounts = progress.missionProgress.toMutableList()
        while (amounts.size <= slot) amounts.add(0)
        amounts[slot] = 0
        return progress.copy(
            missionOffsets = offsets,
            missionProgress = amounts,
            missionsClaimed = progress.missionsClaimed + 1,
            startTokenBonus = progress.startTokenBonus + 1
        )
    }
}
