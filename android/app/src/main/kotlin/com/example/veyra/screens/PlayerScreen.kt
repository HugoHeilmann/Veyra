package com.example.veyra.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.veyra.model.Music
import com.example.veyra.model.data.MusicHolder
import com.example.veyra.model.data.MusicPlayerManager
import com.example.veyra.service.notifications.NotificationService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlayerScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val music = MusicHolder.currentMusic
    val scope = rememberCoroutineScope()

    val accent = playerAccentColor()

    val onAccent = if (accent.luminance() > 0.179f) {
        Color.Black
    } else {
        Color.White
    }

    val onBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate(
                navController.graph.startDestinationId
            )
        }
    }

    if (music == null) {
        EmptyPlayerScreen(
            onBack = onBack
        )
        return
    }

    // ==================================
    // ÉTATS DE LECTURE
    // ==================================

    var isPlaying by remember {
        mutableStateOf(MusicPlayerManager.isPlaying())
    }

    var currentTime by remember {
        mutableFloatStateOf(0f)
    }

    var duration by remember {
        mutableFloatStateOf(0f)
    }

    var sliderPosition by remember {
        mutableFloatStateOf(0f)
    }

    var isUserSeeking by remember {
        mutableStateOf(false)
    }

    var isShuffled by remember {
        mutableStateOf(MusicHolder.isShuffled)
    }

    // ==================================
    // ANIMATIONS
    // ==================================

    var prevBounce by remember {
        mutableStateOf(0.dp)
    }

    var nextBounce by remember {
        mutableStateOf(0.dp)
    }

    val animatedPrevBounce by animateDpAsState(
        targetValue = prevBounce,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 800f
        ),
        label = "prevBounce"
    )

    val animatedNextBounce by animateDpAsState(
        targetValue = nextBounce,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 800f
        ),
        label = "nextBounce"
    )

    // ==================================
    // INITIALISATION DE LA LECTURE
    // ==================================

    LaunchedEffect(music.uri) {
        val isSameMusic =
            MusicPlayerManager.getCurrentMusic()?.uri == music.uri

        if (!isSameMusic) {
            MusicPlayerManager.playMusic(
                context,
                music
            ) { durationMs ->
                duration = durationMs / 1000f
                isPlaying = true
            }
        } else {
            duration =
                MusicPlayerManager.getDuration() / 1000f

            currentTime =
                MusicPlayerManager.getCurrentPosition() / 1000f

            sliderPosition = currentTime

            isPlaying =
                MusicPlayerManager.isPlaying()
        }
    }

    // ==================================
    // SYNCHRONISATION DE LA PROGRESSION
    // ==================================

    LaunchedEffect(Unit) {
        while (true) {
            isPlaying = MusicPlayerManager.isPlaying()
            isShuffled = MusicHolder.isShuffled

            if (isPlaying) {
                val pos =
                    MusicPlayerManager.getCurrentPosition() / 1000f

                val dur =
                    MusicPlayerManager.getDuration() / 1000f

                duration = dur.coerceAtLeast(1f)

                currentTime = pos.coerceIn(
                    0f,
                    duration
                )

                if (!isUserSeeking) {
                    sliderPosition = currentTime
                }
            }

            delay(500L)
        }
    }

    // ==================================
    // INTERFACE
    // ==================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color(0xFF101114))
    ) {
        PlayerArtworkBackground(music)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerTopBar(
                title = MusicHolder.contextListName.ifBlank {
                    "Lecture en cours"
                },
                contentColor = Color.White,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ==================================
                // POCHETTE
                // ==================================

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Crossfade(
                        targetState = music,
                        modifier = Modifier
                            .sizeIn(
                                maxWidth = 340.dp,
                                maxHeight = 340.dp
                            )
                            .aspectRatio(1f),
                        label = "artworkTransition"
                    ) { animatedMusic ->
                        PlayerArtwork(
                            music = animatedMusic,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ==================================
                // INFORMATIONS
                // ==================================

                Crossfade(
                    targetState = music,
                    modifier = Modifier.fillMaxWidth(),
                    label = "musicInformationTransition"
                ) { animatedMusic ->
                    PlayerMusicInformation(
                        music = animatedMusic
                    )
                }

                Spacer(Modifier.height(14.dp))

                // ==================================
                // COMMANDES
                // ==================================

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(
                        1.dp,
                        accent.copy(alpha = 0.18f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 10.dp,
                                vertical = 10.dp
                            )
                    ) {
                        PlayerShuffleButton(
                            isShuffled = isShuffled,
                            onClick = {
                                MusicHolder.enableShuffle(
                                    !isShuffled
                                )

                                isShuffled =
                                    MusicHolder.isShuffled
                            }
                        )

                        PlayerProgress(
                            position = sliderPosition,
                            duration = duration,
                            onValueChange = { value ->
                                isUserSeeking = true
                                sliderPosition = value
                            },
                            onValueChangeFinished = {
                                MusicPlayerManager.seekTo(
                                    (sliderPosition * 1000).toInt()
                                )

                                currentTime = sliderPosition
                                isUserSeeking = false
                            }
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // ==================================
                            // RECULER DE 10 SECONDES
                            // ==================================

                            PlayerControlButton(
                                icon = Icons.Default.Replay10,
                                description = "Reculer de 10 secondes",
                                modifier = Modifier.weight(1f),
                                iconSize = 25.dp,
                                onClick = {
                                    val newPosition =
                                        MusicPlayerManager.rewind10Seconds()

                                    sliderPosition = newPosition
                                    currentTime = newPosition
                                }
                            )

                            // ==================================
                            // PRÉCÉDENT
                            // ==================================

                            PlayerControlButton(
                                icon = Icons.Default.SkipPrevious,
                                description = "Morceau précédent",
                                modifier = Modifier
                                    .weight(1f)
                                    .offset(x = animatedPrevBounce),
                                iconSize = 34.dp,
                                onClick = {
                                    scope.launch {
                                        prevBounce = (-8).dp

                                        delay(120L)

                                        MusicHolder.playPrevious(
                                            context
                                        )

                                        prevBounce = 0.dp
                                    }
                                }
                            )

                            // ==================================
                            // LECTURE / PAUSE
                            // ==================================

                            Box(
                                modifier = Modifier.weight(1.45f),
                                contentAlignment = Alignment.Center
                            ) {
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

                                        try {
                                            NotificationService
                                                .startOrUpdate(context)
                                        } catch (_: Exception) {
                                        }
                                    },
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(
                                            color = accent,
                                            shape = CircleShape
                                        )
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) {
                                            Icons.Default.Pause
                                        } else {
                                            Icons.Default.PlayArrow
                                        },
                                        contentDescription = if (isPlaying) {
                                            "Mettre en pause"
                                        } else {
                                            "Lancer la lecture"
                                        },
                                        modifier = Modifier.size(34.dp),
                                        tint = onAccent
                                    )
                                }
                            }

                            // ==================================
                            // SUIVANT
                            // ==================================

                            PlayerControlButton(
                                icon = Icons.Default.SkipNext,
                                description = "Morceau suivant",
                                modifier = Modifier
                                    .weight(1f)
                                    .offset(x = animatedNextBounce),
                                iconSize = 34.dp,
                                onClick = {
                                    scope.launch {
                                        nextBounce = 8.dp

                                        delay(120L)

                                        MusicHolder.playNext(context)

                                        nextBounce = 0.dp
                                    }
                                }
                            )

                            // ==================================
                            // AVANCER DE 10 SECONDES
                            // ==================================

                            PlayerControlButton(
                                icon = Icons.Default.Forward10,
                                description = "Avancer de 10 secondes",
                                modifier = Modifier.weight(1f),
                                iconSize = 25.dp,
                                onClick = {
                                    val newPosition =
                                        MusicPlayerManager.forward10Seconds()

                                    sliderPosition = newPosition
                                    currentTime = newPosition
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================================
// BACKGROUND DYNAMIQUE
// ==================================

@Composable
private fun PlayerArtworkBackground(
    music: Music
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        Crossfade(
            targetState = music,
            modifier = Modifier.fillMaxSize(),
            label = "playerBackgroundTransition"
        ) { animatedMusic ->

            val artwork = animatedMusic.coverPath
                ?.takeIf { it.isNotBlank() }
                ?: animatedMusic.image

            val request = remember(
                context,
                artwork
            ) {
                ImageRequest.Builder(context)
                    .data(artwork)
                    .size(48, 48)
                    .build()
            }

            AsyncImage(
                model = request,
                contentDescription = null,
                error = painterResource(animatedMusic.image),
                fallback = painterResource(animatedMusic.image),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.25f)
                    .blur(
                        radius = 42.dp,
                        edgeTreatment = BlurredEdgeTreatment.Unbounded
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.64f),
                        0.30f to Color.Black.copy(alpha = 0.56f),
                        0.55f to Color.Black.copy(alpha = 0.64f),
                        0.80f to Color.Black.copy(alpha = 0.78f),
                        1f to Color.Black.copy(alpha = 0.90f)
                    )
                )
        )
    }
}

// ==================================
// TOP BAR
// ==================================

@Composable
private fun PlayerTopBar(
    title: String,
    contentColor: Color,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 16.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(44.dp)
                .background(
                    color = contentColor.copy(alpha = 0.10f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retour",
                tint = contentColor,
                modifier = Modifier.size(23.dp)
            )
        }

        Text(
            text = title,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 54.dp)
        )
    }
}

