package com.example.veyra.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.veyra.model.data.MusicHolder
import com.example.veyra.model.data.MusicPlayerManager

@Composable
fun MiniPlayerBar(
    navController: NavHostController
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    val music = MusicHolder.currentMusic ?: return

    val isPlaying = MusicPlayerManager.isPlaying()
    val isShuffled = MusicHolder.isShuffled

    val currentPosition =
        MusicPlayerManager.playbackPosition

    val duration =
        MusicPlayerManager.playbackDuration

    val targetProgress = if (duration > 0) {
        currentPosition.toFloat() / duration.toFloat()
    } else {
        0f
    }

    val animatedProgress = animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = 500,
            easing = LinearEasing
        ),
        label = "mini_player_progress"
    )

    val imageData: Any = music.coverPath
        ?.takeIf { it.isNotBlank() }
        ?: music.image

    val imageRequest = remember(
        context,
        imageData,
        music.image
    ) {
        ImageRequest.Builder(context)
            .data(imageData)
            .crossfade(true)
            .error(music.image)
            .fallback(music.image)
            .build()
    }

    val shape = RoundedCornerShape(16.dp)

    val onAccent = if (
        colors.primary.luminance() > 0.179f
    ) {
        Color.Black
    } else {
        Color.White
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 12.dp,
                vertical = 4.dp
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        lerp(
                            colors.surface,
                            colors.primary,
                            0.14f
                        ),
                        lerp(
                            colors.surface,
                            colors.primary,
                            0.04f
                        )
                    )
                )
            )
            .border(
                width = 1.dp,
                color = colors.primary.copy(
                    alpha = 0.15f
                ),
                shape = shape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 8.dp,
                    end = 2.dp,
                    top = 7.dp,
                    bottom = 7.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ==============================
            // POCHETTE ET INFORMATIONS
            // ==============================

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        navController.navigate("player")
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = "Pochette du morceau",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = music.name,
                        color = colors.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = music.artist ?: "Artiste inconnu",
                        color = colors.onSurface.copy(
                            alpha = 0.60f
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // ==============================
            // MODE ALEATOIRE
            // ==============================

            MiniPlayerControl(
                icon = if (isShuffled) {
                    Icons.Default.Shuffle
                } else {
                    Icons.Default.Loop
                },
                contentDescription = if (isShuffled) {
                    "Désactiver le mode aléatoire"
                } else {
                    "Activer le mode aléatoire"
                },
                tint = if (isShuffled) {
                    colors.primary
                } else {
                    colors.onSurface.copy(alpha = 0.60f)
                },
                onClick = {
                    MusicHolder.enableShuffle(
                        !isShuffled
                    )
                }
            )

            // ==============================
            // MORCEAU PRECEDENT
            // ==============================

            MiniPlayerControl(
                icon = Icons.Default.SkipPrevious,
                contentDescription = "Précédent",
                tint = colors.onSurface,
                onClick = {
                    MusicHolder.playPrevious(context)
                }
            )

            // ==============================
            // LECTURE / PAUSE
            // ==============================

            IconButton(
                onClick = {
                    if (isPlaying) {
                        MusicPlayerManager.pauseMusic(
                            context
                        )
                    } else {
                        MusicPlayerManager.playMusic(
                            context,
                            music
                        )
                    }
                },
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        contentDescription = if (isPlaying) {
                            "Pause"
                        } else {
                            "Lire"
                        },
                        tint = onAccent,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            // ==============================
            // MORCEAU SUIVANT
            // ==============================

            MiniPlayerControl(
                icon = Icons.Default.SkipNext,
                contentDescription = "Suivant",
                tint = colors.onSurface,
                onClick = {
                    MusicHolder.playNext(context)
                }
            )
        }

        // ==============================
        // BARRE DE PROGRESSION
        // ==============================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
        ) {
            LinearProgressIndicator(
                progress = {
                    animatedProgress.value
                },
                modifier = Modifier.fillMaxSize(),
                color = colors.primary,
                trackColor = colors.onSurface.copy(
                    alpha = 0.12f
                )
            )
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun MiniPlayerControl(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}