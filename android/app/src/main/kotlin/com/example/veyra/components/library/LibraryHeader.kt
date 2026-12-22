package com.example.veyra.components.library

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.veyra.components.animations.WaveBars

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryHeader(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    musicCount: Int,
    isSyncing: Boolean,
    onAppearanceClick: () -> Unit,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    val background = lerp(
        colors.background,
        colors.primary,
        0.035f
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerp(
                            colors.background,
                            colors.primary,
                            0.20f
                        ),
                        lerp(
                            colors.background,
                            colors.primary,
                            0.08f
                        ),
                        background
                    )
                )
            )
            .windowInsetsPadding(
                TopAppBarDefaults.windowInsets
            )
            .padding(
                start = 16.dp,
                end = 16.dp,
                bottom = 4.dp
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WaveBars(colors.primary)

            Spacer(Modifier.width(8.dp))

            Text(
                text = "Veyra",
                color = colors.primary,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Spacer(Modifier.weight(1f))

            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = colors.primary,
                    strokeWidth = 2.dp
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Sync...",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
            }

            IconButton(
                onClick = onAppearanceClick,
                enabled = enabled
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Apparence",
                    tint = colors.primary
                )
            }
        }

        Column {
            Text(
                text = "Ma musique",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                color = colors.onBackground
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = "$musicCount morceau${if (musicCount == 1) "" else "x"}",
                color = colors.onBackground.copy(
                    alpha = 0.65f
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        LibrarySearchField(
            text = searchText,
            onValueChange = onSearchTextChange,
            enabled = enabled
        )

        LibraryTabSelector(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            enabled = enabled
        )
    }
}

@Composable
private fun LibrarySearchField(
    text: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                lerp(
                    colors.surface,
                    colors.primary,
                    0.06f
                )
            )
            .border(
                width = 1.dp,
                color = colors.onSurface.copy(alpha = 0.10f),
                shape = shape
            )
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = colors.onSurface.copy(alpha = 0.65f),
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(10.dp))

        BasicTextField(
            value = text,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            singleLine = true,
            cursorBrush = SolidColor(colors.primary),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = colors.onSurface
            ),
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = "Rechercher...",
                            color = colors.onSurface.copy(
                                alpha = 0.45f
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    innerTextField()
                }
            }
        )

        if (text.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                enabled = enabled
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Effacer",
                    tint = colors.onSurface.copy(alpha = 0.65f)
                )
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
    }
}

@Composable
private fun LibraryTabSelector(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    enabled: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val tabs = listOf("Chansons", "Artistes", "Albums")
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                colors.surface.copy(alpha = 0.8f)
            )
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        tabs.forEach { tab ->

            val selected = selectedTab == tab

            val backgroundColor by animateColorAsState(
                targetValue = if (selected) {
                    colors.primary.copy(alpha = 0.16f)
                } else {
                    Color.Transparent
                },
                label = "tabBackground"
            )

            val textColor by animateColorAsState(
                targetValue = if (selected) {
                    colors.primary
                } else {
                    colors.onSurface
                },
                label = "tabText"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(shape)
                    .background(backgroundColor)
                    .border(
                        width = 1.dp,
                        color = if (selected) {
                            colors.primary.copy(alpha = 0.45f)
                        } else {
                            Color.Transparent
                        },
                        shape = shape
                    )
                    .clickable(enabled = enabled) {
                        onTabSelected(tab)
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab,
                    color = textColor,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}