// ==================================
// POCHETTE CENTRALE
// ==================================

@Composable
private fun PlayerArtwork(
    music: Music,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val artwork = music.coverPath
        ?.takeIf { it.isNotBlank() }
        ?: music.image

    val request = remember(
        context,
        artwork
    ) {
        ImageRequest.Builder(context)
            .data(artwork)
            .crossfade(true)
            .build()
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 12.dp,
        color = Color(0xFF202124),
        border = BorderStroke(
            1.dp,
            Color.White.copy(alpha = 0.15f)
        )
    ) {
        AsyncImage(
            model = request,
            contentDescription = "Pochette de ${music.name}",
            placeholder = painterResource(music.image),
            error = painterResource(music.image),
            fallback = painterResource(music.image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ==================================
// INFORMATIONS DU MORCEAU
// ==================================

@Composable
private fun PlayerMusicInformation(
    music: Music
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = music.name,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 28.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = music.artist
                ?.takeIf { it.isNotBlank() }
                ?: "Artiste inconnu",
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = music.album
                ?.takeIf { it.isNotBlank() }
                ?: "Album inconnu",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================================
// SHUFFLE
// ==================================

@Composable
private fun PlayerShuffleButton(
    isShuffled: Boolean,
    onClick: () -> Unit
) {
    val accent = playerAccentColor()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(50),
            color = if (isShuffled) {
                accent.copy(alpha = 0.15f)
            } else {
                Color.White.copy(alpha = 0.05f)
            },
            border = BorderStroke(
                1.dp,
                if (isShuffled) {
                    accent.copy(alpha = 0.45f)
                } else {
                    Color.White.copy(alpha = 0.12f)
                }
            )
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 6.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = if (isShuffled) {
                        Icons.Default.Shuffle
                    } else {
                        Icons.Default.Loop
                    },
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = accent
                )

                Text(
                    text = if (isShuffled) {
                        "Lecture aléatoire"
                    } else {
                        "Lecture dans l'ordre"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

// ==================================
// PROGRESSION
// ==================================

@Composable
private fun PlayerProgress(
    position: Float,
    duration: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    val accent = playerAccentColor()
    val safeDuration = duration.coerceAtLeast(0f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Slider(
            value = position.coerceIn(
                0f,
                safeDuration
            ),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            enabled = safeDuration > 0f,
            valueRange = 0f..safeDuration.coerceAtLeast(1f),
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = accent.copy(alpha = 0.30f),
                disabledThumbColor = accent.copy(alpha = 0.35f),
                disabledActiveTrackColor = accent.copy(alpha = 0.25f),
                disabledInactiveTrackColor = Color.White.copy(
                    alpha = 0.10f
                )
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(
                    position.coerceIn(
                        0f,
                        safeDuration
                    ).toInt()
                ),
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = formatTime(safeDuration.toInt()),
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

// ==================================
// CONTRÔLES
// ==================================

@Composable
private fun PlayerControlButton(
    icon: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp,
    onClick: () -> Unit
) {
    val accent = playerAccentColor()

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                modifier = Modifier.size(iconSize),
                tint = accent
            )
        }
    }
}

// ==================================
// ÉCRAN VIDE
// ==================================

@Composable
private fun EmptyPlayerScreen(
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val iconSize = 108.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.primary.copy(alpha = 0.16f),
                        colors.background,
                        colors.background
                    )
                )
            )
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar(
            title = "Lecteur",
            contentColor = colors.onBackground,
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(iconSize)
                        .background(
                            color = colors.primary.copy(alpha = 0.08f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(iconSize * 0.75f)
                            .background(
                                color = colors.primary.copy(alpha = 0.12f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(iconSize * 0.40f),
                            tint = colors.primary
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Rien en cours de lecture",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = colors.onBackground
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Sélectionne un morceau dans ta bibliothèque pour profiter de ta musique.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = colors.onBackground.copy(alpha = 0.70f)
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .widthIn(max = 300.dp)
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = "Revenir en arrière",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ==================================
// COULEUR PRIMARY ADAPTATIVE
// ==================================

@Composable
private fun playerAccentColor(): Color {
    val primary = MaterialTheme.colorScheme.primary

    return remember(primary) {
        val base = primary.copy(alpha = 1f)

        val backgroundLuminance =
            Color(0xFF505050).luminance()

        val minimumLuminance =
            3f * (backgroundLuminance + 0.05f) - 0.05f

        var result = base

        for (i in 1..20) {
            if (result.luminance() >= minimumLuminance) {
                break
            }

            result = lerp(
                base,
                Color.White,
                i / 20f
            )
        }

        result
    }
}

// ==================================
// FORMATAGE DU TEMPS
// ==================================

private fun formatTime(
    seconds: Int
): String {
    val safeSeconds = seconds.coerceAtLeast(0)

    return "%d:%02d".format(
        safeSeconds / 60,
        safeSeconds % 60
    )
}