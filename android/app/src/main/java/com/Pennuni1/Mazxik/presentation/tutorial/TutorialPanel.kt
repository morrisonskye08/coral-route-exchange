package com.Pennuni1.Mazxik.presentation.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.di.AppViewModelFactory
import com.Pennuni1.Mazxik.core.theme.BackgroundDeep
import com.Pennuni1.Mazxik.core.theme.BackgroundTop
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.LineBorder
import com.Pennuni1.Mazxik.core.theme.MintTertiary
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.core.theme.TextSecondary
import com.Pennuni1.Mazxik.core.ui.PrimaryButton
import com.Pennuni1.Mazxik.core.ui.RouteHeader
import com.Pennuni1.Mazxik.core.ui.ScreenBackground
import com.Pennuni1.Mazxik.core.ui.SecondaryButton
import com.Pennuni1.Mazxik.core.ui.TokenCoin
import com.Pennuni1.Mazxik.domain.model.TokenColor

@Composable
fun TutorialPanel(onMenu: () -> Unit) {
    val viewModel: TutorialViewModel = viewModel(factory = AppViewModelFactory.instance)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TutorialContent(
        state = state,
        onNext = viewModel::next,
        onBack = viewModel::back,
        onMenu = {
            viewModel.restart()
            onMenu()
        }
    )
}

@Composable
private fun TutorialContent(
    state: TutorialUiState,
    onNext: () -> Unit,
    onBack: () -> Unit,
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
                title = stringResource(R.string.cta_tutorial),
                subtitle = stringResource(R.string.tutorial_subtitle),
                backDescription = stringResource(R.string.game_back_desc),
                onBack = onMenu
            )

            Text(
                text = stringResource(
                    R.string.tutorial_step_counter,
                    state.step + 1,
                    state.total
                ),
                style = MaterialTheme.typography.labelSmall,
                color = NavyAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(240))) togetherWith
                            fadeOut(tween(200))
                    },
                    label = "tutorialStep"
                ) { step ->
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(20.dp),
                        color = SurfacePearl,
                        border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            StepArt(step = step)
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = stringResource(titleOf(step)),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyDeep,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(bodyOf(step)),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (dot in 0 until state.total) {
                    Spacer(
                        modifier = Modifier
                            .width(if (dot == state.step) 18.dp else 8.dp)
                            .height(8.dp)
                            .background(
                                if (dot == state.step) CoralPrimary else LineBorder,
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_back),
                    onClick = onBack,
                    enabled = !state.isFirst,
                    height = 54.dp,
                    modifier = Modifier.weight(1f)
                )
                if (state.isLast) {
                    PrimaryButton(
                        text = stringResource(R.string.cta_menu),
                        onClick = onMenu,
                        height = 54.dp,
                        textStyle = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    PrimaryButton(
                        text = stringResource(R.string.cta_next),
                        onClick = onNext,
                        height = 54.dp,
                        textStyle = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepArt(step: Int) {
    when (step) {
        0 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TokenCoin(color = TokenColor.MINT, size = 34.dp)
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.game_van_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp)
            )
            TokenCoin(color = TokenColor.MINT, size = 34.dp)
        }

        1 -> Surface(
            shape = RoundedCornerShape(16.dp),
            color = CoralPrimary
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.cta_go),
                    style = MaterialTheme.typography.titleMedium,
                    color = SurfacePearl
                )
            }
        }

        2 -> Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            TokenCoin(color = TokenColor.CORAL, size = 38.dp)
            TokenCoin(color = TokenColor.NAVY, size = 38.dp)
        }

        else -> Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = stringResource(R.string.tutorial_booth_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = stringResource(R.string.tutorial_depot_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
        }
    }
}

private fun titleOf(step: Int): Int = when (step) {
    0 -> R.string.tutorial_title_1
    1 -> R.string.tutorial_title_2
    2 -> R.string.tutorial_title_3
    else -> R.string.tutorial_title_4
}

private fun bodyOf(step: Int): Int = when (step) {
    0 -> R.string.tutorial_body_1
    1 -> R.string.tutorial_body_2
    2 -> R.string.tutorial_body_3
    else -> R.string.tutorial_body_4
}
