package com.Pennuni1.Mazxik.domain.usecase

import com.Pennuni1.Mazxik.domain.model.DistrictType
import com.Pennuni1.Mazxik.domain.model.RunState
import com.Pennuni1.Mazxik.domain.model.neighboursOf

object AutoPlanUseCase {

    fun suggest(run: RunState, maxHops: Int): List<Int> {
        val legs = ArrayList<Int>(maxHops)
        var cursor = run
        repeat(maxHops) {
            val options = neighboursOf(cursor.vanIndex).filter { !legs.contains(it) }
            if (options.isEmpty()) return@repeat
            val safe = options.filter { !ExecutePlanUseCase.resolve(cursor, it).broken }
            val pool = if (safe.isNotEmpty()) safe else options
            val pick = pool.maxByOrNull { value(cursor, it) } ?: return@repeat
            if (safe.isEmpty() && legs.isNotEmpty()) return legs
            legs.add(pick)
            cursor = ExecutePlanUseCase.resolve(cursor, pick).run
        }
        return legs
    }

    fun value(run: RunState, index: Int): Int {
        val district = run.districts[index]
        val fresh = !run.visited.contains(index)
        val unspent = !run.spent.contains(index)
        return when {
            district.type == DistrictType.DEPOT &&
                !run.delivered.contains(index) &&
                district.demandColor == run.activeColor &&
                run.wallet >= district.demandAmount -> 120

            district.type == DistrictType.CHECKPOINT && unspent &&
                openDemands(run).contains(district.color) -> 80

            district.type == DistrictType.BOOST && unspent -> 55
            fresh && district.color == run.activeColor -> 45
            district.type == DistrictType.TOLL && unspent -> 0
            fresh -> 18
            else -> 8
        }
    }

    private fun openDemands(run: RunState): Set<com.Pennuni1.Mazxik.domain.model.TokenColor> = run.districts
        .filter { it.type == DistrictType.DEPOT && !run.delivered.contains(it.index) }
        .mapNotNull { it.demandColor }
        .toSet()
}
