package com.Pennuni1.Mazxik.data.repository

import com.Pennuni1.Mazxik.data.local.CoralPrefs
import com.Pennuni1.Mazxik.domain.model.PlayerProgress
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(private val prefs: CoralPrefs) : ProgressRepository {

    private val state = MutableStateFlow(prefs.readProgress())

    override val progress: StateFlow<PlayerProgress> = state.asStateFlow()

    override fun update(transform: (PlayerProgress) -> PlayerProgress) {
        val next = transform(state.value)
        state.value = next
        prefs.writeProgress(next)
    }

    override fun reset() {
        prefs.clearProgress()
        state.value = prefs.readProgress()
    }
}
