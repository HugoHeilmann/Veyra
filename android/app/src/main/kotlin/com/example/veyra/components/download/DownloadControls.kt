package com.example.veyra.components.download

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.veyra.components.animations.AnimatedDownloadIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadHeader() {
    val colors = MaterialTheme.colorScheme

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
                            0.035f
                        )
                    )
                )
            )
            .windowInsetsPadding(
                TopAppBarDefaults.windowInsets
            )
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 10.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Veyra",
                color = colors.primary,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Spacer(Modifier.weight(1f))

            AnimatedDownloadIcon()
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Télécharger",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            color = colors.onBackground
        )
    }
}

@Composable
fun DownloadActionButton(
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val buttonColor = if (isLoading) {
        colors.error
    } else {
        colors.primary
    }

    val contentColor = when {

        isLoading -> colors.onError

        buttonColor.luminance() > 0.179f ->
            Color.Black

        else -> Color.White
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = contentColor
        )
    ) {
        if (!isLoading) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = null
            )

            Spacer(Modifier.width(10.dp))
        }

        Text(
            text = if (isLoading) {
                "Arrêter le téléchargement"
            } else {
                "Télécharger en MP3"
            },
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun DownloadStatus(
    status: String,
    state: Int,
    progress: Float,
    isLoading: Boolean
) {
    if (status.isBlank() && !isLoading) return

    val colors = MaterialTheme.colorScheme

    val background = when {
        state > 0 -> colors.primary.copy(alpha = 0.12f)
        state < 0 -> colors.errorContainer
        else -> colors.surface
    }

    val textColor = when {
        state > 0 -> colors.primary
        state < 0 -> colors.onErrorContainer
        else -> colors.onSurface
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = background,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (status.isNotBlank()) {
                Text(
                    text = status,
                    color = textColor,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (isLoading) {
                LinearProgressIndicator(
                    progress = {
                        progress.coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = colors.primary
                )
            }
        }
    }
}

@Composable
fun DownloadConfirmationDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = confirmText,
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(dismissText)
            }
        }
    )
}