package com.Pennuni1.Mazxik.domain.usecase

import com.Pennuni1.Mazxik.domain.model.DistrictType
import com.Pennuni1.Mazxik.domain.model.RouteBoard
import com.Pennuni1.Mazxik.domain.model.RunState
import com.Pennuni1.Mazxik.domain.model.neighboursOf

object RouteSolvabilityCheck {

    private const val NODE_BUDGET = 18000
    private const val MAX_DEPTH = 22

    fun isSolvable(board: RouteBoard): Boolean {
        val depots = board.depotIndices.size
        if (depots == 0) return false
        val start = RunState(
            districts = board.districts,
            hubIndex = board.hubIndex,
            vanIndex = board.hubIndex,
            wallet = board.startTokens,
            activeColor = board.startColor,
            visited = setOf(board.hubIndex)
        )
        return search(start, depots, 0, intArrayOf(NODE_BUDGET))
    }

    private fun search(run: RunState, depots: Int, depth: Int, budget: IntArray): Boolean {
        if (run.delivered.size >= depots) return true
        if (depth >= MAX_DEPTH || budget[0] <= 0) return false
        budget[0] -= 1
        for (candidate in ordered(run)) {
            val hop = ExecutePlanUseCase.resolve(run, candidate)
            if (hop.broken) continue
            if (search(hop.run, depots, depth + 1, budget)) return true
        }
        return false
    }

    private fun ordered(run: RunState): List<Int> =
        neighboursOf(run.vanIndex).sortedByDescending { score(run, it) }

    private fun score(run: RunState, index: Int): Int {
        val district = run.districts[index]
        return when {
            district.type == DistrictType.DEPOT &&
                !run.delivered.contains(index) &&
                district.demandColor == run.activeColor &&
                run.wallet >= district.demandAmount -> 100
            district.type == DistrictType.CHECKPOINT && !run.spent.contains(index) &&
                openDemands(run).contains(district.color) -> 70
            district.type == DistrictType.BOOST && !run.spent.contains(index) -> 50
            !run.visited.contains(index) && district.color == run.activeColor -> 40
            !run.visited.contains(index) && district.type != DistrictType.TOLL -> 15
            district.type == DistrictType.TOLL && !run.spent.contains(index) -> 0
            else -> 5
        }
    }

    private fun openDemands(run: RunState) = run.districts
        .filter { it.type == DistrictType.DEPOT && !run.delivered.contains(it.index) }
        .mapNotNull { it.demandColor }
        .toSet()
}
