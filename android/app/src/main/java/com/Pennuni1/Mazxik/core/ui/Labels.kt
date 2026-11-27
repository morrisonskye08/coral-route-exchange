package com.Pennuni1.Mazxik.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.domain.model.DistrictType
import com.Pennuni1.Mazxik.domain.model.MissionKind
import com.Pennuni1.Mazxik.domain.model.MissionReward
import com.Pennuni1.Mazxik.domain.model.PlanningPace
import com.Pennuni1.Mazxik.domain.model.StageTheme
import com.Pennuni1.Mazxik.domain.model.StampCondition
import com.Pennuni1.Mazxik.domain.model.StampId
import com.Pennuni1.Mazxik.domain.model.TokenColor

@Composable
fun themeName(theme: StageTheme): String = stringResource(
    when (theme) {
        StageTheme.HARBOUR_QUAY -> R.string.theme_harbour
        StageTheme.MARKET_ROWS -> R.string.theme_market
        StageTheme.SKYLINE_MILE -> R.string.theme_skyline
    }
)

@Composable
fun paceName(pace: PlanningPace): String = stringResource(
    when (pace) {
        PlanningPace.RELAXED -> R.string.pace_relaxed
        PlanningPace.STANDARD -> R.string.pace_standard
        PlanningPace.EXPRESS -> R.string.pace_express
    }
)

@Composable
fun colorName(color: TokenColor): String = stringResource(
    when (color) {
        TokenColor.CORAL -> R.string.color_coral
        TokenColor.NAVY -> R.string.color_navy
        TokenColor.MINT -> R.string.color_mint
        TokenColor.PEARL -> R.string.color_pearl
    }
)

@Composable
fun colorLetter(color: TokenColor): String = stringResource(
    when (color) {
        TokenColor.CORAL -> R.string.letter_coral
        TokenColor.NAVY -> R.string.letter_navy
        TokenColor.MINT -> R.string.letter_mint
        TokenColor.PEARL -> R.string.letter_pearl
    }
)

@Composable
fun districtName(type: DistrictType): String = stringResource(
    when (type) {
        DistrictType.PLAIN -> R.string.district_plain
        DistrictType.CHECKPOINT -> R.string.district_checkpoint
        DistrictType.DEPOT -> R.string.district_depot
        DistrictType.TOLL -> R.string.district_toll
        DistrictType.BOOST -> R.string.district_boost
        DistrictType.HUB -> R.string.district_hub
    }
)

@Composable
fun missionText(kind: MissionKind): String = stringResource(
    when (kind) {
        MissionKind.DELIVER_THREE -> R.string.mission_deliver_three
        MissionKind.EXCHANGE_TWICE -> R.string.mission_exchange_twice
        MissionKind.FINISH_WITH_TIME -> R.string.mission_finish_with_time
        MissionKind.STREAK_THREE -> R.string.mission_streak_three
        MissionKind.NO_TOLL_ROUTE -> R.string.mission_no_toll
        MissionKind.COLLECT_TWELVE -> R.string.mission_collect_twelve
        MissionKind.THREE_STARS -> R.string.mission_three_stars
        MissionKind.SIX_HOP_DISPATCH -> R.string.mission_six_hop
        MissionKind.TWO_COLOUR_DELIVERY -> R.string.mission_two_colour
    }
)

@Composable
fun rewardText(reward: MissionReward): String = stringResource(
    when (reward) {
        MissionReward.STAMP -> R.string.mission_reward_stamp
        MissionReward.START_TOKENS -> R.string.mission_reward_tokens
    }
)

@Composable
fun stampName(id: StampId): String = stringResource(
    when (id) {
        StampId.QUAY_CRANE -> R.string.stamp_quay_crane
        StampId.TIDE_FERRY -> R.string.stamp_tide_ferry
        StampId.SALT_MARKET -> R.string.stamp_salt_market
        StampId.DOCK_LANTERN -> R.string.stamp_dock_lantern
        StampId.SPICE_ROW -> R.string.stamp_spice_row
        StampId.PAPER_ARCADE -> R.string.stamp_paper_arcade
        StampId.COIN_BRIDGE -> R.string.stamp_coin_bridge
        StampId.NIGHT_KIOSK -> R.string.stamp_night_kiosk
        StampId.GLASS_TOWER -> R.string.stamp_glass_tower
        StampId.TRAM_SPIRAL -> R.string.stamp_tram_spiral
        StampId.SKY_TERRACE -> R.string.stamp_sky_terrace
        StampId.BEACON_HALL -> R.string.stamp_beacon_hall
    }
)

@Composable
fun conditionText(condition: StampCondition): String = stringResource(
    when (condition) {
        StampCondition.FIRST_ROUTE -> R.string.cond_first_route
        StampCondition.FINISH_QUAY -> R.string.cond_finish_quay
        StampCondition.FINISH_MARKET -> R.string.cond_finish_market
        StampCondition.FINISH_SKYLINE -> R.string.cond_finish_skyline
        StampCondition.CLAIM_ONE_MISSION -> R.string.cond_claim_one
        StampCondition.CLAIM_TWO_MISSIONS -> R.string.cond_claim_two
        StampCondition.CLAIM_FOUR_MISSIONS -> R.string.cond_claim_four
        StampCondition.CLAIM_SIX_MISSIONS -> R.string.cond_claim_six
        StampCondition.SCORE_FIVE_HUNDRED -> R.string.cond_score_500
        StampCondition.SCORE_FIFTEEN_HUNDRED -> R.string.cond_score_1500
        StampCondition.STREAK_THREE -> R.string.cond_streak_three
        StampCondition.THREE_STARS -> R.string.cond_three_stars
    }
)
