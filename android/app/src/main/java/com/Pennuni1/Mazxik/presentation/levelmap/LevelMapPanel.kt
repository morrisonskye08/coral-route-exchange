package com.Pennuni1.Mazxik.presentation.levelmap

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import com.Pennuni1.Mazxik.core.theme.BackgroundDeep
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.GameCanvasTop
import com.Pennuni1.Mazxik.core.theme.LineBorder
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.SurfaceCool
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.core.theme.TextMuted
import com.Pennuni1.Mazxik.core.ui.RouteHeader
import com.Pennuni1.Mazxik.core.ui.ScreenBackground
import com.Pennuni1.Mazxik.core.ui.SecondaryButton
import com.Pennuni1.Mazxik.core.ui.SectionLabel
import com.Pennuni1.Mazxik.core.ui.StarRow
import com.Pennuni1.Mazxik.core.ui.themeName
import com.Pennuni1.Mazxik.domain.model.StageTheme

@Composable
fun LevelMapPanel(
    onStageChosen: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: LevelMapViewModel = viewModel(factory = AppViewModelFactory.instance)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LevelMapContent(
        state = state,
        onChoose = { index ->
            viewModel.choose(index)
            onStageChosen()
        },
        onMenu = onMenu
    )
}

@Composable
private fun LevelMapContent(
    state: LevelMapUiState,
    onChoose: (Int) -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        brush = Brush.verticalGradient(listOf(GameCanvasTop, BackgroundDeep)),
        imageAlpha = 0.10f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            RouteHeader(
                title = stringResource(R.string.cta_level_map),
                subtitle = stringResource(R.string.levelmap_subtitle),
                backDescription = stringResource(R.string.game_back_desc),
                onBack = onMenu
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StageTheme.entries.forEach { theme ->
                    SectionLabel(
                        text = themeName(theme),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.cards.filter { it.theme == theme }.forEach { card ->
                            StageTile(
                                card = card,
                                onChoose = { onChoose(card.index) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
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
private fun StageTile(
    card: StageCard,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val description = if (card.unlocked) {
        stringResource(R.string.levelmap_stage_desc, card.index + 1, themeName(card.theme))
    } else {
        stringResource(R.string.levelmap_locked_desc, card.index + 1, card.index)
    }
    Surface(
        onClick = onChoose,
        enabled = card.unlocked,
        modifier = modifier.semantics { contentDescription = description },
        shape = shape,
        color = if (card.unlocked) SurfacePearl else SurfaceCool,
        border = BorderStroke(
            if (card.current) 2.dp else 1.dp,
            if (card.current) CoralPrimary else LineBorder.copy(alpha = 0.5f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (card.unlocked) {
                Spacer(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .background(CoralPrimary.copy(alpha = 0.85f))
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (card.unlocked) {
                    Text(
                        text = (card.index + 1).toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavyDeep
                    )
                    Text(
                        text = stringResource(R.string.levelmap_depots, card.depots),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.seconds_short, card.seconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    StarRow(
                        earned = card.stars,
                        size = 13.dp,
                        idle = LineBorder.copy(alpha = 0.6f)
                    )
                    if (card.current) {
                        Text(
                            text = stringResource(R.string.levelmap_current),
                            style = MaterialTheme.typography.labelSmall,
                            color = CoralPrimary
                        )
                    }
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.levelmap_locked, card.index),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
