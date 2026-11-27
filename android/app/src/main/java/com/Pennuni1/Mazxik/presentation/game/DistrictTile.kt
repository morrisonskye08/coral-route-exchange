package com.Pennuni1.Mazxik.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Pennuni1.Mazxik.R
import com.Pennuni1.Mazxik.core.theme.CoralPrimary
import com.Pennuni1.Mazxik.core.theme.LineBorder
import com.Pennuni1.Mazxik.core.theme.MintTertiary
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.SurfaceCool
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.core.theme.TextInverse
import com.Pennuni1.Mazxik.core.ui.TokenCoin
import com.Pennuni1.Mazxik.core.ui.colorLetter
import com.Pennuni1.Mazxik.core.ui.colorName
import com.Pennuni1.Mazxik.core.ui.districtName
import com.Pennuni1.Mazxik.core.ui.tokenFill
import com.Pennuni1.Mazxik.domain.model.District
import com.Pennuni1.Mazxik.domain.model.DistrictType

@Composable
fun DistrictTile(
    district: District,
    tile: Dp,
    hop: Int,
    reachable: Boolean,
    visited: Boolean,
    spent: Boolean,
    delivered: Boolean,
    stalled: Boolean,
    showLabels: Boolean,
    onTap: () -> Unit
) {
    val planned = hop > 0
    val faded = (visited || spent) && !planned && !delivered
    val shape = RoundedCornerShape(14.dp)
    val fill = when {
        delivered -> MintTertiary.copy(alpha = 0.20f)
        stalled -> CoralPrimary.copy(alpha = 0.22f)
        faded -> SurfaceCool
        else -> SurfacePearl
    }
    val borderColor = when {
        planned -> CoralPrimary
        delivered -> MintTertiary
        reachable -> MintTertiary.copy(alpha = 0.8f)
        else -> LineBorder.copy(alpha = 0.55f)
    }
    val borderWidth = if (planned || reachable || delivered) 2.dp else 1.dp
    val label = describe(district, hop, delivered)

    Box(
        modifier = Modifier
            .size(tile)
            .padding(2.dp)
            .clip(shape)
            .background(fill, shape)
            .border(borderWidth, borderColor, shape)
            .clickable(onClick = onTap)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tokenFill(district.color).copy(alpha = if (faded) 0.05f else 0.12f))
        )

        TokenCoin(
            color = district.color,
            size = tile * 0.36f,
            label = if (showLabels) colorLetter(district.color) else null,
            alpha = if (faded) 0.35f else 1f
        )

        TypeEmblem(
            type = district.type,
            spent = spent,
            delivered = delivered,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(tile * 0.28f)
        )

        if (planned) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .size(tile * 0.27f)
                    .background(CoralPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = hop.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextInverse
                )
            }
        }

        if (district.type == DistrictType.DEPOT && !delivered) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TokenCoin(
                    color = district.demandColor ?: district.color,
                    size = tile * 0.18f
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = stringResource(R.string.game_demand, district.demandAmount),
                    style = MaterialTheme.typography.labelSmall,
                    color = NavyDeep
                )
            }
        }
    }
}

@Composable
private fun TypeEmblem(
    type: DistrictType,
    spent: Boolean,
    delivered: Boolean,
    modifier: Modifier = Modifier
) {
    val dim = if (spent && !delivered) 0.35f else 1f
    when (type) {
        DistrictType.CHECKPOINT -> Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier.alpha(dim)
        )

        DistrictType.DEPOT -> if (delivered) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = MintTertiary,
                modifier = modifier
            )
        } else {
            Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = modifier
            )
        }

        DistrictType.TOLL -> Image(
            painter = painterResource(R.drawable.sprite_4),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier.alpha(dim)
        )

        DistrictType.BOOST -> Icon(
            painter = painterResource(R.drawable.ic_refresh),
            contentDescription = null,
            tint = MintTertiary,
            modifier = modifier.alpha(dim)
        )

        DistrictType.HUB -> Image(
            painter = painterResource(R.drawable.icon_home),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )

        DistrictType.PLAIN -> Spacer(modifier = modifier.alpha(0f))
    }
}

@Composable
private fun describe(district: District, hop: Int, delivered: Boolean): String {
    val colour = colorName(district.color)
    val kind = districtName(district.type)
    return when {
        delivered -> stringResource(R.string.district_desc_done, colour, kind)
        hop > 0 -> stringResource(R.string.district_desc_hop, colour, kind, hop)
        else -> stringResource(R.string.district_desc, colour, kind)
    }
}
