package com.example.veyra.components.download

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.graphics.Color as AndroidColor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.veyra.R
import com.example.veyra.utils.FileUtils
import com.example.veyra.utils.extractYoutubeVideoId
import com.example.veyra.utils.downloadYoutubeThumbnailToInternalStorage
import com.yalantis.ucrop.UCrop
import kotlinx.coroutines.delay
import java.io.File

data class DownloadCoverState(
    val path: String?,
    val version: Int,
    val isCustom: Boolean,
    val isLoading: Boolean,
    val hasVideoId: Boolean,
    val choose: () -> Unit,
    val restore: () -> Unit,
    val clear: () -> Unit
)

@Composable
fun rememberDownloadCoverState(
    context: Context,
    url: String
): DownloadCoverState {

    var youtubeCoverPath by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var youtubeCoverVideoId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var customCoverPath by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var coverVersion by rememberSaveable {
        mutableIntStateOf(0)
    }

    var reloadVersion by remember {
        mutableIntStateOf(0)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    val videoId = remember(url) {
        extractYoutubeVideoId(url)
    }

    val youtubeCoverForCurrentVideo =
        youtubeCoverPath.takeIf {
            videoId != null &&
                    youtubeCoverVideoId == videoId
        }

    val cropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode != Activity.RESULT_OK) {
            return@rememberLauncherForActivityResult
        }

        val data = result.data
            ?: return@rememberLauncherForActivityResult

        val croppedUri = UCrop.getOutput(data)

        if (croppedUri != null) {
            val copiedPath =
                FileUtils.copyImageToInternalStorage(
                    context = context,
                    uri = croppedUri,
                    musicId = "download_${System.currentTimeMillis()}"
                )

            if (copiedPath != null) {
                customCoverPath = copiedPath
                coverVersion++
            } else {
                Toast.makeText(
                    context,
                    "Impossible de copier l'image",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        uri?.let { sourceUri ->

            runCatching {
                context.contentResolver
                    .takePersistableUriPermission(
                        sourceUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
            }

            val destinationUri = Uri.fromFile(
                File(
                    context.cacheDir,
                    "cropped_cover_${System.currentTimeMillis()}.jpg"
                )
            )

            val cropOptions = UCrop.Options().apply {
                setToolbarTitle("Recadrer l'image")
                setToolbarColor(AndroidColor.BLACK)
                setStatusBarColor(AndroidColor.BLACK)
                setToolbarWidgetColor(AndroidColor.WHITE)
                setActiveControlsWidgetColor(AndroidColor.WHITE)
                setHideBottomControls(false)
                setMaxScaleMultiplier(5f)
                setImageToCropBoundsAnimDuration(200)
                setMaxBitmapSize(1000)
            }

            val intent = UCrop.of(
                sourceUri,
                destinationUri
            )
                .withAspectRatio(1f, 1f)
                .withMaxResultSize(1000, 1000)
                .withOptions(cropOptions)
                .getIntent(context)

            cropLauncher.launch(intent)
        }
    }

    LaunchedEffect(videoId, reloadVersion) {

        if (videoId == null) {
            youtubeCoverPath = null
            youtubeCoverVideoId = null
            isLoading = false

            return@LaunchedEffect
        }

        if (
            youtubeCoverVideoId == videoId &&
            youtubeCoverPath?.let { File(it).isFile } == true
        ) {
            isLoading = false
            return@LaunchedEffect
        }

        youtubeCoverPath = null
        youtubeCoverVideoId = null
        isLoading = true

        try {
            delay(700)

            val downloadedCover =
                downloadYoutubeThumbnailToInternalStorage(
                    context = context,
                    videoId = videoId
                )

            if (downloadedCover != null) {
                youtubeCoverPath = downloadedCover
                youtubeCoverVideoId = videoId
                coverVersion++
            }
        } finally {
            isLoading = false
        }
    }

    return DownloadCoverState(
        path = customCoverPath
            ?: youtubeCoverForCurrentVideo,

        version = coverVersion,

        isCustom = customCoverPath != null,

        isLoading = isLoading,

        hasVideoId = videoId != null,

        choose = {
            imagePicker.launch(arrayOf("image/*"))
        },

        restore = {
            customCoverPath = null
            coverVersion++

            if (
                videoId != null &&
                youtubeCoverForCurrentVideo == null &&
                !isLoading
            ) {
                reloadVersion++
            }
        },

        clear = {
            youtubeCoverPath = null
            youtubeCoverVideoId = null
            customCoverPath = null
            coverVersion++
        }
    )
}

@Composable
fun DownloadCoverPreview(
    cover: DownloadCoverState,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    val defaultCover = R.drawable.default_album_cover

    val imageRequest = remember(
        context,
        cover.path,
        cover.version
    ) {
        ImageRequest.Builder(context)
            .data(cover.path ?: defaultCover)
            .crossfade(true)
            .error(defaultCover)
            .fallback(defaultCover)
            .memoryCacheKey(
                "${cover.path ?: defaultCover}-${cover.version}"
            )
            .diskCacheKey(
                "${cover.path ?: defaultCover}-${cover.version}"
            )
            .build()
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = lerp(
            colors.surface,
            colors.primary,
            0.06f
        ),
        border = BorderStroke(
            1.dp,
            colors.onSurface.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Pochette du morceau",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = "Modifier la pochette",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                enabled = enabled,
                                onClick = cover.choose
                            )
                    )

                    if (cover.isLoading && !cover.isCustom) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = when {
                            cover.isCustom ->
                                "Image personnalisée"

                            cover.isLoading ->
                                "Chargement de la miniature…"

                            cover.path != null ->
                                "Miniature YouTube"

                            cover.hasVideoId ->
                                "Miniature indisponible"

                            else ->
                                "Aucune pochette"
                        },
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    TextButton(
                        enabled = enabled,
                        onClick = cover.choose,
                        contentPadding = PaddingValues(
                            horizontal = 0.dp,
                            vertical = 4.dp
                        )
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_edit
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text("Modifier la pochette")
                    }

                    if (cover.isCustom) {
                        TextButton(
                            enabled = enabled,
                            onClick = cover.restore,
                            contentPadding = PaddingValues(
                                horizontal = 0.dp,
                                vertical = 4.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text("Restaurer YouTube")
                        }
                    }
                }
            }
        }
    }
}