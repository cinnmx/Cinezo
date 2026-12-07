package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.ui.components.EmptyGlassState
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleCardDark
import com.example.ui.theme.AppleElevatedDark
import com.example.ui.theme.AppleGlassStroke
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.ApplePureBlack
import com.example.ui.theme.AppleRed
import com.example.ui.theme.AppleTextPrimary
import com.example.ui.theme.AppleTextSecondary
import java.util.Locale

@Composable
fun DownloadsScreen(
    downloads: List<DownloadEntity>,
    storageUsedBytes: Long,
    isArabic: Boolean,
    onPlayOffline: (DownloadEntity) -> Unit,
    onPause: (String) -> Unit,
    onResumeOrRetry: (DownloadEntity) -> Unit,
    onDelete: (String) -> Unit,
    onBrowseClick: () -> Unit,
    bottomContentPadding: Dp
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApplePureBlack)
            .statusBarsPadding()
    ) {
        Text(
            text = if (isArabic) "التحميلات بدون نت" else "Offline Downloads",
            style = MaterialTheme.typography.headlineLarge,
            color = AppleTextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        // Storage Summary Glass Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(18.dp),
            color = AppleElevatedDark,
            border = BorderStroke(0.6.dp, AppleGlassStroke)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AppleBlue.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = AppleBlue
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "المساحة المستخدمة" else "Storage Used",
                        style = MaterialTheme.typography.labelMedium,
                        color = AppleTextSecondary
                    )
                    Text(
                        text = formatBytes(storageUsedBytes),
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                val completedCount = downloads.count { it.status == DownloadStatus.COMPLETED }
                Text(
                    text = if (isArabic) "$completedCount جاهز" else "$completedCount ready",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppleGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (downloads.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomContentPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyGlassState(
                    icon = Icons.Rounded.DownloadForOffline,
                    title = if (isArabic) "لا توجد تحميلات بعد" else "No Downloads Yet",
                    subtitle = if (isArabic) {
                        "حمّل أي فيلم أو حلقة لمشاهدتها داخل التطبيق في أي وقت بدون إنترنت."
                    } else {
                        "Download any movie or episode to watch completely offline inside the app."
                    },
                    actionLabel = if (isArabic) "استكشاف الأفلام والمسلسلات" else "Explore Content",
                    onAction = onBrowseClick
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = bottomContentPadding + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("downloads_list")
            ) {
                items(downloads, key = { it.downloadId }) { dl ->
                    DownloadItemCard(
                        download = dl,
                        isArabic = isArabic,
                        onPlay = { onPlayOffline(dl) },
                        onPause = { onPause(dl.downloadId) },
                        onResumeOrRetry = { onResumeOrRetry(dl) },
                        onDelete = { onDelete(dl.downloadId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadItemCard(
    download: DownloadEntity,
    isArabic: Boolean,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResumeOrRetry: () -> Unit,
    onDelete: () -> Unit
) {
    val isCompleted = download.status == DownloadStatus.COMPLETED
    val isActive = download.status == DownloadStatus.DOWNLOADING ||
        download.status == DownloadStatus.RESOLVING ||
        download.status == DownloadStatus.QUEUED

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AppleElevatedDark,
        border = BorderStroke(
            0.6.dp,
            if (isCompleted) AppleGreen.copy(alpha = 0.35f) else AppleGlassStroke
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isCompleted, onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 66.dp, height = 94.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppleCardDark)
            ) {
                AsyncImage(
                    model = download.posterUrl ?: download.backdropUrl,
                    contentDescription = download.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = download.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = AppleTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = download.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                when (download.status) {
                    DownloadStatus.COMPLETED -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = AppleGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isArabic) {
                                    "جاهز بدون نت • ${formatBytes(download.bytesDownloaded)}"
                                } else {
                                    "Ready Offline • ${formatBytes(download.bytesDownloaded)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = AppleGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    DownloadStatus.RESOLVING, DownloadStatus.QUEUED -> {
                        Text(
                            text = if (isArabic) "جاري تجهيز الملف للتحميل..." else "Preparing download...",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppleBlue
                        )
                        LinearProgressIndicator(
                            color = AppleBlue,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                        )
                    }

                    DownloadStatus.DOWNLOADING -> {
                        Text(
                            text = "${download.progressPercent}% • ${formatBytes(download.bytesDownloaded)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppleBlue
                        )
                        LinearProgressIndicator(
                            progress = { (download.progressPercent / 100f).coerceIn(0.02f, 1f) },
                            color = AppleBlue,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                        )
                    }

                    DownloadStatus.PAUSED -> {
                        Text(
                            text = download.errorMessage ?: if (isArabic) "متوقف مؤقتاً" else "Paused",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppleOrange
                        )
                    }

                    DownloadStatus.FAILED -> {
                        Text(
                            text = download.errorMessage ?: if (isArabic) "تعذر التحميل" else "Failed",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppleRed,
                            maxLines = 2
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isActive) {
                    IconButton(
                        onClick = onPause,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = if (isArabic) "إيقاف مؤقت" else "Pause",
                            tint = AppleTextPrimary
                        )
                    }
                } else if (!isCompleted) {
                    IconButton(
                        onClick = onResumeOrRetry,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = if (isArabic) "إعادة المحاولة" else "Retry",
                            tint = AppleBlue
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = if (isArabic) "حذف" else "Delete",
                        tint = AppleTextSecondary
                    )
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) {
        String.format(Locale.US, "%.2f GB", mb / 1024.0)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}
