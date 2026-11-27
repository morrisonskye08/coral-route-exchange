package com.Pennuni1.Mazxik.presentation.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.di.AppViewModelFactory
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.MintSoft
import com.Pennuni1.Mazxik.core.theme.MintTertiary
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.NavyMid
import com.Pennuni1.Mazxik.core.theme.TextInverse
import com.Pennuni1.Mazxik.core.ui.PrimaryButton
import com.Pennuni1.Mazxik.core.ui.ScreenBackground
import com.Pennuni1.Mazxik.core.ui.SecondaryButton
import com.Pennuni1.Mazxik.core.ui.StarRow
import com.Pennuni1.Mazxik.core.ui.missionText
import com.Pennuni1.Mazxik.domain.model.RoundOutcome
import com.Pennuni1.Mazxik.domain.model.RoundSummary

@Composable
fun ResultsScreen(
    onPlayAgain: () -> Unit,
    onNextRoute: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: ResultsViewModel = viewModel(factory = AppViewModelFactory.instance)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ResultsContent(
        state = state,
        onPlayAgain = {
            viewModel.playAgain()
            onPlayAgain()
        },
        onNextRoute = {
            viewModel.nextRoute()
            onNextRoute()
        },
        onMenu = onMenu
    )
}

@Composable
private fun ResultsContent(
    state: ResultsUiState,
    onPlayAgain: () -> Unit,
    onNextRoute: () -> Unit,
    onMenu: () -> Unit
) {
    val summary = state.summary
    val accent = if (summary.outcome == RoundOutcome.COMPLETE) MintTertiary else CoralPrimary

    ScreenBackground(
        brush = Brush.verticalGradient(
            0f to NavyMid.copy(alpha = 0.95f),
            1f to NavyAccent.copy(alpha = 0.92f)
        ),
        imageAlpha = 0.18f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = TextInverse.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, TextInverse.copy(alpha = 0.18f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (summary.outcome == RoundOutcome.COMPLETE) {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = stringResource(R.string.result_stamp_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = stringResource(headline(summary)),
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subline(summary),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextInverse.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    StarRow(
                        earned = summary.stars,
                        size = 26.dp,
                        description = stringResource(R.string.result_stars_desc, summary.stars)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultTile(
                    label = stringResource(R.string.result_score),
                    value = summary.score.toString(),
                    valueColor = TextInverse,
                    modifier = Modifier.weight(1f)
                )
                ResultTile(
                    label = stringResource(R.string.result_parcels),
                    value = stringResource(
                        R.string.fraction,
                        summary.parcelsDelivered,
                        summary.parcelsTotal
                    ),
                    valueColor = MintTertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultTile(
                    label = stringResource(R.string.result_tokens),
                    value = summary.tokensEarned.toString(),
                    valueColor = CoralPrimary,
                    modifier = Modifier.weight(1f)
                )
                ResultTile(
                    label = stringResource(R.string.result_time_left),
                    value = stringResource(R.string.seconds_short, summary.secondsLeft),
                    valueColor = TextInverse,
                    modifier = Modifier.weight(1f)
                )
            }

            if (state.newBest) {
                Text(
                    text = stringResource(R.string.result_best),
                    style = MaterialTheme.typography.labelSmall,
                    color = MintTertiary
                )
            }

            summary.completedMissions.firstOrNull()?.let { mission ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MintSoft.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, MintTertiary.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = MintTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                R.string.result_mission_flash,
                                missionText(mission)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MintTertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.cta_play_again),
                onClick = onPlayAgain,
                height = 58.dp,
                textStyle = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.nextStage >= 0) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_next_route),
                        onClick = onNextRoute,
                        height = 52.dp,
                        accent = MintTertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    onClick = onMenu,
                    height = 52.dp,
                    leading = painterResource(R.drawable.icon_home),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ResultTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(18.dp),
        color = TextInverse.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, TextInverse.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextInverse.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun headline(summary: RoundSummary): Int = when (summary.outcome) {
    RoundOutcome.COMPLETE -> R.string.result_complete
    RoundOutcome.BROKEN -> R.string.result_broken
    RoundOutcome.EXPIRED -> R.string.result_expired
}

@Composable
private fun subline(summary: RoundSummary): String = when (summary.outcome) {
    RoundOutcome.COMPLETE -> stringResource(R.string.result_complete_sub)
    RoundOutcome.BROKEN -> stringResource(R.string.result_broken_sub, summary.stallHop)
    RoundOutcome.EXPIRED -> stringResource(
        R.string.result_expired_sub,
        summary.parcelsDelivered,
        summary.parcelsTotal
    )
}
