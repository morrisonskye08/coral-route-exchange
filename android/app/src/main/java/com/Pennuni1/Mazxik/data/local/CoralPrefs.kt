package com.Pennuni1.Mazxik.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.domain.model.GameSettings
import com.Pennuni1.Mazxik.domain.model.PlayerProgress
import com.Pennuni1.Mazxik.domain.model.PlanningPace
import com.Pennuni1.Mazxik.domain.model.StampId

class CoralPrefs(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun readProgress(): PlayerProgress = PlayerProgress(
        bestScore = store.getInt(KEY_BEST_SCORE, 0),
        stagesUnlocked = store.getInt(KEY_STAGES_UNLOCKED, 1).coerceIn(1, GameConfig.STAGE_COUNT),
        stars = (0 until GameConfig.STAGE_COUNT).map { store.getInt(KEY_STAGE_STARS + it, 0) },
        lifetimeTokens = store.getInt(KEY_LIFETIME_TOKENS, 0),
        stamps = readStamps(),
        missionsClaimed = store.getInt(KEY_MISSIONS_CLAIMED, 0),
        missionOffsets = (0 until GameConfig.MISSION_SLOTS).map {
            store.getInt(KEY_MISSION_OFFSET + it, it)
        },
        missionProgress = (0 until GameConfig.MISSION_SLOTS).map {
            store.getInt(KEY_MISSION_PROGRESS + it, 0)
        },
        startTokenBonus = store.getInt(KEY_START_BONUS, 0),
        routesFinished = store.getInt(KEY_ROUTES_FINISHED, 0),
        bestStreak = store.getInt(KEY_BEST_STREAK, 0),
        currentStage = store.getInt(KEY_CURRENT_STAGE, 0).coerceIn(0, GameConfig.STAGE_COUNT - 1)
    )

    fun writeProgress(progress: PlayerProgress) {
        val editor = store.edit()
        editor.putInt(KEY_BEST_SCORE, progress.bestScore)
        editor.putInt(KEY_STAGES_UNLOCKED, progress.stagesUnlocked)
        progress.stars.forEachIndexed { index, value -> editor.putInt(KEY_STAGE_STARS + index, value) }
        editor.putInt(KEY_LIFETIME_TOKENS, progress.lifetimeTokens)
        editor.putStringSet(KEY_STAMPS, progress.stamps.map { it.name }.toSet())
        editor.putInt(KEY_MISSIONS_CLAIMED, progress.missionsClaimed)
        progress.missionOffsets.forEachIndexed { index, value ->
            editor.putInt(KEY_MISSION_OFFSET + index, value)
        }
        progress.missionProgress.forEachIndexed { index, value ->
            editor.putInt(KEY_MISSION_PROGRESS + index, value)
        }
        editor.putInt(KEY_START_BONUS, progress.startTokenBonus)
        editor.putInt(KEY_ROUTES_FINISHED, progress.routesFinished)
        editor.putInt(KEY_BEST_STREAK, progress.bestStreak)
        editor.putInt(KEY_CURRENT_STAGE, progress.currentStage)
        editor.apply()
    }

    fun readSettings(): GameSettings = GameSettings(
        routeHints = store.getBoolean(KEY_SETTING_HINTS, true),
        colourLabels = store.getBoolean(KEY_SETTING_LABELS, false),
        pace = readPace()
    )

    fun writeSettings(settings: GameSettings) {
        store.edit()
            .putBoolean(KEY_SETTING_HINTS, settings.routeHints)
            .putBoolean(KEY_SETTING_LABELS, settings.colourLabels)
            .putString(KEY_SETTING_PACE, settings.pace.name)
            .apply()
    }

    fun clearProgress() {
        val settings = readSettings()
        store.edit().clear().apply()
        writeSettings(settings)
    }

    private fun readStamps(): Set<StampId> {
        val stored = store.getStringSet(KEY_STAMPS, emptySet()).orEmpty()
        return stored.mapNotNull { name ->
            StampId.entries.firstOrNull { it.name == name }
        }.toSet()
    }

    private fun readPace(): PlanningPace {
        val stored = store.getString(KEY_SETTING_PACE, PlanningPace.STANDARD.name)
        return PlanningPace.entries.firstOrNull { it.name == stored } ?: PlanningPace.STANDARD
    }

    private companion object {
        const val FILE_NAME = "coral_route_exchange"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_STAGES_UNLOCKED = "stages_unlocked"
        const val KEY_STAGE_STARS = "stage_stars_"
        const val KEY_LIFETIME_TOKENS = "lifetime_tokens"
        const val KEY_STAMPS = "stamps_unlocked"
        const val KEY_MISSIONS_CLAIMED = "missions_claimed"
        const val KEY_MISSION_OFFSET = "mission_offset_"
        const val KEY_MISSION_PROGRESS = "mission_progress_"
        const val KEY_START_BONUS = "start_token_bonus"
        const val KEY_ROUTES_FINISHED = "routes_finished"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_CURRENT_STAGE = "current_stage"
        const val KEY_SETTING_HINTS = "setting_hints"
        const val KEY_SETTING_LABELS = "setting_labels"
        const val KEY_SETTING_PACE = "setting_pace"
    }
}
