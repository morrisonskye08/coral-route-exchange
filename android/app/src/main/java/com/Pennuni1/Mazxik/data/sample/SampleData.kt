package com.Pennuni1.Mazxik.data.sample

import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.District
import com.Pennuni1.Mazxik.domain.model.DistrictType
import com.Pennuni1.Mazxik.domain.model.ExchangeRate
import com.Pennuni1.Mazxik.domain.model.MissionKind
import com.Pennuni1.Mazxik.domain.model.RouteBoard
import com.Pennuni1.Mazxik.domain.model.StageConfig
import com.Pennuni1.Mazxik.domain.model.StageTheme
import com.Pennuni1.Mazxik.domain.model.StampCondition
import com.Pennuni1.Mazxik.domain.model.StampDef
import com.Pennuni1.Mazxik.domain.model.StampId
import com.Pennuni1.Mazxik.domain.model.TokenColor

object SampleData {

    val stages: List<StageConfig> = listOf(
        StageConfig(0, StageTheme.HARBOUR_QUAY, depots = 2, demandEach = 2, checkpoints = 2, tolls = 0, boosts = 2, timerSeconds = 75, startTokens = 3),
        StageConfig(1, StageTheme.HARBOUR_QUAY, depots = 2, demandEach = 2, checkpoints = 2, tolls = 1, boosts = 2, timerSeconds = 72, startTokens = 3),
        StageConfig(2, StageTheme.HARBOUR_QUAY, depots = 3, demandEach = 2, checkpoints = 2, tolls = 1, boosts = 2, timerSeconds = 70, startTokens = 3),
        StageConfig(3, StageTheme.MARKET_ROWS, depots = 3, demandEach = 3, checkpoints = 3, tolls = 1, boosts = 2, timerSeconds = 68, startTokens = 3),
        StageConfig(4, StageTheme.MARKET_ROWS, depots = 3, demandEach = 3, checkpoints = 3, tolls = 2, boosts = 1, timerSeconds = 64, startTokens = 2),
        StageConfig(5, StageTheme.MARKET_ROWS, depots = 3, demandEach = 3, checkpoints = 2, tolls = 2, boosts = 1, timerSeconds = 60, startTokens = 2),
        StageConfig(6, StageTheme.SKYLINE_MILE, depots = 4, demandEach = 3, checkpoints = 3, tolls = 2, boosts = 1, timerSeconds = 56, startTokens = 2),
        StageConfig(7, StageTheme.SKYLINE_MILE, depots = 4, demandEach = 4, checkpoints = 3, tolls = 3, boosts = 1, timerSeconds = 50, startTokens = 2),
        StageConfig(8, StageTheme.SKYLINE_MILE, depots = 4, demandEach = 4, checkpoints = 2, tolls = 3, boosts = 1, timerSeconds = 45, startTokens = 2)
    )

    val missionPool: List<MissionKind> = listOf(
        MissionKind.DELIVER_THREE,
        MissionKind.EXCHANGE_TWICE,
        MissionKind.FINISH_WITH_TIME,
        MissionKind.STREAK_THREE,
        MissionKind.NO_TOLL_ROUTE,
        MissionKind.COLLECT_TWELVE,
        MissionKind.THREE_STARS,
        MissionKind.SIX_HOP_DISPATCH,
        MissionKind.TWO_COLOUR_DELIVERY
    )

