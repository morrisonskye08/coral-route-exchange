package com.Pennuni1.Mazxik.presentation.missions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.di.AppViewModelFactory
import com.Pennuni1.Mazxik.core.theme.BackgroundDeep
import com.Pennuni1.Mazxik.core.theme.BackgroundTop
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.CoralSoft
import com.Pennuni1.Mazxik.core.theme.LineBorder
import com.Pennuni1.Mazxik.core.theme.MintSoft
import com.Pennuni1.Mazxik.core.theme.MintTertiary
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.core.theme.TextMuted
import com.Pennuni1.Mazxik.core.ui.EmptyState
import com.Pennuni1.Mazxik.core.ui.PrimaryButton
import com.Pennuni1.Mazxik.core.ui.RouteHeader
import com.Pennuni1.Mazxik.core.ui.ScreenBackground
import com.Pennuni1.Mazxik.core.ui.SecondaryButton
import com.Pennuni1.Mazxik.core.ui.missionText
import com.Pennuni1.Mazxik.core.ui.rewardText
import com.Pennuni1.Mazxik.domain.model.Mission
import com.Pennuni1.Mazxik.domain.model.reward

@Composable
fun MissionsPanel(onMenu: () -> Unit) {
    val viewModel: MissionsViewModel = viewModel(factory = AppViewModelFactory.instance)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MissionsContent(
        state = state,
        onClaim = viewModel::claim,
        onMenu = onMenu
    )
}

@Composable
private fun MissionsContent(
    state: MissionsUiState,
    onClaim: (Int) -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        brush = Brush.verticalGradient(listOf(BackgroundTop, BackgroundDeep)),
        imageAlpha = 0.10f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            RouteHeader(
                title = stringResource(R.string.cta_missions),
                subtitle = stringResource(R.string.missions_subtitle),
                backDescription = stringResource(R.string.game_back_desc),
                onBack = onMenu
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.missions.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            title = stringResource(R.string.missions_empty_title),
                            message = stringResource(R.string.missions_empty_body),
                            painter = painterResource(R.drawable.sprite_5)
                        )
                    }
                } else {
                    state.missions.forEach { mission ->
                        MissionCard(
                            mission = mission,
                            onClaim = { onClaim(mission.slot) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                height = 54.dp,
                leading = painterResource(R.drawable.icon_home),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun MissionCard(
    mission: Mission,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ratio = if (mission.target <= 0) {
        0f
    } else {
        (mission.progress.toFloat() / mission.target.toFloat()).coerceIn(0f, 1f)
    }
    val progressLabel = stringResource(
        R.string.missions_progress_desc,
        mission.progress,
        mission.target
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (mission.claimable) MintSoft else SurfacePearl,
        border = BorderStroke(
            1.dp,
            if (mission.claimable) MintTertiary else LineBorder.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = missionText(mission.kind),
                style = MaterialTheme.typography.bodyLarge,
                color = NavyDeep
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (mission.claimable) {
                PrimaryButton(
                    text = stringResource(R.string.cta_claim),
                    onClick = onClaim,
                    height = 48.dp,
                    textStyle = MaterialTheme.typography.labelMedium
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .semantics { stateDescription = progressLabel },
                        color = CoralPrimary,
                        trackColor = CoralSoft
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            R.string.fraction,
                            mission.progress,
                            mission.target
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = rewardText(mission.kind.reward),
                        style = MaterialTheme.typography.labelSmall,
                        color = MintTertiary
                    )
                }
            }
        }
    }
}
