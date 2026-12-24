package dev.kubetv.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import dev.kubetv.core.designsystem.components.FocusableTvCard
import dev.kubetv.core.designsystem.components.QuickActionChip
import dev.kubetv.core.designsystem.theme.LocalIsTvMode
import dev.kubetv.core.designsystem.theme.LocalKubeTvColors
import dev.kubetv.core.engine.luanti.LuantiReleaseConfig
import dev.kubetv.core.model.LocalPlayerProfile
import dev.kubetv.core.model.LuantiGamePreset
import dev.kubetv.core.model.LuantiInstallState
import java.util.Locale

/**
 * Adaptive Mobile & Android TV (10-foot Sofa) home screen powered by real
 * Luanti (formerly Minetest) 5.18.1 integration:
 * - Detects installed `net.minetest.minetest`
 * - Downloads the official ABI-matched APK directly from GitHub Releases
 * - Launches the Android system installer via FileProvider
 * - Launches the real playable game offline with persistent local profiles
 */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSelectTab: (HomeTab) -> Unit,
    onPrimaryAction: () -> Unit,
    onRefreshStatus: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onToggleProfilesDialog: (Boolean) -> Unit,
    onOpenGameUrl: (String) -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTvMode = LocalIsTvMode.current || uiState.isAndroidTv
    val horizontalPadding = if (isTvMode) 48.dp else 20.dp
    val verticalPadding = if (isTvMode) 28.dp else 20.dp
    val accentColor = uiState.activeProfile?.let { Color(it.accentHex) }
        ?: MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.14f),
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
            HeaderBar(
                isTvMode = isTvMode,
                detectedAbi = uiState.detectedAbi,
                activeProfileName = uiState.activeProfile?.displayName ?: "Jugador TV",
                onProfileClick = { onSelectTab(HomeTab.PROFILES) },
            )

            TabRow(
                activeTab = uiState.activeTab,
                onSelectTab = onSelectTab,
                accentColor = accentColor,
            )

            AnimatedVisibility(
                visible = uiState.statusMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                uiState.statusMessage?.let { msg ->
                    StatusBanner(message = msg, onDismiss = onDismissMessage)
                }
            }

            LuantiHeroBanner(
                installState = uiState.installState,
                activeProfile = uiState.activeProfile,
                detectedAbi = uiState.detectedAbi,
                totalRamMb = uiState.totalDeviceRamMb,
                accentColor = accentColor,
                isTvMode = isTvMode,
                onPrimaryAction = onPrimaryAction,
                onRefreshStatus = onRefreshStatus,
            )

            when (uiState.activeTab) {
                HomeTab.PLAY -> {
                    SectionTitle(
                        title = if (isTvMode) "Juegos gratis de Luanti (Offline)" else "Catálogo libre (ContentDB)",
                        subtitle = "Una vez instalado Luanti, descarga juegos voxel 100% gratis desde su menú o explóralos aquí.",
                    )
                    GamesCarousel(
                        games = uiState.gamePresets,
                        isTvMode = isTvMode,
                        onOpenGame = { onOpenGameUrl(it.contentDbUrl) },
                    )
                }

                HomeTab.PROFILES -> {
                    LocalProfilesSection(
                        profiles = uiState.profiles,
                        activeProfileId = uiState.activeProfileId,
                        isTvMode = isTvMode,
                        onSelectProfile = onSelectProfile,
                        onDeleteProfile = onDeleteProfile,
                        onAddClick = { onToggleProfilesDialog(true) },
                    )
                }

                HomeTab.GAMES -> {
                    SectionTitle(
                        title = "Juegos recomendados para Android TV",
                        subtitle = "Todos son gratuitos, de código abierto y compatibles con juego 100% local sin cuenta.",
                    )
                    GamesCarousel(
                        games = uiState.gamePresets,
                        isTvMode = isTvMode,
                        onOpenGame = { onOpenGameUrl(it.contentDbUrl) },
                    )
                }
            }

            LegalFooter()
        }
    }

    if (uiState.showCreateProfileDialog) {
        CreateLocalProfileDialog(
            onDismiss = { onToggleProfilesDialog(false) },
            onCreate = onCreateProfile,
        )
    }
}

