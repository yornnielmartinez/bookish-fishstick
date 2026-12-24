package dev.kubetv.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.kubetv.core.designsystem.components.FocusableTvCard
import dev.kubetv.core.designsystem.theme.LocalKubeTvColors
import dev.kubetv.core.model.RamProfile

/**
 * Safe RAM profile picker for Android TV boxes and phones with limited memory.
 * Disables profiles that exceed the calculated OS safety reserve to prevent LMK kills.
 */
@Composable
fun RamProfileSelector(
    profiles: List<RamProfile>,
    activeRamMb: Int,
    totalDeviceRamMb: Int,
    onSelect: (RamProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalKubeTvColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = "Perfil de RAM seguro (Dispositivo: ${totalDeviceRamMb} MB)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        profiles.forEach { profile ->
            val isSelected = profile.heapMb == activeRamMb
            val accent = when {
                profile.isUnsafeForDevice -> extendedColors.dangerContent
                isSelected -> MaterialTheme.colorScheme.primary
                profile.isRecommendedForTv -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outline
            }

            FocusableTvCard(
                onClick = { if (!profile.isUnsafeForDevice) onSelect(profile) },
                accentColor = accent,
                cornerRadius = 16.dp,
                focusedScale = if (profile.isUnsafeForDevice) 1.0f else 1.025f,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = profile.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (profile.isUnsafeForDevice) {
                                    extendedColors.textMuted
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                            if (profile.isRecommendedForTv && !profile.isUnsafeForDevice) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                ) {
                                    Text(
                                        text = "TV",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (profile.isUnsafeForDevice) {
                                "Excede la reserva segura del sistema para evitar cierres por OOM."
                            } else {
                                profile.description
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (profile.isUnsafeForDevice) {
                                extendedColors.dangerContent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (profile.isUnsafeForDevice) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "No recomendado",
                                tint = extendedColors.dangerContent,
                            )
                        }
                        Text(
                            text = "${profile.heapMb} MB",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                    }
                }
            }
        }
    }
}
