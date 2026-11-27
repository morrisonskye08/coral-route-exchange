package com.Pennuni1.Mazxik.data.repository

import com.Pennuni1.Mazxik.data.local.CoralPrefs
import com.Pennuni1.Mazxik.domain.model.GameSettings
import com.Pennuni1.Mazxik.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(private val prefs: CoralPrefs) : SettingsRepository {

    private val state = MutableStateFlow(prefs.readSettings())

    override val settings: StateFlow<GameSettings> = state.asStateFlow()

    override fun update(transform: (GameSettings) -> GameSettings) {
        val next = transform(state.value)
        state.value = next
        prefs.writeSettings(next)
    }
}