@Composable
private fun HeaderBar(
    isTvMode: Boolean,
    detectedAbi: String,
    activeProfileName: String,
    onProfileClick: () -> Unit,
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
                    text = "Motor real: Luanti ${LuantiReleaseConfig.VERSION} · $detectedAbi · Offline",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        QuickActionChip(
            label = activeProfileName,
            icon = Icons.Rounded.Person,
            onClick = onProfileClick,
        )
    }
}

@Composable
private fun TabRow(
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
                HomeTab.PROFILES -> Icons.Rounded.Person
                HomeTab.GAMES -> Icons.Rounded.Explore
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
private fun LuantiHeroBanner(
    installState: LuantiInstallState,
    activeProfile: LocalPlayerProfile?,
    detectedAbi: String,
    totalRamMb: Int,
    accentColor: Color,
    isTvMode: Boolean,
    onPrimaryAction: () -> Unit,
    onRefreshStatus: () -> Unit,
) {
    val extendedColors = LocalKubeTvColors.current

    val badgeText = when (installState) {
        is LuantiInstallState.Installed -> "INSTALADO · v${installState.versionName}"
        is LuantiInstallState.ReadyToInstall -> "DESCARGADO · LISTO PARA INSTALAR"
        is LuantiInstallState.Downloading -> "DESCARGANDO · ${installState.abi}"
        is LuantiInstallState.Error -> "ERROR DE DESCARGA"
        LuantiInstallState.Checking -> "VERIFICANDO…"
        LuantiInstallState.NotInstalled -> "NO INSTALADO · $detectedAbi"
    }

    val buttonLabel = when (installState) {
        is LuantiInstallState.Installed -> "JUGAR LUANTI"
        is LuantiInstallState.ReadyToInstall -> "INSTALAR LUANTI ${LuantiReleaseConfig.VERSION}"
        is LuantiInstallState.Downloading -> "DESCARGANDO…"
        is LuantiInstallState.Checking -> "COMPROBAR"
        is LuantiInstallState.NotInstalled,
        is LuantiInstallState.Error,
        -> "DESCARGAR JUEGO REAL"
    }

    val buttonIcon = when (installState) {
        is LuantiInstallState.Installed -> Icons.Rounded.PlayArrow
        is LuantiInstallState.ReadyToInstall -> Icons.Rounded.InstallMobile
        else -> Icons.Rounded.Download
    }

    val description = when (installState) {
        is LuantiInstallState.Installed ->
            "Perfil local activo: ${activeProfile?.displayName ?: "Jugador TV"}. " +
                "Pulsa JUGAR para abrir el juego real 100% offline en tu dispositivo."
        is LuantiInstallState.ReadyToInstall ->
            "El APK oficial de Luanti ${LuantiReleaseConfig.VERSION} ($detectedAbi) está listo. " +
                "Pulsa Instalar para abrir el instalador de Android."
        is LuantiInstallState.Downloading ->
            String.format(
                Locale.US,
                "Descargando paquete oficial desde GitHub Releases (%.1f / %.1f MB)…",
                installState.downloadedMb,
                installState.totalMb,
            )
        is LuantiInstallState.Error -> installState.message
        else ->
            "Descarga oficial gratuita de Luanti ${LuantiReleaseConfig.VERSION} (antes Minetest) " +
                "desde GitHub Releases para jugar mundos voxel reales 100% offline en Android y TV."
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = extendedColors.cardElevated,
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
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                                accentColor.copy(alpha = 0.16f),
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
                    BadgeChip(
                        text = badgeText,
                        color = if (installState is LuantiInstallState.Error) {
                            extendedColors.dangerContent
                        } else {
                            accentColor
                        },
                    )
                    BadgeChip(text = "100% OFFLINE", color = MaterialTheme.colorScheme.secondary)
                    BadgeChip(text = "$totalRamMb MB RAM", color = MaterialTheme.colorScheme.tertiary)
                }

                Text(
                    text = "Luanti (Minetest)",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (installState is LuantiInstallState.Error) {
                        extendedColors.dangerContent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )

                if (installState is LuantiInstallState.Downloading) {
                    LinearProgressIndicator(
                        progress = { installState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = accentColor,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QuickActionChip(
                        label = buttonLabel,
                        icon = buttonIcon,
                        selected = true,
                        accentColor = accentColor,
                        onClick = onPrimaryAction,
                    )
                    QuickActionChip(
                        label = "Verificar",
                        icon = Icons.Rounded.Refresh,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = onRefreshStatus,
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalProfilesSection(
    profiles: List<LocalPlayerProfile>,
    activeProfileId: String,
    isTvMode: Boolean,
    onSelectProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onAddClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle(
                title = "Perfiles locales (sin cuenta)",
                subtitle = "Guardados localmente en tu dispositivo para usar tus nombres de jugador offline.",
                modifier = Modifier.weight(1f),
            )
            QuickActionChip(
                label = "Nuevo perfil",
                icon = Icons.Rounded.Add,
                onClick = onAddClick,
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(if (isTvMode) 20.dp else 14.dp),
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
        ) {
            items(items = profiles, key = { it.id }) { profile ->
                val accent = Color(profile.accentHex)
                val isSelected = profile.id == activeProfileId

                FocusableTvCard(
                    modifier = Modifier
                        .width(if (isTvMode) 280.dp else 230.dp)
                        .height(if (isTvMode) 152.dp else 136.dp),
                    accentColor = accent,
                    onClick = { onSelectProfile(profile.id) },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BadgeChip(
                                text = if (isSelected) "ACTIVO" else "LOCAL",
                                color = accent,
                            )
                            if (profiles.size > 1 && !isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Eliminar",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Activo",
                                    tint = accent,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Juego favorito: ${profile.preferredGameName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        val removable = profiles.find { it.id != activeProfileId }
        if (profiles.size > 1 && removable != null) {
            QuickActionChip(
                label = "Eliminar perfil '${removable.displayName}'",
                icon = Icons.Rounded.Delete,
                accentColor = LocalKubeTvColors.current.dangerContent,
                onClick = { onDeleteProfile(removable.id) },
            )
        }
    }
}

@Composable
private fun GamesCarousel(
    games: List<LuantiGamePreset>,
    isTvMode: Boolean,
    onOpenGame: (LuantiGamePreset) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(if (isTvMode) 22.dp else 14.dp),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
    ) {
        items(items = games, key = { it.id }) { game ->
            val accent = Color(game.accentHex)
            FocusableTvCard(
                modifier = Modifier
                    .width(if (isTvMode) 310.dp else 252.dp)
                    .height(if (isTvMode) 168.dp else 144.dp),
                accentColor = accent,
                onClick = { onOpenGame(game) },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    BadgeChip(text = game.tag, color = accent)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = game.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateLocalProfileDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear perfil local") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Escribe el nombre del jugador offline que quieres guardar en este dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(20) },
                    label = { Text("Nombre de jugador") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name) }) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
    )
}

@Composable
private fun StatusBanner(
    message: String,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    }
}

@Composable
private fun BadgeChip(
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
private fun SectionTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
private fun LegalFooter() {
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "KubeTV Launcher integra Luanti (antes Minetest, LGPL-2.1+), un juego voxel real gratuito y " +
            "de código abierto con soporte 100% local/offline sin cuentas ni pagos. " +
            "No está afiliado ni distribuido por Mojang AB ni Microsoft.",
        style = MaterialTheme.typography.bodyMedium,
        color = LocalKubeTvColors.current.textMuted,
    )
}
