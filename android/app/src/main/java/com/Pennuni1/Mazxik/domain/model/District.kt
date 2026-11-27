package com.Pennuni1.Mazxik.domain.model

enum class DistrictType {
    PLAIN,
    CHECKPOINT,
    DEPOT,
    TOLL,
    BOOST,
    HUB
}

enum class ExchangeRate {
    RATE_1_1,
    RATE_3_2,
    RATE_2_1
}

fun ExchangeRate.convert(amount: Int): Int = when (this) {
    ExchangeRate.RATE_1_1 -> amount
    ExchangeRate.RATE_3_2 -> (amount * 2 + 2) / 3
    ExchangeRate.RATE_2_1 -> (amount + 1) / 2
}

data class District(
    val index: Int,
    val type: DistrictType,
    val color: TokenColor,
    val demandColor: TokenColor? = null,
    val demandAmount: Int = 0,
    val rate: ExchangeRate? = null
)
