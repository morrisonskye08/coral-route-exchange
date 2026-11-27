package com.Pennuni1.Mazxik.domain.repository

import com.Pennuni1.Mazxik.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<GameSettings>
    fun update(transform: (GameSettings) -> GameSettings)
}
