package com.example.veyra.components.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.veyra.R
import com.example.veyra.model.Music
import com.example.veyra.model.data.MusicHolder
import com.example.veyra.components.animations.playingTrackBackground

// ==================================
// SEPARATEUR ALPHABETIQUE
// ==================================

@Composable
fun LibrarySectionHeader(
    letter: String
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 12.dp,
                top = 14.dp,
                bottom = 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = letter,
            color = colors.primary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    colors.onBackground.copy(alpha = 0.12f)
                )
        )
    }
}

// ==================================
// POCHETTE
// ==================================

@Composable
private fun LibraryCover(
    music: Music?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val fallback = music?.image
        ?: R.drawable.default_album_cover

    val imageData: Any = music?.coverPath
        ?.takeIf { it.isNotBlank() }
        ?: fallback

    val request = remember(
        context,
        imageData,
        fallback
    ) {
        ImageRequest.Builder(context)
            .data(imageData)
            .crossfade(true)
            .error(fallback)
            .fallback(fallback)
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

// ==================================
// LIGNE D'UN MORCEAU
// ==================================

@Composable
fun LibrarySongRow(
    music: Music,
    onClick: () -> Unit,
    onEditClick: (Music) -> Unit,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    val isNext by remember(music) {
        derivedStateOf {
            MusicHolder.isNext(music)
        }
    }

    val isCurrent =
        MusicHolder.getCurrent()?.uri == music.uri

    val artist = music.artist
        ?.takeIf {
            it.isNotBlank() &&
                    !it.equals("Unknown Artist", ignoreCase = true)
        }
        ?: "Artiste inconnu"

    val album = music.album?.takeIf {
        it.isNotBlank() &&
                !it.equals("Unknown Album", ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .playingTrackBackground(
                    isCurrent = isCurrent,
                    accent = colors.primary
                )
                .clickable(
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(
                    start = 6.dp,
                    top = 7.dp,
                    bottom = 7.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LibraryCover(
                music = music,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = music.name,
                    color = if (isCurrent) {
                        colors.primary
                    } else {
                        colors.onBackground
                    },
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = if (album != null) {
                        "$artist • $album"
                    } else {
                        artist
                    },
                    color = colors.onBackground.copy(
                        alpha = 0.65f
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Ajout ou retrait de la file de lecture.
            IconButton(
                enabled = enabled && !isNext,
                onClick = {
                    if (!MusicHolder.isInQueue(music)) {
                        MusicHolder.addInQueue(music)
                    } else {
                        MusicHolder.removeFromQueue(music)
                    }
                }
            ) {
                Icon(
                    painter = painterResource(
                        R.drawable.ic_double_arrow
                    ),
                    contentDescription = "Ajouter ou retirer de la file",
                    tint = if (isNext || !enabled) {
                        colors.onBackground.copy(alpha = 0.25f)
                    } else {
                        colors.primary
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            // Menu contextuel.
            IconButton(
                enabled = enabled,
                onClick = {
                    onEditClick(music)
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = "Modifier les métadonnées",
                    tint = if (enabled) {
                        colors.primary
                    } else {
                        colors.onBackground.copy(alpha = 0.25f)
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 68.dp)
                .height(1.dp)
                .background(
                    colors.onBackground.copy(alpha = 0.08f)
                )
        )
    }
}

// ==================================
// LIGNE D'UN ARTISTE
// ==================================

@Composable
fun LibraryArtistRow(
    artist: String,
    songs: List<Music>,
    onClick: () -> Unit,
    onDeleteConfirmed: (String, String) -> Unit,
    canBeDeleted: Boolean = true,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    val initials = remember(artist) {
        artist.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull {
                it.firstOrNull()?.uppercaseChar()
            }
            .joinToString("")
            .ifBlank { "?" }
    }

    val avatarColor = remember(artist) {
        val palette = listOf(
            Color(0xFF287D69),
            Color(0xFF536795),
            Color(0xFF8A4F78),
            Color(0xFF7A6743),
            Color(0xFF625398),
            Color(0xFF9B5353)
        )

        val index =
            (artist.lowercase().hashCode() and Int.MAX_VALUE) %
                    palette.size

        palette[index]
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(
                    start = 16.dp,
                    end = 4.dp,
                    top = 7.dp,
                    bottom = 7.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                avatarColor,
                                avatarColor.copy(alpha = 0.4f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = artist,
                    color = colors.onBackground,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${songs.size} chanson${if (songs.size == 1) "" else "s"}",
                    color = colors.onBackground.copy(
                        alpha = 0.65f
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (canBeDeleted) {
                LibraryDeleteMenu(
                    text = artist,
                    type = "artist",
                    enabled = enabled,
                    onDeleteConfirmed = onDeleteConfirmed
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 80.dp, end = 12.dp)
                .height(1.dp)
                .background(
                    colors.onBackground.copy(alpha = 0.08f)
                )
        )
    }
}

// ==================================
// CARTE D'UN ALBUM
// ==================================

@Composable
fun LibraryAlbumCard(
    album: String,
    songs: List<Music>,
    onClick: () -> Unit,
    onDeleteConfirmed: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    canBeDeleted: Boolean = true,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)

    val music = songs.firstOrNull {
        !it.coverPath.isNullOrBlank()
    } ?: songs.firstOrNull()

    Column(
        modifier = modifier
            .clip(shape)
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
    ) {
        LibraryCover(
            music = music,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .background(colors.surface)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = album,
                    color = colors.onBackground,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${songs.size} chanson${if (songs.size == 1) "" else "s"}",
                    color = colors.onBackground.copy(
                        alpha = 0.65f
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (canBeDeleted) {
                LibraryDeleteMenu(
                    text = album,
                    type = "album",
                    enabled = enabled,
                    onDeleteConfirmed = onDeleteConfirmed
                )
            } else {
                Spacer(Modifier.height(48.dp))
            }
        }
    }
}

// ==================================
// MENU DE SUPPRESSION
// ==================================

@Composable
private fun LibraryDeleteMenu(
    text: String,
    type: String,
    enabled: Boolean,
    onDeleteConfirmed: (String, String) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    var showMenu by remember(text, type) {
        mutableStateOf(false)
    }

    var showDialog by remember(text, type) {
        mutableStateOf(false)
    }

    LaunchedEffect(enabled) {
        if (!enabled) {
            showMenu = false
            showDialog = false
        }
    }

    Box {
        IconButton(
            enabled = enabled,
            onClick = { showMenu = true }
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Options",
                tint = colors.onBackground.copy(
                    alpha = 0.65f
                )
            )
        }

        DropdownMenu(
            expanded = showMenu && enabled,
            onDismissRequest = {
                showMenu = false
            }
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Supprimer",
                        color = colors.error
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(
                            R.drawable.ic_delete
                        ),
                        contentDescription = null,
                        tint = colors.error,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = {
                    showMenu = false
                    showDialog = true
                }
            )
        }
    }

    if (showDialog && enabled) {

        val identifier = if (type == "artist") {
            "l'artiste"
        } else {
            "l'album"
        }

        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            title = {
                Text("Confirmation")
            },
            text = {
                Text(
                    "Êtes-vous sûr de vouloir supprimer $identifier \"$text\" ?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialog = false

                        onDeleteConfirmed(
                            type,
                            text
                        )
                    }
                ) {
                    Text(
                        text = "Supprimer",
                        color = colors.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}