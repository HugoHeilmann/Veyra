package com.example.veyra.screens

import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.veyra.AppUIViewModel
import com.example.veyra.components.download.*
import com.example.veyra.components.library.LibrarySongRow
import com.example.veyra.model.Music
import com.example.veyra.model.convert.DownloadHolder
import com.example.veyra.model.data.MusicHolder
import com.example.veyra.model.metadata.PlaylistManager
import com.example.veyra.service.DownloadService
import com.example.veyra.utils.buildDownloadArtist
import com.example.veyra.utils.extractMainArtist
import com.example.veyra.utils.vibrateBrieflyIfAllowed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadScreen(
    context: Context = LocalContext.current,
    onDownloadedMusicClick: (Music) -> Unit = {},
    onDownloadedMusicEditClick: (Music) -> Unit = {}
) {
    val appUiVm: AppUIViewModel =
        viewModel(context as ComponentActivity)

    val colors = MaterialTheme.colorScheme

    // Formulaire
    var url by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var artist by rememberSaveable { mutableStateOf("") }
    var album by rememberSaveable { mutableStateOf("") }

    val feats = remember {
        mutableStateListOf<String>()
    }

    val selectedPlaylists = remember {
        mutableStateListOf<String>()
    }

    val playlists = remember(context) {
        PlaylistManager.getAllNames(context)
    }

    var restoreArtistSelector by remember {
        mutableStateOf<(() -> Unit)?>(null)
    }

    // Téléchargement
    val status by DownloadHolder.status
    val state by DownloadHolder.state
    val progress by DownloadHolder.progress
    val isLoading by DownloadHolder.isLoading
    val downloadedMusic by DownloadHolder.downloadedMusic

    var showCancelDialog by remember {
        mutableStateOf(false)
    }

    var showVerificationDialog by remember {
        mutableStateOf(false)
    }

    var lastHandledTerminalStatus by remember {
        mutableStateOf("")
    }

    // Pochette
    val cover = rememberDownloadCoverState(
        context = context,
        url = url
    )

    fun clearForm() {
        url = ""
        title = ""
        artist = ""
        album = ""

        feats.clear()
        selectedPlaylists.clear()

        restoreArtistSelector?.invoke()
        cover.clear()
    }

    fun startDownload() {
        lastHandledTerminalStatus = ""

        DownloadHolder.status.value = "Extraction…"
        DownloadHolder.state.intValue = 0
        DownloadHolder.isLoading.value = true
        DownloadHolder.downloadedMusic.value = null

        val intent = Intent(
            context,
            DownloadService::class.java
        ).apply {
            putExtra("url", url)
            putExtra("coverPath", cover.path)
            putExtra("title", title)
            putExtra("artist", buildDownloadArtist(artist, feats))
            putExtra("album", album.trim().ifBlank { "Unknown Album" })
            putStringArrayListExtra(
                "playlists",
                ArrayList(selectedPlaylists)
            )
        }

        context.startService(intent)
    }

    fun cancelDownload() {
        DownloadHolder.status.value = "Téléchargement annulé"
        DownloadHolder.state.intValue = -1
        DownloadHolder.progress.floatValue = 0f

        val intent = Intent(
            context,
            DownloadService::class.java
        ).apply {
            action = DownloadService.ACTION_CANCEL
        }

        context.startService(intent)
    }

    fun handleDownloadClick() {
        if (isLoading) {
            showCancelDialog = true
            return
        }

        val alreadyExists = MusicHolder.getMusicList().any { music ->
            music.name.equals(title.trim(), ignoreCase = true) &&
                    extractMainArtist(music.artist)
                        ?.equals(artist, ignoreCase = true) == true
        }

        if (alreadyExists) {
            showVerificationDialog = true
        } else {
            startDownload()
        }
    }

    LaunchedEffect(state) {
        if (
            state == 0 ||
            status == lastHandledTerminalStatus
        ) {
            return@LaunchedEffect
        }

        lastHandledTerminalStatus = status
        vibrateBrieflyIfAllowed(context)

        if (state > 0) {
            appUiVm.refreshDisplayedMusicsFromHolder()
            clearForm()
        }
    }

    Scaffold(
        containerColor = lerp(
            colors.background,
            colors.primary,
            0.035f
        ),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            DownloadHeader()
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 16.dp,
                    vertical = 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DownloadForm(
                url = url,
                title = title,
                artist = artist,
                album = album,
                feats = feats.toList(),
                cover = cover,
                playlists = playlists,
                selectedPlaylists = selectedPlaylists,
                enabled = !isLoading,
                onUrlChange = { url = it },
                onTitleChange = { title = it },
                onArtistChange = { artist = it },
                onAlbumChange = { album = it },
                onFeatsChange = {
                    feats.clear()
                    feats.addAll(it)
                },
                onPlaylistChange = {
                    selectedPlaylists.clear()
                    selectedPlaylists.addAll(it)
                },
                onArtistRefCreated = {
                    restoreArtistSelector = it
                }
            )

            DownloadActionButton(
                isLoading = isLoading,
                enabled = isLoading ||
                        (
                                url.isNotBlank() &&
                                        (!cover.isLoading || cover.isCustom)
                                ),
                onClick = ::handleDownloadClick
            )

            DownloadStatus(
                status = status,
                state = state,
                progress = progress,
                isLoading = isLoading
            )

            downloadedMusic?.let { music ->
                Text(
                    text = "Dernier téléchargement",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                LibrarySongRow(
                    music = music,
                    onClick = {
                        onDownloadedMusicClick(music)
                        MusicHolder.setContextName(
                            "Musique téléchargée"
                        )
                    },
                    onEditClick = onDownloadedMusicEditClick
                )
            }
        }
    }

    if (showVerificationDialog) {
        DownloadConfirmationDialog(
            title = "Lancer le téléchargement ?",
            message = "Une musique portant ce titre et cet artiste existe déjà. Souhaites-tu continuer ?",
            confirmText = "Continuer",
            dismissText = "Annuler",
            onConfirm = {
                showVerificationDialog = false
                startDownload()
            },
            onDismiss = {
                showVerificationDialog = false
            }
        )
    }

    if (showCancelDialog && isLoading) {
        DownloadConfirmationDialog(
            title = "Arrêter le téléchargement ?",
            message = "Es-tu sûr de vouloir annuler le téléchargement en cours ?",
            confirmText = "Arrêter",
            dismissText = "Continuer",
            onConfirm = {
                showCancelDialog = false
                cancelDownload()
            },
            onDismiss = {
                showCancelDialog = false
            }
        )
    }
}