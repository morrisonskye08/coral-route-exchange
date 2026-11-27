package com.Pennuni1.Mazxik.domain.model

import com.Pennuni1.Mazxik.core.config.GameConfig

data class RouteBoard(
    val districts: List<District>,
    val hubIndex: Int,
    val startColor: TokenColor,
    val startTokens: Int,
    val seed: Long,
    val fallback: Boolean = false
) {
    val depotIndices: List<Int> get() = districts.filter { it.type == DistrictType.DEPOT }.map { it.index }
}

fun rowOf(index: Int): Int = index / GameConfig.COLS

fun colOf(index: Int): Int = index % GameConfig.COLS

fun manhattan(a: Int, b: Int): Int {
    val dr = rowOf(a) - rowOf(b)
    val dc = colOf(a) - colOf(b)
    val ar = if (dr < 0) -dr else dr
    val ac = if (dc < 0) -dc else dc
    return ar + ac
}

fun neighboursOf(index: Int): List<Int> {
    val r = rowOf(index)
    val c = colOf(index)
    val out = ArrayList<Int>(4)
    if (r > 0) out.add(index - GameConfig.COLS)
    if (r < GameConfig.ROWS - 1) out.add(index + GameConfig.COLS)
    if (c > 0) out.add(index - 1)
    if (c < GameConfig.COLS - 1) out.add(index + 1)
    return out
}
