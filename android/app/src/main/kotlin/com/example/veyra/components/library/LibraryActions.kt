package com.example.veyra.components.library

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.veyra.model.data.MusicHolder

// ==================================
// BOUTON D'ACTION GENERIQUE
// ==================================

@Composable
private fun LibraryActionButton(
    text: String,
    imageVector: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    val contentColor = if (primary.luminance() > 0.179f) {
        Color.Black
    } else {
        Color.White
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 6.dp
            )
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = primary,
            contentColor = contentColor
        )
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(10.dp))

        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// ==================================
// LECTURE ALEATOIRE
// ==================================

@Composable
fun LibraryRandomButton(
    navController: NavHostController,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val songs = MusicHolder.getMusicList()

    LibraryActionButton(
        text = "Lecture aléatoire",
        imageVector = Icons.Default.PlayArrow,
        enabled = enabled && songs.isNotEmpty(),
        onClick = {
            if (songs.isNotEmpty()) {

                MusicHolder.isShuffled = true

                MusicHolder.setCurrentMusic(
                    context = context,
                    music = songs.random(),
                    contextName = "Toutes les musiques",
                    contextList = songs,
                    keepOrder = false
                )

                navController.navigate("player")
            }
        }
    )
}

// ==================================
// CREATION D'UN ARTISTE OU ALBUM
// ==================================

@Composable
fun LibraryCreateButton(
    navController: NavHostController,
    isArtistCreated: Boolean,
    enabled: Boolean = true
) {
    val context = LocalContext.current

    val artists = MusicHolder.getArtistList()
    val albums = MusicHolder.getAlbumList()

    val identifier = if (isArtistCreated) {
        "artiste"
    } else {
        "album"
    }

    var showDialog by remember(isArtistCreated) {
        mutableStateOf(false)
    }

    var createdName by remember(isArtistCreated) {
        mutableStateOf("")
    }

    LaunchedEffect(enabled) {
        if (!enabled) {
            showDialog = false
            createdName = ""
        }
    }

    fun tryCreateObject(): Boolean {

        val name = createdName.trim()

        if (name.isEmpty()) {
            Toast.makeText(
                context,
                "Le nom ne peut pas être vide.",
                Toast.LENGTH_SHORT
            ).show()

            return false
        }

        val alreadyExists = if (isArtistCreated) {
            artists.any {
                it.equals(name, ignoreCase = true)
            }
        } else {
            albums.any {
                it.equals(name, ignoreCase = true)
            }
        }

        if (alreadyExists) {
            Toast.makeText(
                context,
                "Un $identifier avec ce nom existe déjà.",
                Toast.LENGTH_SHORT
            ).show()

            return false
        }

        if (isArtistCreated) {
            MusicHolder.addArtist(name)
        } else {
            MusicHolder.addAlbum(name)
        }

        return true
    }

    LibraryActionButton(
        text = "Nouvel $identifier",
        imageVector = Icons.Default.Add,
        enabled = enabled &&
                artists.isNotEmpty() &&
                albums.isNotEmpty(),
        onClick = {
            showDialog = true
        }
    )

    if (showDialog && enabled) {

        AlertDialog(
            onDismissRequest = {
                showDialog = false
                createdName = ""
            },
            title = {
                Text("Nouvel $identifier")
            },
            text = {
                val focusRequester = remember {
                    FocusRequester()
                }

                OutlinedTextField(
                    value = createdName,
                    onValueChange = {
                        createdName = it
                    },
                    label = {
                        Text("Nom de l'$identifier")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )

                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tryCreateObject()) {

                            val encoded = Uri.encode(
                                createdName.trim()
                            )

                            showDialog = false
                            createdName = ""

                            navController.navigate(
                                "edit_artist_or_album/$encoded/$isArtistCreated"
                            )
                        }
                    }
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        createdName = ""
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}