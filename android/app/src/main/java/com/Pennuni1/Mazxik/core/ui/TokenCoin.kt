package com.Pennuni1.Mazxik.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.MintTertiary
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.PearlToken
import com.Pennuni1.Mazxik.core.theme.TextInverse
import com.Pennuni1.Mazxik.domain.model.TokenColor

fun tokenFill(color: TokenColor): Color = when (color) {
    TokenColor.CORAL -> CoralPrimary
    TokenColor.NAVY -> NavyAccent
    TokenColor.MINT -> MintTertiary
    TokenColor.PEARL -> PearlToken
}

fun tokenInk(color: TokenColor): Color =
    if (color == TokenColor.PEARL) NavyDeep else TextInverse

@Composable
fun TokenCoin(
    color: TokenColor,
    size: Dp,
    modifier: Modifier = Modifier,
    label: String? = null,
    alpha: Float = 1f
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val radius = this.size.minDimension / 2f
            val centre = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(
                color = tokenFill(color).copy(alpha = alpha),
                radius = radius,
                center = centre
            )
            drawCircle(
                color = NavyDeep.copy(alpha = 0.22f * alpha),
                radius = radius - 0.8f,
                center = centre,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6f)
            )
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontSize = (size.value * 0.42f).sp,
                color = tokenInk(color).copy(alpha = alpha)
            )
        }
    }
}
