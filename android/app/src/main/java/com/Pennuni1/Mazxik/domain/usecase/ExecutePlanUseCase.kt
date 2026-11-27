package com.Pennuni1.Mazxik.domain.usecase

import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.DistrictType
import com.Pennuni1.Mazxik.domain.model.HopResult
import com.Pennuni1.Mazxik.domain.model.RunState
import com.Pennuni1.Mazxik.domain.model.convert

object ExecutePlanUseCase {

    fun streakMultiplier(streak: Int): Int = when {
        streak >= GameConfig.STREAK_TIER_THREE -> 3
        streak >= GameConfig.STREAK_TIER_TWO -> 2
        else -> 1
    }

    fun resolve(run: RunState, target: Int): HopResult {
        val district = run.districts[target]
        val freshTile = !run.visited.contains(target)
        val unspent = !run.spent.contains(target)

        var wallet = run.wallet
        var colour = run.activeColor
        var streak = run.streak
        var score = run.score
        var tokensEarned = run.tokensEarned
        var exchanges = run.exchanges
        var tollsPaid = run.tollsPaid
        var delta = 0
        var boost = 0
        var delivery = false
        var handled = false
        val spent = run.spent.toMutableSet()
        val delivered = run.delivered.toMutableSet()
        val deliveredColors = run.deliveredColors.toMutableSet()

        when (district.type) {
            DistrictType.CHECKPOINT -> if (unspent) {
                val rate = district.rate
                colour = district.color
                wallet = rate?.convert(wallet) ?: wallet
                exchanges += 1
                spent.add(target)
                handled = true
            }
            DistrictType.BOOST -> if (unspent) {
                boost = GameConfig.BOOST_SECONDS
                spent.add(target)
                handled = true
            }
            DistrictType.TOLL -> if (unspent) {
                wallet -= GameConfig.TOLL_TOKENS
                delta = -GameConfig.TOLL_TOKENS
                tollsPaid += 1
                streak = 0
                spent.add(target)
                handled = true
            }
            DistrictType.DEPOT -> {
                val open = !delivered.contains(target)
                val matches = district.demandColor == colour
                if (open && matches && wallet >= district.demandAmount) {
                    wallet -= district.demandAmount
                    delta = -district.demandAmount
                    score += district.demandAmount * GameConfig.DELIVERY_POINTS * streakMultiplier(streak)
                    delivered.add(target)
                    deliveredColors.add(colour)
                    streak = 0
                    delivery = true
                    handled = true
                }
            }
            else -> handled = false
        }

        if (!handled && freshTile) {
            if (district.color == colour) {
                wallet += 1
                delta = 1
                streak += 1
                tokensEarned += 1
            } else {
                wallet -= 1
                delta = -1
                streak = 0
            }
        }

        val broken = wallet < 0
        if (wallet < 0) wallet = 0
        if (wallet > GameConfig.WALLET_CAP) wallet = GameConfig.WALLET_CAP

        val visited = run.visited.toMutableSet()
        visited.add(target)

        val next = run.copy(
            vanIndex = target,
            wallet = wallet,
            activeColor = colour,
            score = score,
            streak = streak,
            bestStreak = if (streak > run.bestStreak) streak else run.bestStreak,
            visited = visited,
            spent = spent,
            delivered = delivered,
            deliveredColors = deliveredColors,
            tokensEarned = tokensEarned,
            exchanges = exchanges,
            tollsPaid = tollsPaid
        )
        return HopResult(next, delta, broken, boost, delivery)
    }
}
