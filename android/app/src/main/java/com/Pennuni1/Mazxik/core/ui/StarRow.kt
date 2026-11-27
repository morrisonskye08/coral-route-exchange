package com.Pennuni1.Mazxik.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.theme.StarGold

@Composable
fun StarRow(
    earned: Int,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    idle: Color = Color.White.copy(alpha = 0.22f),
    description: String? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (slot in 1..3) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = if (slot == 1) description else null,
                tint = if (slot <= earned) StarGold else idle,
                modifier = Modifier.size(size)
            )
        }
    }
}
