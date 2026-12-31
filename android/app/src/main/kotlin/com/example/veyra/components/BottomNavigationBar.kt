package com.example.veyra.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

private data class BottomDestination(
    val label: String,
    val route: String,
    val routePrefix: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomNavigationBar(
    navController: NavHostController,
    isEnabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    val navBackStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry?.destination?.route

    val destinations = listOf(
        BottomDestination(
            label = "Ma musique",
            route = "music_list?selectedTab=Chansons",
            routePrefix = "music_list",
            icon = Icons.Filled.MusicNote
        ),
        BottomDestination(
            label = "File",
            route = "queue",
            routePrefix = "queue",
            icon = Icons.Filled.QueueMusic
        ),
        BottomDestination(
            label = "Playlists",
            route = "playlists",
            routePrefix = "playlists",
            icon = Icons.Filled.LibraryMusic
        ),
        BottomDestination(
            label = "Télécharger",
            route = "download",
            routePrefix = "download",
            icon = Icons.Filled.Download
        )
    )

    fun navigateBottom(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
            restoreState = true

            popUpTo(
                navController.graph.findStartDestination().id
            ) {
                saveState = true
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = lerp(
            colors.background,
            colors.primary,
            0.035f
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Séparateur supérieur discret.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        colors.onSurface.copy(alpha = 0.08f)
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        NavigationBarDefaults.windowInsets
                    )
                    .selectableGroup()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEach { destination ->

                    val selected =
                        currentRoute?.startsWith(
                            destination.routePrefix
                        ) == true

                    BottomNavigationItem(
                        destination = destination,
                        selected = selected,
                        enabled = isEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (!selected && isEnabled) {
                                navigateBottom(
                                    destination.route
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavigationItem(
    destination: BottomDestination,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> {
                colors.onSurface.copy(alpha = 0.30f)
            }
            selected -> {
                colors.primary
            }
            else -> {
                colors.onSurface.copy(alpha = 0.60f)
            }
        },
        animationSpec = tween(200),
        label = "navigationColor"
    )

    val indicatorColor by animateColorAsState(
        targetValue = if (selected && enabled) {
            colors.primary
        } else {
            Color.Transparent
        },
        label = "navigationIndicatorColor"
    )

    val indicatorWidth by animateDpAsState(
        targetValue = if (selected) 24.dp else 0.dp,
        animationSpec = tween(220),
        label = "navigationIndicatorWidth"
    )

    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.10f else 1f,
        animationSpec = tween(200),
        label = "navigationIconScale"
    )

    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(12.dp))
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(indicatorColor)
        )

        Spacer(Modifier.height(6.dp))

        Icon(
            imageVector = destination.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer(
                    scaleX = iconScale,
                    scaleY = iconScale
                )
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = destination.label,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}