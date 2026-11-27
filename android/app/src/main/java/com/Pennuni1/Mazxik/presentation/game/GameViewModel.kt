package com.Pennuni1.Mazxik.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.data.sample.SampleData
import com.Pennuni1.Mazxik.domain.model.GameSettings
import com.Pennuni1.Mazxik.domain.model.PlayerProgress
import com.Pennuni1.Mazxik.domain.model.RoundOutcome
import com.Pennuni1.Mazxik.domain.model.RoundSummary
import com.Pennuni1.Mazxik.domain.model.RunState
import com.Pennuni1.Mazxik.domain.model.StageConfig
import com.Pennuni1.Mazxik.domain.model.manhattan
import com.Pennuni1.Mazxik.domain.model.neighboursOf
import com.Pennuni1.Mazxik.domain.model.stageSeconds
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import com.Pennuni1.Mazxik.domain.repository.SessionRepository
import com.Pennuni1.Mazxik.domain.repository.SettingsRepository
import com.Pennuni1.Mazxik.domain.usecase.AutoPlanUseCase
import com.Pennuni1.Mazxik.domain.usecase.EvaluateMissionsUseCase
import com.Pennuni1.Mazxik.domain.usecase.ExecutePlanUseCase
import com.Pennuni1.Mazxik.domain.usecase.RouteGenerator
import com.Pennuni1.Mazxik.domain.usecase.ScoreRoundUseCase
import com.Pennuni1.Mazxik.domain.usecase.UnlockStampsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val session: SessionRepository
) : ViewModel() {

    private val state = MutableStateFlow(GameUiState())
    private val finishedEvents = Channel<Unit>(Channel.BUFFERED)

    private var ticketSeen = -1
    private var timerJob: Job? = null
    private var runJob: Job? = null
    private var stage: StageConfig = SampleData.stages.first()
    private var options: GameSettings = GameSettings()

    val uiState: StateFlow<GameUiState> = state.asStateFlow()
    val finished: Flow<Unit> = finishedEvents.receiveAsFlow()

    init {
        viewModelScope.launch {
            settings.settings.collect { current ->
                options = current
                state.value = state.value.copy(
                    routeHints = current.routeHints,
                    colourLabels = current.colourLabels
                )
            }
        }
        viewModelScope.launch {
            session.routeTicket.collect { ticket ->
                if (ticket != ticketSeen) {
                    ticketSeen = ticket
                    startStage(session.requestedStage, session.attempt)
                }
            }
        }
    }

    fun tapDistrict(index: Int) {
        val current = state.value
        if (current.phase != GamePhase.PLANNING || current.paused || !current.ready) return
        if (current.plan.lastOrNull() == index) {
            applyPlan(current, current.plan.dropLast(1))
            return
        }
        if (current.plan.contains(index) || index == current.run.vanIndex) {
            reject(current, index)
            return
        }
        if (current.plan.size >= GameConfig.PLAN_MAX_HOPS) {
            state.value = current.copy(hint = GameHint.FULL)
            return
        }
        val head = current.plan.lastOrNull() ?: current.run.vanIndex
        val adjacent = neighboursOf(head).contains(index)
        val withinSafe = current.safeArmed && manhattan(head, index) <= GameConfig.SAFE_HOP_RANGE
        if (!adjacent && !withinSafe) {
            reject(current, index)
            return
        }
        val spentCharge = !adjacent && withinSafe
        val next = current.copy(
            safeArmed = if (spentCharge) false else current.safeArmed,
            safeCharges = if (spentCharge) current.safeCharges - 1 else current.safeCharges
        )
        applyPlan(next, current.plan + index)
    }

    fun undo() {
        val current = state.value
        if (!current.canUndo) return
        applyPlan(current, current.plan.dropLast(1))
    }

    fun armSafeHop() {
        val current = state.value
        if (current.phase != GamePhase.PLANNING || current.safeCharges <= 0 || current.paused) return
        state.value = current.copy(
            safeArmed = true,
            hint = GameHint.SAFE,
            reachable = reachableFrom(current.plan.lastOrNull() ?: current.run.vanIndex, current.plan, true)
        )
    }

    fun runPlan() {
        val current = state.value
        if (!current.canRun) return
        val legs = current.plan.ifEmpty { AutoPlanUseCase.suggest(current.run, 4) }
        if (legs.isEmpty()) return
        state.value = current.copy(
            phase = GamePhase.RUNNING,
            hint = GameHint.RUNNING,
            plan = legs,
            safeArmed = false,
            reachable = emptySet()
        )
        runJob?.cancel()
        runJob = viewModelScope.launch {
            var cursor = state.value.run.copy(
                longestDispatch = maxOf(state.value.run.longestDispatch, legs.size)
            )
            var stepIndex = 0
            for (target in legs) {
                delay(GameConfig.HOP_MS)
                stepIndex += 1
                val hop = ExecutePlanUseCase.resolve(cursor, target)
                cursor = hop.run
                val bonus = hop.boostSeconds
                state.value = state.value.copy(
                    run = cursor,
                    plan = legs.drop(stepIndex),
                    secondsLeft = (state.value.secondsLeft + bonus).coerceAtMost(state.value.totalSeconds + 30)
                )
                if (hop.broken) {
                    state.value = state.value.copy(
                        phase = GamePhase.ENDED,
                        stalledIndex = target,
                        plan = emptyList()
                    )
                    endRound(RoundOutcome.BROKEN, stepIndex)
                    return@launch
                }
                if (cursor.delivered.size >= state.value.parcelsTotal) {
                    state.value = state.value.copy(phase = GamePhase.ENDED, plan = emptyList())
                    endRound(RoundOutcome.COMPLETE, stepIndex)
                    return@launch
                }
            }
            val settled = state.value
            state.value = settled.copy(
                phase = GamePhase.PLANNING,
                hint = GameHint.PLAN,
                plan = emptyList(),
                planFee = 0,
                planGain = 0,
                reachable = reachableFrom(cursor.vanIndex, emptyList(), false)
            )
        }
    }

    fun setPaused(value: Boolean) {
        val current = state.value
        if (current.phase == GamePhase.ENDED) return
        state.value = current.copy(paused = value)
        if (value) {
            timerJob?.cancel()
            timerJob = null
        } else if (timerJob == null) {
            startTimer()
        }
    }

    fun pauseRound() {
        timerJob?.cancel()
        timerJob = null
        runJob?.cancel()
        runJob = null
    }

    private suspend fun startStage(stageIndex: Int, attempt: Int) {
        pauseRound()
        val safeIndex = stageIndex.coerceIn(0, SampleData.stages.lastIndex)
        stage = SampleData.stages[safeIndex]
        state.value = GameUiState(
            stageIndex = safeIndex,
            theme = stage.theme,
            routeHints = options.routeHints,
            colourLabels = options.colourLabels,
            ready = false
        )
        val config = stage
        val board = withContext(Dispatchers.Default) {
            RouteGenerator.generate(config, attempt) { SampleData.fallbackBoard(it) }
        }
        val bonus = progress.progress.value.startTokenBonus.coerceAtMost(MAX_START_BONUS)
        val seconds = stageSeconds(stage.timerSeconds, options.pace)
        val run = RunState(
            districts = board.districts,
            hubIndex = board.hubIndex,
            vanIndex = board.hubIndex,
            wallet = board.startTokens + bonus,
            activeColor = board.startColor,
            visited = setOf(board.hubIndex)
        )
        state.value = GameUiState(
            stageIndex = safeIndex,
            theme = stage.theme,
            run = run,
            plan = emptyList(),
            secondsLeft = seconds,
            totalSeconds = seconds,
            parcelsTotal = board.depotIndices.size,
            phase = GamePhase.PLANNING,
            hint = GameHint.PLAN,
            safeCharges = GameConfig.SAFE_HOP_CHARGES,
            reachable = reachableFrom(board.hubIndex, emptyList(), false, board.districts),
            routeHints = options.routeHints,
            colourLabels = options.colourLabels,
            ready = true
        )
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                val current = state.value
                if (current.phase == GamePhase.ENDED || current.paused || !current.ready) continue
                val left = current.secondsLeft - 1
                state.value = current.copy(secondsLeft = left.coerceAtLeast(0))
                if (left <= 0) {
                    state.value = state.value.copy(phase = GamePhase.ENDED, plan = emptyList())
                    runJob?.cancel()
                    endRound(RoundOutcome.EXPIRED, 0)
                    return@launch
                }
            }
        }
    }

    private companion object {
        const val MAX_START_BONUS = 3
    }

    private fun reject(current: GameUiState, index: Int) {
        state.value = current.copy(
            hint = GameHint.NOT_ADJACENT,
            rejectedIndex = index,
            secondsLeft = (current.secondsLeft - GameConfig.REJECT_TIME_PENALTY).coerceAtLeast(1)
        )
    }

    private fun applyPlan(base: GameUiState, plan: List<Int>) {
        var cursor = base.run
        var fee = 0
        var gain = 0
        for (target in plan) {
            val hop = ExecutePlanUseCase.resolve(cursor, target)
            if (hop.delta > 0) gain += hop.delta else fee -= hop.delta
            cursor = hop.run
        }
        val head = plan.lastOrNull() ?: base.run.vanIndex
        state.value = base.copy(
            plan = plan,
            planFee = fee,
            planGain = gain,
            hint = if (base.safeArmed) GameHint.SAFE else GameHint.PLAN,
            rejectedIndex = -1,
            reachable = reachableFrom(head, plan, base.safeArmed)
        )
    }

    private fun reachableFrom(
        head: Int,
        plan: List<Int>,
        safe: Boolean,
        districts: List<com.Pennuni1.Mazxik.domain.model.District> = state.value.run.districts
    ): Set<Int> {
        if (districts.isEmpty()) return emptySet()
        val base = if (safe) {
            districts.map { it.index }.filter { manhattan(head, it) in 1..GameConfig.SAFE_HOP_RANGE }
        } else {
            neighboursOf(head)
        }
        return base.filter { !plan.contains(it) }.toSet()
    }

    private suspend fun endRound(outcome: RoundOutcome, stallHop: Int) {
        timerJob?.cancel()
        timerJob = null
        delay(GameConfig.END_DELAY_MS)
        val current = state.value
        val summary = ScoreRoundUseCase.summarise(
            config = stage,
            run = current.run,
            outcome = outcome,
            secondsLeft = current.secondsLeft,
            totalSeconds = current.totalSeconds,
            parcelsTotal = current.parcelsTotal,
            settings = options
        ).copy(stallHop = stallHop)
        val stored = store(summary)
        session.publishSummary(stored)
        finishedEvents.send(Unit)
    }

    private fun store(summary: RoundSummary): RoundSummary {
        var completed: List<com.Pennuni1.Mazxik.domain.model.MissionKind> = emptyList()
        var earned: List<com.Pennuni1.Mazxik.domain.model.StampId> = emptyList()
        var unlockedNext = false
        progress.update { saved ->
            var next = advance(saved, summary)
            val missionResult = EvaluateMissionsUseCase.applyRound(next, SampleData.missionPool, summary)
            next = missionResult.first
            completed = missionResult.second
            val stampResult = UnlockStampsUseCase.apply(next, SampleData.stamps)
            next = stampResult.first
            earned = stampResult.second
            unlockedNext = next.stagesUnlocked > saved.stagesUnlocked
            next
        }
        return summary.copy(
            completedMissions = completed,
            newStamps = earned,
            nextStageUnlocked = unlockedNext
        )
    }

    private fun advance(saved: PlayerProgress, summary: RoundSummary): PlayerProgress {
        val stars = saved.stars.toMutableList()
        while (stars.size <= summary.stageIndex) stars.add(0)
        if (summary.stars > stars[summary.stageIndex]) stars[summary.stageIndex] = summary.stars
        val unlocked = if (summary.outcome == RoundOutcome.COMPLETE) {
            maxOf(saved.stagesUnlocked, (summary.stageIndex + 2).coerceAtMost(GameConfig.STAGE_COUNT))
        } else {
            saved.stagesUnlocked
        }
        val nextStage = if (summary.outcome == RoundOutcome.COMPLETE) {
            (summary.stageIndex + 1).coerceAtMost(unlocked - 1)
        } else {
            summary.stageIndex
        }
        return saved.copy(
            bestScore = maxOf(saved.bestScore, summary.score),
            stagesUnlocked = unlocked,
            stars = stars,
            lifetimeTokens = saved.lifetimeTokens + summary.tokensEarned,
            routesFinished = saved.routesFinished + 1,
            bestStreak = maxOf(saved.bestStreak, summary.bestStreak),
            currentStage = nextStage.coerceIn(0, GameConfig.STAGE_COUNT - 1)
        )
    }
}
