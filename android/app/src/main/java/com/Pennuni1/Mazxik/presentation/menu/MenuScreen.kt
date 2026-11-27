package com.Pennuni1.Mazxik.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.di.AppViewModelFactory
import com.Pennuni1.Mazxik.core.theme.BackgroundBase
import com.Pennuni1.Mazxik.core.theme.BackgroundDeep
import com.Pennuni1.Mazxik.core.theme.BackgroundTop
import com.Pennuni1.Mazxik.core.theme.CoralDark
import com.Pennuni1.Mazxik.core.theme.CoralLight
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.CoralSoft
import com.Pennuni1.Mazxik.core.theme.LineBorder
import com.Pennuni1.Mazxik.core.theme.MintTertiary
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.core.theme.TextInverse
import com.Pennuni1.Mazxik.core.theme.TextMuted
import com.Pennuni1.Mazxik.core.theme.TextSecondary
import com.Pennuni1.Mazxik.core.ui.ScreenBackground
import com.Pennuni1.Mazxik.core.ui.StatCard
import com.Pennuni1.Mazxik.core.ui.paceName
import com.Pennuni1.Mazxik.core.ui.themeName

@Composable
fun MenuScreen(
    onPlay: () -> Unit,
    onLevelMap: () -> Unit,
    onMissions: () -> Unit,
    onCollection: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = AppViewModelFactory.instance)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MenuContent(
        state = state,
        onPlay = {
            viewModel.play()
            onPlay()
        },
        onLevelMap = onLevelMap,
        onMissions = onMissions,
        onCollection = onCollection,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevelMap: () -> Unit,
    onMissions: () -> Unit,
    onCollection: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }

    ScreenBackground(
        brush = Brush.verticalGradient(
            0f to BackgroundTop,
            0.6f to BackgroundBase,
            1f to BackgroundDeep
        ),
        imageAlpha = 0.14f
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = CoralPrimary.copy(alpha = 0.10f),
                radius = size.minDimension * 0.46f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 0.08f)
            )
            drawCircle(
                color = MintTertiary.copy(alpha = 0.12f),
                radius = size.minDimension * 0.38f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.06f, size.height * 0.94f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MenuHeader(tokens = state.lifetimeTokens, alpha = stagger(entered, 0))

            Text(
                text = stringResource(R.string.menu_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(stagger(entered, 1)),
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .alpha(stagger(entered, 2)),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.firstRun) {
                    StatCard(
                        label = stringResource(R.string.menu_not_run),
                        value = stringResource(R.string.menu_first_route),
                        valueColor = NavyAccent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                } else {
                    StatCard(
                        label = stringResource(R.string.menu_best_score),
                        value = state.bestScore.toString(),
                        valueColor = NavyAccent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                StatCard(
                    label = stringResource(R.string.menu_stages),
                    value = stringResource(
                        R.string.fraction,
                        state.stagesUnlocked,
                        state.stageCount
                    ),
                    valueColor = MintTertiary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                if (state.stampsUnlocked > 0) {
                    StatCard(
                        label = stringResource(R.string.collection_subtitle),
                        value = stringResource(
                            R.string.fraction,
                            state.stampsUnlocked,
                            state.stampsTotal
                        ),
                        valueColor = CoralPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .alpha(stagger(entered, 3)),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NavTile(
                    icon = painterResource(R.drawable.ic_place),
                    caption = stringResource(R.string.cta_level_map),
                    status = stringResource(
                        R.string.menu_levelmap_status,
                        state.stagesUnlocked,
                        state.stageCount
                    ),
                    onClick = onLevelMap,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                NavTile(
                    icon = painterResource(R.drawable.ic_star),
                    caption = stringResource(R.string.cta_missions),
                    status = if (state.missionsClaimable > 0) {
                        stringResource(R.string.menu_missions_ready, state.missionsClaimable)
                    } else {
                        stringResource(R.string.menu_missions_status, state.missionsActive)
                    },
                    onClick = onMissions,
                    badge = state.missionsClaimable > 0,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .alpha(stagger(entered, 4)),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NavTile(
                    icon = painterResource(R.drawable.ic_check),
                    caption = stringResource(R.string.cta_collection),
                    status = stringResource(
                        R.string.menu_collection_status,
                        state.stampsUnlocked,
                        state.stampsTotal
                    ),
                    onClick = onCollection,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                NavTile(
                    icon = painterResource(R.drawable.ic_info),
                    caption = stringResource(R.string.cta_tutorial),
                    status = stringResource(R.string.menu_tutorial_status),
                    onClick = onTutorial,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Surface(
                onClick = onSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .alpha(stagger(entered, 5)),
                shape = RoundedCornerShape(18.dp),
                color = SurfacePearl,
                border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = null,
                        tint = NavyAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.cta_settings),
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyDeep
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.menu_pace_value, paceName(state.pace)),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            PlayTile(
                stageLabel = stringResource(
                    R.string.menu_stage_line,
                    state.currentStage + 1,
                    themeName(state.currentTheme)
                ),
                onPlay = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .alpha(stagger(entered, 6))
            )

            Text(
                text = stringResource(R.string.menu_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(stagger(entered, 7)),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun stagger(entered: Boolean, slot: Int): Float {
    val value by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = 360,
            delayMillis = slot * 55,
            easing = FastOutSlowInEasing
        ),
        label = "stagger"
    )
    return value
}

@Composable
private fun MenuHeader(tokens: Int, alpha: Float) {
    val badgeDescription = stringResource(R.string.menu_tokens_desc)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .alpha(alpha),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = stringResource(R.string.menu_logo_desc),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.brand_first),
                style = MaterialTheme.typography.labelMedium,
                color = CoralPrimary
            )
            Text(
                text = stringResource(R.string.brand_rest),
                style = MaterialTheme.typography.titleMedium,
                color = NavyDeep
            )
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfacePearl,
            border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(
                    modifier = Modifier
                        .size(14.dp)
                        .background(CoralPrimary, CircleShape)
                        .border(1.5.dp, CoralSoft, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tokens.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyAccent,
                    modifier = Modifier.semantics {
                        contentDescription = badgeDescription
                    }
                )
            }
        }
    }
}

@Composable
private fun PlayTile(
    stageLabel: String,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Button(
        onClick = onPlay,
        modifier = modifier.shadow(
            elevation = 12.dp,
            shape = shape,
            clip = false,
            ambientColor = CoralPrimary,
            spotColor = CoralPrimary
        ),
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextInverse
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(CoralLight, CoralDark)), shape)
                .border(1.dp, TextInverse.copy(alpha = 0.22f), shape),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_play),
                    contentDescription = null,
                    tint = TextInverse,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.cta_play),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextInverse,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stageLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CoralSoft,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun NavTile(
    icon: Painter,
    caption: String,
    status: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SurfacePearl,
        border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.45f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = NavyAccent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyDeep,
                    maxLines = 1
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1
                )
            }
            if (badge) {
                Spacer(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(8.dp)
                        .background(CoralPrimary, CircleShape)
                )
            }
        }
    }
}
