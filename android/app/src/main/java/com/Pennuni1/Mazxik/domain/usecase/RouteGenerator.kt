package com.Pennuni1.Mazxik.domain.usecase

import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.District
import com.Pennuni1.Mazxik.domain.model.DistrictType
import com.Pennuni1.Mazxik.domain.model.ExchangeRate
import com.Pennuni1.Mazxik.domain.model.RouteBoard
import com.Pennuni1.Mazxik.domain.model.StageConfig
import com.Pennuni1.Mazxik.domain.model.TokenColor
import com.Pennuni1.Mazxik.domain.model.colOf
import com.Pennuni1.Mazxik.domain.model.manhattan
import com.Pennuni1.Mazxik.domain.model.rowOf
import kotlin.random.Random

object RouteGenerator {

    private const val MAX_ATTEMPTS = 20

    fun seedFor(stageIndex: Int, attempt: Int): Long =
        stageIndex.toLong() * 7919L xor (attempt.toLong() * 104729L)

    fun generate(
        config: StageConfig,
        attempt: Int,
        fallback: (StageConfig) -> RouteBoard
    ): RouteBoard {
        val seed = seedFor(config.index, attempt)
        for (pass in 0 until MAX_ATTEMPTS) {
            val board = place(config, Random(seed + pass * 7717L), seed)
            if (RouteSolvabilityCheck.isSolvable(board)) {
                return board
            }
        }
        return fallback(config)
    }

    private fun place(config: StageConfig, random: Random, seed: Long): RouteBoard {
        val centre = (0 until GameConfig.CELLS).filter {
            rowOf(it) in 1..GameConfig.ROWS - 2 && colOf(it) in 1..GameConfig.COLS - 2
        }
        val hub = centre.random(random)

        val free = (0 until GameConfig.CELLS).filter { it != hub }.shuffled(random).toMutableList()

        val depots = ArrayList<Int>(config.depots)
        var minDistance = 3
        while (depots.size < config.depots && minDistance >= 1) {
            for (candidate in free.toList()) {
                if (depots.size >= config.depots) break
                val farFromHub = manhattan(candidate, hub) >= minDistance
                val farFromDepots = depots.all { manhattan(candidate, it) >= minDistance }
                if (farFromHub && farFromDepots) {
                    depots.add(candidate)
                    free.remove(candidate)
                }
            }
            minDistance -= 1
        }

        val checkpoints = takeFrom(free, config.checkpoints)
        val tolls = takeFrom(free, config.tolls)
        val boosts = takeFrom(free, config.boosts)

        val palette = TokenColor.entries
        val demandColours = depots.map { palette[random.nextInt(palette.size)] }
        val startColor = demandColours.firstOrNull() ?: TokenColor.CORAL

        val colourBag = ArrayList<TokenColor>(GameConfig.CELLS)
        demandColours.forEach { colour ->
            repeat(config.demandEach + 2) { colourBag.add(colour) }
        }
        while (colourBag.size < GameConfig.CELLS) {
            colourBag.add(palette[random.nextInt(palette.size)])
        }
        colourBag.shuffle(random)

        val rates = ExchangeRate.entries
        val districts = (0 until GameConfig.CELLS).map { index ->
            val colour = colourBag[index]
            when {
                index == hub -> District(index, DistrictType.HUB, colour)
                depots.contains(index) -> District(
                    index = index,
                    type = DistrictType.DEPOT,
                    color = colour,
                    demandColor = demandColours[depots.indexOf(index)],
                    demandAmount = config.demandEach
                )
                checkpoints.contains(index) -> District(
                    index = index,
                    type = DistrictType.CHECKPOINT,
                    color = boothColour(checkpoints.indexOf(index), demandColours, colour),
                    rate = rates[random.nextInt(rates.size)]
                )
                tolls.contains(index) -> District(index, DistrictType.TOLL, colour)
                boosts.contains(index) -> District(index, DistrictType.BOOST, colour)
                else -> District(index, DistrictType.PLAIN, colour)
            }
        }

        return RouteBoard(
            districts = districts,
            hubIndex = hub,
            startColor = startColor,
            startTokens = config.startTokens,
            seed = seed
        )
    }

    private fun boothColour(slot: Int, demands: List<TokenColor>, fallback: TokenColor): TokenColor =
        if (demands.isEmpty()) fallback else demands[slot % demands.size]

    private fun takeFrom(pool: MutableList<Int>, count: Int): List<Int> {
        val taken = ArrayList<Int>(count)
        repeat(count) {
            if (pool.isNotEmpty()) {
                taken.add(pool.removeAt(pool.size - 1))
            }
        }
        return taken
    }
}
