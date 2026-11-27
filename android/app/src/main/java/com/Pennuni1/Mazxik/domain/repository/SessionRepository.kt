package com.Pennuni1.Mazxik.domain.repository

import com.Pennuni1.Mazxik.domain.model.RoundSummary
import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    val routeTicket: StateFlow<Int>
    val lastSummary: StateFlow<RoundSummary?>
    val requestedStage: Int
    val attempt: Int
    fun requestRoute(stageIndex: Int)
    fun publishSummary(summary: RoundSummary)
}
