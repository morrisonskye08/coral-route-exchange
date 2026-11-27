package com.Pennuni1.Mazxik.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.domain.model.colOf
import com.Pennuni1.Mazxik.domain.model.rowOf

@Composable
fun RouteBoardView(
    state: GameUiState,
    boardWidth: Dp,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val frame = BOARD_PAD + BOARD_BORDER
    val tile = tileSize(boardWidth)
    val boardSide = tile * GameConfig.COLS + frame * 2
    val shape = RoundedCornerShape(20.dp)
    val density = LocalDensity.current
    val tilePx = with(density) { tile.toPx() }
    val framePx = with(density) { frame.toPx() }

    val vanSize = tile * 0.56f
    val van = state.run.vanIndex
    val vanLeft by animateDpAsState(
        targetValue = frame + tile * colOf(van) + (tile - vanSize) / 2,
        animationSpec = tween(GameConfig.HOP_MS.toInt(), easing = FastOutSlowInEasing),
        label = "vanLeft"
    )
    val vanTop by animateDpAsState(
        targetValue = frame + tile * rowOf(van) + (tile - vanSize) / 2,
        animationSpec = tween(GameConfig.HOP_MS.toInt(), easing = FastOutSlowInEasing),
        label = "vanTop"
    )
    val nextHop = state.plan.firstOrNull()
    val facingLeft = nextHop != null && colOf(nextHop) < colOf(van)

    Box(
        modifier = modifier
            .size(boardSide)
            .shadow(6.dp, shape, clip = false)
            .background(SurfacePearl.copy(alpha = 0.94f), shape)
            .border(BOARD_BORDER, NavyAccent.copy(alpha = 0.18f), shape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(frame),
            verticalArrangement = Arrangement.Top
        ) {
            for (row in 0 until GameConfig.ROWS) {
                Row(modifier = Modifier.height(tile)) {
                    for (col in 0 until GameConfig.COLS) {
                        val index = row * GameConfig.COLS + col
                        val district = state.run.districts.getOrNull(index)
                        if (district == null) {
                            Box(modifier = Modifier.size(tile))
                        } else {
                            DistrictTile(
                                district = district,
                                tile = tile,
                                hop = state.plan.indexOf(index) + 1,
                                reachable = state.routeHints &&
                                    state.phase == GamePhase.PLANNING &&
                                    state.reachable.contains(index),
                                visited = state.run.visited.contains(index),
                                spent = state.run.spent.contains(index),
                                delivered = state.run.delivered.contains(index),
                                stalled = state.stalledIndex == index,
                                showLabels = state.colourLabels,
                                onTap = { onTap(index) }
                            )
                        }
                    }
                }
            }
        }

        if (state.plan.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val points = ArrayList<Offset>(state.plan.size + 1)
                points.add(centreOf(van, tilePx, framePx))
                state.plan.forEach { points.add(centreOf(it, tilePx, framePx)) }
                val effect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                for (i in 0 until points.size - 1) {
                    drawLine(
                        color = CoralPrimary.copy(alpha = 0.85f),
                        start = points[i],
                        end = points[i + 1],
                        strokeWidth = 6f,
                        cap = StrokeCap.Round,
                        pathEffect = effect
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .offset(x = vanLeft, y = vanTop)
                .size(vanSize)
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.game_van_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = if (facingLeft) -1f else 1f }
            )
        }
    }
}

private fun centreOf(index: Int, tilePx: Float, framePx: Float): Offset = Offset(
    framePx + tilePx * colOf(index) + tilePx / 2f,
    framePx + tilePx * rowOf(index) + tilePx / 2f
)

val BOARD_PAD: Dp = 6.dp
val BOARD_BORDER: Dp = 2.dp

fun tileSize(boardWidth: Dp): Dp {
    val frame = BOARD_PAD + BOARD_BORDER
    val usable = boardWidth - frame * 2
    val raw = usable.value / GameConfig.COLS
    val floored = kotlin.math.floor(raw.toDouble()).toFloat()
    return if (floored < 40f) 40.dp else floored.dp
}
