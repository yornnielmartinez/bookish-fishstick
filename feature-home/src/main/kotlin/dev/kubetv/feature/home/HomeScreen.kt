package dev.kubetv.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kubetv.core.designsystem.animation.KubeTvMotion
import dev.kubetv.core.designsystem.components.FocusableTvCard
import dev.kubetv.core.designsystem.components.QuickActionChip
import dev.kubetv.core.designsystem.components.SkeletonBlock
import dev.kubetv.core.designsystem.theme.LocalIsTvMode
import dev.kubetv.core.designsystem.theme.LocalKubeTvColors
import dev.kubetv.core.model.GameInstance
import dev.kubetv.core.model.LaunchState
import dev.kubetv.core.model.RamProfile

/**
 * Adaptive home screen delivering:
 * - "Sofá" 10-foot UI mode on Android TV (generous overscan padding, panoramic D-pad cards, preview hero)
 * - Compact touch-friendly gaming dashboard on phones and tablets
 * - Quick shortcuts for Play, Instancias, Controles and Logs
 */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSelectTab: (HomeTab) -> Unit,
    onSelectInstance: (String) -> Unit,
    onLaunchClick: () -> Unit,
    onToggleRamPicker: (Boolean) -> Unit,
    onApplyRamProfile: (RamProfile) -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTvMode = LocalIsTvMode.current || uiState.isAndroidTv
    val horizontalPadding = if (isTvMode) 48.dp else 20.dp
    val verticalPadding = if (isTvMode) 28.dp else 20.dp

    val selectedAccent = uiState.selectedInstance?.let { Color(it.accentHex) }
        ?: MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        selectedAccent.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.spacedBy(if (isTvMode) 22.dp else 18.dp),
        ) {
            TopHeaderBar(
                isTvMode = isTvMode,
                accountLabel = uiState.account?.username ?: "Cuenta Microsoft",
                onSignInClick = onSignInClick,
            )

            QuickNavigationRow(
                activeTab = uiState.activeTab,
                onSelectTab = onSelectTab,
                accentColor = selectedAccent,
            )

            AnimatedContent(
                targetState = uiState.isLoading,
                transitionSpec = { KubeTvMotion.screenTransform(forward = true) },
                label = "home_loading_switch",
            ) { loading ->
                if (loading) {
                    HomeSkeletonContent(isTvMode = isTvMode)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(if (isTvMode) 24.dp else 18.dp)) {
                        uiState.selectedInstance?.let { heroInstance ->
                            HeroInstanceBanner(
                                instance = heroInstance,
                                launchState = uiState.launchState,
                                isTvMode = isTvMode,
                                onPlayClick = onLaunchClick,
                                onRamClick = { onToggleRamPicker(!uiState.showRamPicker) },
                            )
                        }

                        AnimatedVisibility(
                            visible = uiState.showRamPicker,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            RamProfileSelector(
                                profiles = uiState.ramProfiles,
                                activeRamMb = uiState.selectedInstance?.allocatedRamMb ?: 1024,
                                totalDeviceRamMb = uiState.totalDeviceRamMb,
                                onSelect = onApplyRamProfile,
                            )
                        }

                        SectionHeader(
                            title = if (isTvMode) "Tus instancias (Modo Sofá)" else "Instancias recientes",
                            subtitle = "Usa D-pad o desliza para previsualizar renderizador y memoria",
                        )

                        PanoramicInstanceCarousel(
                            instances = uiState.instances,
                            selectedInstanceId = uiState.selectedInstance?.id,
                            isTvMode = isTvMode,
                            onSelectInstance = onSelectInstance,
                            onLaunchInstance = { id ->
                                onSelectInstance(id)
                                onLaunchClick()
                            },
                        )

                        LegalOwnershipFooter()
                    }
                }
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    isTvMode: Boolean,
    accountLabel: String,
    onSignInClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(if (isTvMode) 44.dp else 38.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Tv,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Column {
                Text(
                    text = "KubeTV Launcher",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (isTvMode) "Android TV · 10-foot UI" else "Motor MojoLauncher · LGPL-3.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        QuickActionChip(
            label = accountLabel,
            icon = Icons.Rounded.AccountCircle,
            onClick = onSignInClick,
        )
    }
}

@Composable
private fun QuickNavigationRow(
    activeTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit,
    accentColor: Color,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(end = 12.dp),
    ) {
        items(HomeTab.entries) { tab ->
            val icon: ImageVector = when (tab) {
                HomeTab.PLAY -> Icons.Rounded.PlayArrow
                HomeTab.INSTANCES -> Icons.Rounded.Apps
                HomeTab.CONTROLS -> Icons.Rounded.Gamepad
                HomeTab.LOGS -> Icons.Rounded.Terminal
            }
            QuickActionChip(
                label = tab.label,
                icon = icon,
                selected = tab == activeTab,
                accentColor = accentColor,
                onClick = { onSelectTab(tab) },
            )
        }
    }
}

