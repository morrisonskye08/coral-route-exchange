package com.Pennuni1.Mazxik.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Pennuni1.Mazxik.core.theme.LineBorder
import com.Pennuni1.Mazxik.core.theme.SurfacePearl

@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    corner: Dp = 18.dp,
    fill: Color = SurfacePearl,
    border: Color = LineBorder.copy(alpha = 0.45f),
    elevation: Dp = 3.dp,
    contentPadding: Dp = 12.dp,
    alignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Surface(
        modifier = modifier.shadow(elevation, shape, clip = false),
        shape = shape,
        color = fill,
        border = BorderStroke(1.dp, border)
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = alignment,
            content = content
        )
    }
}
