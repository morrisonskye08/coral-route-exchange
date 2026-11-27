package com.Pennuni1.Mazxik.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.di.AppViewModelFactory
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.GameCanvasBottom
import com.Pennuni1.Mazxik.core.theme.GameCanvasTop
import com.Pennuni1.Mazxik.core.theme.LineBorder
import com.Pennuni1.Mazxik.core.theme.MintTertiary
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.core.theme.TextMuted
import com.Pennuni1.Mazxik.core.theme.TextSecondary
import com.Pennuni1.Mazxik.core.ui.PrimaryButton
import com.Pennuni1.Mazxik.core.ui.RouteHeader
import com.Pennuni1.Mazxik.core.ui.ScreenBackground
import com.Pennuni1.Mazxik.core.ui.SecondaryButton
import com.Pennuni1.Mazxik.core.ui.TokenCoin
import com.Pennuni1.Mazxik.core.ui.colorName
import com.Pennuni1.Mazxik.core.ui.themeName
import com.Pennuni1.Mazxik.core.ui.tokenFill
import com.Pennuni1.Mazxik.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    onFinished: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = AppViewModelFactory.instance)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pauseOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.finished.collect { onFinished() }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.pauseRound() }
    }

    GameContent(
        state = state,
        onTap = viewModel::tapDistrict,
        onRun = viewModel::runPlan,
        onUndo = viewModel::undo,
        onSafeHop = viewModel::armSafeHop,
        onBack = onMenu,
        onPause = {
            pauseOpen = true
            viewModel.setPaused(true)
        }
    )

    if (pauseOpen) {
        PauseDialog(
            onResume = {
                pauseOpen = false
                viewModel.setPaused(false)
            },
            onMenu = {
                pauseOpen = false
                onMenu()
            }
        )
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onTap: (Int) -> Unit,
    onRun: () -> Unit,
    onUndo: () -> Unit,
    onSafeHop: () -> Unit,
    onBack: () -> Unit,
    onPause: () -> Unit
) {
    ScreenBackground(
        brush = Brush.verticalGradient(listOf(GameCanvasTop, GameCanvasBottom)),
        imageAlpha = 0.10f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            RouteHeader(
                title = stringResource(R.string.game_stage, state.stageIndex + 1),
                subtitle = themeName(state.theme),
                backDescription = stringResource(R.string.game_back_desc),
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onPause, modifier = Modifier.size(48.dp)) {
                        Image(
                            painter = painterResource(R.drawable.icon_pause),
                            contentDescription = stringResource(R.string.game_pause_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            )

            Text(
                text = stringResource(hintText(state)),
                style = MaterialTheme.typography.labelSmall,
                color = if (state.hint == GameHint.NOT_ADJACENT) CoralPrimary else TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val limit = listOf(maxWidth - 24.dp, maxHeight - 8.dp, 320.dp).minOrNull() ?: 240.dp
                    RouteBoardView(
                        state = state,
                        boardWidth = limit,
                        onTap = onTap,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Text(
                text = planLine(state),
                style = MaterialTheme.typography.labelSmall,
                color = if (state.planFee > state.run.wallet) CoralPrimary else TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            )

            StatStrip(state = state)

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrimaryButton(
                    text = stringResource(R.string.cta_go),
                    onClick = onRun,
                    icon = painterResource(R.drawable.ic_play),
                    enabled = state.canRun,
                    height = 58.dp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_undo),
                        onClick = onUndo,
                        enabled = state.canUndo,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.cta_safe_hop, state.safeCharges),
                        onClick = onSafeHop,
                        enabled = state.safeCharges > 0 && state.phase == GamePhase.PLANNING,
                        height = 48.dp,
                        accent = MintTertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatStrip(state: GameUiState) {
    val multiplier = state.streakMultiplier
    val walletState = stringResource(
        R.string.game_wallet_state,
        state.run.wallet,
        colorName(state.run.activeColor)
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = SurfacePearl.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatCell(
                label = stringResource(R.string.game_timer),
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                Text(
                    text = stringResource(
                        R.string.game_timer_value,
                        state.secondsLeft / 60,
                        state.secondsLeft % 60
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.secondsLeft <= 20) CoralPrimary else NavyDeep
                )
            }
            CellSplit()
            StatCell(
                label = stringResource(R.string.game_wallet),
                modifier = Modifier
                    .weight(1f)
                    .semantics { stateDescription = walletState }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TokenCoin(color = state.run.activeColor, size = 16.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = state.run.wallet.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = tokenFill(state.run.activeColor).takeIf {
                            state.run.activeColor != com.Pennuni1.Mazxik.domain.model.TokenColor.PEARL
                        } ?: NavyAccent
                    )
                }
            }
            CellSplit()
            StatCell(
                label = stringResource(R.string.game_score),
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                Text(
                    text = state.run.score.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyAccent
                )
            }
            if (multiplier > 1) {
                CellSplit()
                StatCell(
                    label = stringResource(R.string.game_streak),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.game_streak_value, multiplier),
                        style = MaterialTheme.typography.titleMedium,
                        color = MintTertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        value()
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Composable
private fun CellSplit() {
    Spacer(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(LineBorder.copy(alpha = 0.45f))
    )
}

private fun hintText(state: GameUiState): Int = when (state.hint) {
    GameHint.PLAN -> R.string.game_hint_plan
    GameHint.NOT_ADJACENT -> R.string.game_hint_not_adjacent
    GameHint.RUNNING -> R.string.game_hint_running
    GameHint.SAFE -> R.string.game_hint_safe
    GameHint.FULL -> R.string.game_hint_full
}

@Composable
private fun planLine(state: GameUiState): String = if (state.plan.isEmpty()) {
    stringResource(R.string.game_plan_empty)
} else {
    stringResource(R.string.game_plan_line, state.plan.size, state.planFee, state.planGain)
}
