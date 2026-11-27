package com.Pennuni1.Mazxik.data.repository

import com.Pennuni1.Mazxik.domain.model.RoundSummary
import com.Pennuni1.Mazxik.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionRepositoryImpl : SessionRepository {

    private val ticket = MutableStateFlow(0)
    private val summaryState = MutableStateFlow<RoundSummary?>(null)

    private var stage = 0
    private var attemptCount = 0

    override val routeTicket: StateFlow<Int> = ticket.asStateFlow()

    override val lastSummary: StateFlow<RoundSummary?> = summaryState.asStateFlow()

    override val requestedStage: Int get() = stage

    override val attempt: Int get() = attemptCount

    override fun requestRoute(stageIndex: Int) {
        stage = stageIndex
        attemptCount += 1
        ticket.value = ticket.value + 1
    }

    override fun publishSummary(summary: RoundSummary) {
        summaryState.value = summary
    }
}
