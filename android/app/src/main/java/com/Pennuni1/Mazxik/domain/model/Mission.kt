package com.Pennuni1.Mazxik.domain.model

enum class MissionKind {
    DELIVER_THREE,
    EXCHANGE_TWICE,
    FINISH_WITH_TIME,
    STREAK_THREE,
    NO_TOLL_ROUTE,
    COLLECT_TWELVE,
    THREE_STARS,
    SIX_HOP_DISPATCH,
    TWO_COLOUR_DELIVERY
}

enum class MissionReward {
    STAMP,
    START_TOKENS
}

val MissionKind.target: Int
    get() = when (this) {
        MissionKind.DELIVER_THREE -> 3
        MissionKind.EXCHANGE_TWICE -> 2
        MissionKind.FINISH_WITH_TIME -> 25
        MissionKind.STREAK_THREE -> 3
        MissionKind.NO_TOLL_ROUTE -> 1
        MissionKind.COLLECT_TWELVE -> 12
        MissionKind.THREE_STARS -> 3
        MissionKind.SIX_HOP_DISPATCH -> 6
        MissionKind.TWO_COLOUR_DELIVERY -> 2
    }

val MissionKind.reward: MissionReward
    get() = when (this) {
        MissionKind.DELIVER_THREE,
        MissionKind.NO_TOLL_ROUTE,
        MissionKind.THREE_STARS,
        MissionKind.TWO_COLOUR_DELIVERY -> MissionReward.STAMP
        else -> MissionReward.START_TOKENS
    }

data class Mission(
    val slot: Int,
    val kind: MissionKind,
    val progress: Int
) {
    val target: Int get() = kind.target
    val claimable: Boolean get() = progress >= target
}
