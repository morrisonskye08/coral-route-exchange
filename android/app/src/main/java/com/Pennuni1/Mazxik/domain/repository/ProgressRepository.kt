package com.Pennuni1.Mazxik.domain.repository

import com.Pennuni1.Mazxik.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<PlayerProgress>
    fun update(transform: (PlayerProgress) -> PlayerProgress)
    fun reset()
}
