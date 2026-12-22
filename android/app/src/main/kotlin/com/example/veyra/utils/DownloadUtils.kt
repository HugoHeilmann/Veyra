package com.example.veyra.utils

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

fun extractYoutubeVideoId(rawUrl: String): String? {
    val value = rawUrl.trim()

    if (value.isBlank()) return null

    val uri = Uri.parse(
        if (value.contains("://")) value
        else "https://$value"
    )

    val host = uri.host?.lowercase() ?: return null

    val videoId = when {

        host == "youtu.be" ->
            uri.pathSegments.firstOrNull()

        host == "youtube.com" ||
                host.endsWith(".youtube.com") -> {

            uri.getQueryParameter("v")
                ?: if (
                    uri.pathSegments.firstOrNull() in
                    listOf("shorts", "embed", "live")
                ) {
                    uri.pathSegments.getOrNull(1)
                } else {
                    null
                }
        }

        else -> null
    }

    return videoId?.takeIf {
        it.matches(Regex("[A-Za-z0-9_-]{11}"))
    }
}

suspend fun downloadYoutubeThumbnailToInternalStorage(
    context: Context,
    videoId: String
): String? = withContext(Dispatchers.IO) {

    var temporaryFile: File? = null

    try {
        val directory = File(context.filesDir, "covers")
        directory.mkdirs()

        val file = File(
            directory,
            "youtube_$videoId.jpg"
        )

        if (file.isFile && file.length() > 0L) {
            return@withContext file.absolutePath
        }

        val connection = URL(
            "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
        ).openConnection().apply {
            connectTimeout = 5000
            readTimeout = 7000
        }

        val tempFile = File.createTempFile(
            "youtube_",
            ".tmp",
            directory
        )

        temporaryFile = tempFile

        connection.getInputStream().use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        if (tempFile.length() == 0L) {
            return@withContext null
        }

        if (!tempFile.renameTo(file)) {
            tempFile.copyTo(
                target = file,
                overwrite = true
            )
        }

        file.absolutePath

    } catch (e: CancellationException) {
        throw e

    } catch (_: Exception) {
        null

    } finally {
        temporaryFile?.delete()
    }
}

fun extractMainArtist(rawArtist: String?): String? {
    if (rawArtist.isNullOrBlank()) return null

    return rawArtist
        .split(
            Regex(
                "\\s+(?i)(ft\\.?|feat\\.?|featuring|with|&|,|\\(|\\[)"
            )
        )
        .first()
        .trim()
}

fun buildDownloadArtist(
    artist: String,
    feats: List<String>
): String {
    val main = artist.trim()

    if (main.isBlank()) return ""

    val cleanedFeats = feats
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase() }

    return if (cleanedFeats.isEmpty()) {
        main
    } else {
        "$main ft. ${cleanedFeats.joinToString(" & ")}"
    }
}

fun vibrateBrieflyIfAllowed(context: Context) {
    val powerManager =
        context.getSystemService(
            Context.POWER_SERVICE
        ) as? PowerManager

    if (powerManager?.isPowerSaveMode == true) return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

        val manager = context.getSystemService(
            Context.VIBRATOR_MANAGER_SERVICE
        ) as? VibratorManager

        val vibrator = manager?.defaultVibrator ?: return

        if (!vibrator.hasVibrator()) return

        vibrator.vibrate(
            VibrationEffect.createOneShot(
                60,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )

    } else {

        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(
            Context.VIBRATOR_SERVICE
        ) as? Vibrator ?: return

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    60,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(60)
        }
    }
}