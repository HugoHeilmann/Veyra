package com.example.veyra.components.download

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.veyra.components.PlaylistSelector
import com.example.veyra.components.form.ArtistSelectorInput
import com.example.veyra.components.form.SelectorInput
import com.example.veyra.model.data.MusicHolder

@Composable
fun DownloadForm(
    url: String,
    title: String,
    artist: String,
    album: String,
    feats: List<String>,
    cover: DownloadCoverState,
    playlists: List<String>,
    selectedPlaylists: List<String>,
    enabled: Boolean,
    onUrlChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onArtistChange: (String) -> Unit,
    onAlbumChange: (String) -> Unit,
    onFeatsChange: (List<String>) -> Unit,
    onPlaylistChange: (List<String>) -> Unit,
    onArtistRefCreated: (() -> Unit) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = url,
            onValueChange = onUrlChange,
            enabled = enabled,
            label = { Text("Lien YouTube") },
            placeholder = { Text("https://youtu.be/...") },
            singleLine = true,
            shape = shape,
            modifier = Modifier.fillMaxWidth()
        )

        DownloadCoverPreview(
            cover = cover,
            enabled = enabled
        )

        Text(
            text = "Informations du morceau",
            color = colors.onBackground,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            enabled = enabled,
            label = { Text("Titre") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words
            ),
            singleLine = true,
            shape = shape,
            modifier = Modifier.fillMaxWidth()
        )

        ArtistSelectorInput(
            artists = MusicHolder.getArtistsAndFeats(),
            enabled = enabled,
            initialArtist = artist,
            initialFeats = feats,
            onArtistChange = onArtistChange,
            onFeatsChange = onFeatsChange,
            onRefCreated = onArtistRefCreated
        )

        SelectorInput(
            list = MusicHolder.getAlbumList(),
            placeholder = "Album",
            value = album,
            enabled = enabled,
            onValueChange = onAlbumChange
        )

        PlaylistSelector(
            playlists = playlists,
            selectedPlaylists = selectedPlaylists,
            enabled = enabled,
            onSelectionChange = onPlaylistChange
        )
    }
}