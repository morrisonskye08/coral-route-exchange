package com.Pennuni1.Mazxik.domain.model

enum class StampId {
    QUAY_CRANE,
    TIDE_FERRY,
    SALT_MARKET,
    DOCK_LANTERN,
    SPICE_ROW,
    PAPER_ARCADE,
    COIN_BRIDGE,
    NIGHT_KIOSK,
    GLASS_TOWER,
    TRAM_SPIRAL,
    SKY_TERRACE,
    BEACON_HALL
}

enum class StampCondition {
    FIRST_ROUTE,
    FINISH_QUAY,
    FINISH_MARKET,
    FINISH_SKYLINE,
    CLAIM_ONE_MISSION,
    CLAIM_TWO_MISSIONS,
    CLAIM_FOUR_MISSIONS,
    CLAIM_SIX_MISSIONS,
    SCORE_FIVE_HUNDRED,
    SCORE_FIFTEEN_HUNDRED,
    STREAK_THREE,
    THREE_STARS
}

data class StampDef(
    val id: StampId,
    val theme: StageTheme,
    val condition: StampCondition
)
