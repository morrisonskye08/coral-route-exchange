package com.Pennuni1.Mazxik.presentation.settings

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.Pennuni1.Mazxik.core.theme.NavyAccent
import com.Pennuni1.Mazxik.core.theme.NavyDeep
import com.Pennuni1.Mazxik.core.theme.SurfaceCool
import com.Pennuni1.Mazxik.core.theme.SurfacePearl
import com.Pennuni1.Mazxik.core.theme.TextInverse
import com.Pennuni1.Mazxik.core.theme.TextMuted
import com.Pennuni1.Mazxik.core.ui.RouteHeader
import com.Pennuni1.Mazxik.core.ui.ScreenBackground
import com.Pennuni1.Mazxik.core.ui.SecondaryButton
import com.Pennuni1.Mazxik.core.ui.paceName
import com.Pennuni1.Mazxik.domain.model.PlanningPace
import com.Pennuni1.Mazxik.presentation.dialog.ConfirmDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory.instance)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmOpen by remember { mutableStateOf(false) }

    SettingsContent(
        state = state,
        onHints = viewModel::toggleHints,
        onLabels = viewModel::toggleLabels,
        onPace = viewModel::choosePace,
        onReset = { confirmOpen = true },
        onMenu = onMenu
    )

    if (confirmOpen) {
        ConfirmDialog(
            title = stringResource(R.string.reset_title),
            message = stringResource(R.string.reset_body),
            confirmText = stringResource(R.string.cta_reset),
            dismissText = stringResource(R.string.cta_cancel),
            onConfirm = {
                confirmOpen = false
                viewModel.resetProgress()
            },
            onDismiss = { confirmOpen = false }
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onHints: (Boolean) -> Unit,
    onLabels: (Boolean) -> Unit,
    onPace: (PlanningPace) -> Unit,
    onReset: () -> Unit,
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
                title = stringResource(R.string.cta_settings),
                subtitle = stringResource(R.string.settings_subtitle),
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
                SwitchRow(
                    icon = painterResource(R.drawable.ic_info),
                    title = stringResource(R.string.settings_hints),
                    value = if (state.options.routeHints) {
                        stringResource(R.string.settings_hints_on)
                    } else {
                        stringResource(R.string.settings_hints_off)
                    },
                    checked = state.options.routeHints,
                    onChange = onHints
                )

                SwitchRow(
                    icon = painterResource(R.drawable.ic_check),
                    title = stringResource(R.string.settings_labels),
                    value = if (state.options.colourLabels) {
                        stringResource(R.string.settings_labels_on)
                    } else {
                        stringResource(R.string.settings_labels_off)
                    },
                    checked = state.options.colourLabels,
                    onChange = onLabels
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfacePearl,
                    border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar),
                                contentDescription = null,
                                tint = NavyAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_pace),
                                style = MaterialTheme.typography.bodyLarge,
                                color = NavyDeep
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = stringResource(
                                    R.string.settings_pace_value,
                                    state.previewStage + 1,
                                    state.previewSeconds
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlanningPace.entries.forEach { pace ->
                                PaceChip(
                                    label = paceName(pace),
                                    selected = state.options.pace == pace,
                                    onClick = { onPace(pace) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfacePearl,
                    border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_refresh),
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_reset),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = NavyDeep
                                )
                                Text(
                                    text = stringResource(R.string.settings_reset_value),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SecondaryButton(
                            text = stringResource(R.string.cta_reset),
                            onClick = onReset,
                            height = 50.dp,
                            accent = CoralPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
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
private fun SwitchRow(
    icon: Painter,
    title: String,
    value: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val switchState = if (checked) {
        stringResource(R.string.settings_switch_on)
    } else {
        stringResource(R.string.settings_switch_off)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp),
        shape = RoundedCornerShape(16.dp),
        color = SurfacePearl,
        border = BorderStroke(1.dp, LineBorder.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = NavyAccent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = NavyDeep
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                modifier = Modifier.semantics { stateDescription = switchState },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TextInverse,
                    checkedTrackColor = CoralPrimary,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = SurfaceCool
                )
            )
        }
    }
}

@Composable
private fun PaceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) CoralPrimary else CoralSoft.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (selected) CoralPrimary else LineBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TextInverse else NavyDeep
            )
        }
    }
}