    val stamps: List<StampDef> = listOf(
        StampDef(StampId.QUAY_CRANE, StageTheme.HARBOUR_QUAY, StampCondition.FIRST_ROUTE),
        StampDef(StampId.TIDE_FERRY, StageTheme.HARBOUR_QUAY, StampCondition.CLAIM_ONE_MISSION),
        StampDef(StampId.SALT_MARKET, StageTheme.HARBOUR_QUAY, StampCondition.STREAK_THREE),
        StampDef(StampId.DOCK_LANTERN, StageTheme.HARBOUR_QUAY, StampCondition.FINISH_QUAY),
        StampDef(StampId.SPICE_ROW, StageTheme.MARKET_ROWS, StampCondition.SCORE_FIVE_HUNDRED),
        StampDef(StampId.PAPER_ARCADE, StageTheme.MARKET_ROWS, StampCondition.CLAIM_TWO_MISSIONS),
        StampDef(StampId.COIN_BRIDGE, StageTheme.MARKET_ROWS, StampCondition.THREE_STARS),
        StampDef(StampId.NIGHT_KIOSK, StageTheme.MARKET_ROWS, StampCondition.FINISH_MARKET),
        StampDef(StampId.GLASS_TOWER, StageTheme.SKYLINE_MILE, StampCondition.SCORE_FIFTEEN_HUNDRED),
        StampDef(StampId.TRAM_SPIRAL, StageTheme.SKYLINE_MILE, StampCondition.CLAIM_FOUR_MISSIONS),
        StampDef(StampId.SKY_TERRACE, StageTheme.SKYLINE_MILE, StampCondition.CLAIM_SIX_MISSIONS),
        StampDef(StampId.BEACON_HALL, StageTheme.SKYLINE_MILE, StampCondition.FINISH_SKYLINE)
    )

    private const val FALLBACK_TYPES =
        "..D.." +
        ".C.C." +
        "..H.." +
        ".B.B." +
        "..D.."

    private val fallbackColours: Map<StageTheme, String> = mapOf(
        StageTheme.HARBOUR_QUAY to
            "nccmn" +
            "mcccm" +
            "pcccp" +
            "mcccm" +
            "nmcmn",
        StageTheme.MARKET_ROWS to
            "mccnm" +
            "ncccn" +
            "mcccm" +
            "ncccn" +
            "pmcmp",
        StageTheme.SKYLINE_MILE to
            "pccnp" +
            "ncccn" +
            "mcccm" +
            "pcccp" +
            "nmcmn"
    )

    private val fallbackRates: Map<StageTheme, Pair<ExchangeRate, ExchangeRate>> = mapOf(
        StageTheme.HARBOUR_QUAY to Pair(ExchangeRate.RATE_1_1, ExchangeRate.RATE_1_1),
        StageTheme.MARKET_ROWS to Pair(ExchangeRate.RATE_1_1, ExchangeRate.RATE_3_2),
        StageTheme.SKYLINE_MILE to Pair(ExchangeRate.RATE_3_2, ExchangeRate.RATE_2_1)
    )

    private fun colourOf(code: Char): TokenColor = when (code) {
        'c' -> TokenColor.CORAL
        'n' -> TokenColor.NAVY
        'm' -> TokenColor.MINT
        else -> TokenColor.PEARL
    }

    fun fallbackBoard(config: StageConfig): RouteBoard {
        val colours = fallbackColours[config.theme] ?: fallbackColours.getValue(StageTheme.HARBOUR_QUAY)
        val rates = fallbackRates[config.theme] ?: fallbackRates.getValue(StageTheme.HARBOUR_QUAY)
        var checkpointSeen = 0
        val districts = (0 until GameConfig.CELLS).map { index ->
            val colour = colourOf(colours[index])
            when (FALLBACK_TYPES[index]) {
                'H' -> District(index, DistrictType.HUB, colour)
                'D' -> District(index, DistrictType.DEPOT, colour, TokenColor.CORAL, 1)
                'C' -> {
                    val rate = if (checkpointSeen == 0) rates.first else rates.second
                    checkpointSeen += 1
                    District(index, DistrictType.CHECKPOINT, colour, rate = rate)
                }
                'T' -> District(index, DistrictType.TOLL, colour)
                'B' -> District(index, DistrictType.BOOST, colour)
                else -> District(index, DistrictType.PLAIN, colour)
            }
        }
        return RouteBoard(
            districts = districts,
            hubIndex = FALLBACK_TYPES.indexOf('H'),
            startColor = TokenColor.CORAL,
            startTokens = config.startTokens + 1,
            seed = config.index.toLong(),
            fallback = true
        )
    }
}