@Composable
private fun HeroInstanceBanner(
    instance: GameInstance,
    launchState: LaunchState,
    isTvMode: Boolean,
    onPlayClick: () -> Unit,
    onRamClick: () -> Unit,
) {
    val accent = Color(instance.accentHex)
    val extendedColors = LocalKubeTvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = extendedColors.cardElevated.copy(alpha = 0.92f),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.hero_backdrop),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                accent.copy(alpha = 0.18f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (isTvMode) 28.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetadataBadge(text = instance.minecraftVersion, color = accent)
                MetadataBadge(text = instance.modLoader.displayName, color = MaterialTheme.colorScheme.secondary)
                MetadataBadge(text = instance.renderer.displayName, color = MaterialTheme.colorScheme.tertiary)
            }

            Text(
                text = instance.name,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = "${instance.runtimeName} · ${instance.allocatedRamMb} MB RAM · ${instance.playTimeMinutes / 60} h jugadas",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when (launchState) {
                is LaunchState.PreparingRuntime -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = launchState.stepLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                        LinearProgressIndicator(
                            progress = { launchState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = accent,
                        )
                    }
                }
                is LaunchState.Error -> {
                    Text(
                        text = launchState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.dangerContent,
                    )
                }
                else -> Unit
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickActionChip(
                    label = "JUGAR",
                    icon = Icons.Rounded.PlayArrow,
                    selected = true,
                    accentColor = accent,
                    onClick = onPlayClick,
                )
                QuickActionChip(
                    label = "${instance.allocatedRamMb} MB RAM",
                    icon = Icons.Rounded.Memory,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onRamClick,
                )
            }
        }
        }
    }
}

@Composable
private fun PanoramicInstanceCarousel(
    instances: List<GameInstance>,
    selectedInstanceId: String?,
    isTvMode: Boolean,
    onSelectInstance: (String) -> Unit,
    onLaunchInstance: (String) -> Unit,
) {
    val cardWidth = if (isTvMode) 310.dp else 256.dp
    val cardHeight = if (isTvMode) 174.dp else 148.dp

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(if (isTvMode) 22.dp else 14.dp),
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
    ) {
        items(items = instances, key = { it.id }) { instance ->
            val accent = Color(instance.accentHex)
            val isSelected = instance.id == selectedInstanceId

            FocusableTvCard(
                modifier = Modifier
                    .width(cardWidth)
                    .height(cardHeight),
                accentColor = accent,
                onFocused = { onSelectInstance(instance.id) },
                onClick = { onLaunchInstance(instance.id) },
            ) { isFocused ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MetadataBadge(
                            text = instance.modLoader.displayName,
                            color = accent,
                        )
                        if (isSelected || isFocused) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Lanzar",
                                tint = accent,
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = instance.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "MC ${instance.minecraftVersion} · ${instance.renderer.displayName} · ${instance.allocatedRamMb} MB",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSkeletonContent(isTvMode: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SkeletonBlock(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isTvMode) 220.dp else 185.dp),
            cornerRadius = 24.dp,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(3) {
                SkeletonBlock(
                    modifier = Modifier
                        .width(if (isTvMode) 310.dp else 220.dp)
                        .height(if (isTvMode) 174.dp else 140.dp),
                )
            }
        }
    }
}

@Composable
private fun MetadataBadge(
    text: String,
    color: Color,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.18f),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LegalOwnershipFooter() {
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "KubeTV Launcher usa la arquitectura de MojoLauncher (LGPL-3.0). " +
            "No incluye archivos del juego: necesitas tu propia cuenta legítima de Minecraft: Java Edition.",
        style = MaterialTheme.typography.bodyMedium,
        color = LocalKubeTvColors.current.textMuted,
    )
}
