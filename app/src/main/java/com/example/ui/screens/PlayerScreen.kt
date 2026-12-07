package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.sources.AdBlockEngine
import com.example.data.sources.StreamingSourceCatalog
import com.example.domain.model.MediaType
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleElevatedDark
import com.example.ui.theme.AppleGlassStroke
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.ApplePureBlack
import com.example.ui.theme.AppleTextPrimary
import com.example.ui.theme.AppleTextSecondary
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    mediaKey: String,
    title: String,
    subtitle: String,
    tmdbId: Int?,
    aniListId: Int?,
    mediaType: MediaType,
    season: Int?,
    episode: Int?,
    localFilePath: String?,
    isHls: Boolean,
    posterUrl: String?,
    backdropUrl: String?,
    resumePositionMs: Long,
    isArabic: Boolean,
    onResolveAnimeTmdbId: suspend (Int) -> Int?,
    onSaveProgress: (Long, Long) -> Unit,
    onDownloadCurrent: () -> Unit,
    onNextEpisode: (() -> Unit)?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isLandscape by remember { mutableStateOf(false) }

    // Manage orientation & immersive system bars cleanly
    DisposableEffect(isLandscape) {
        val activity = context.findActivity()
        if (activity != null) {
            activity.requestedOrientation = if (isLandscape) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (isLandscape) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.let {
                WindowCompat.getInsetsController(it.window, it.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    val offlineFileExists = remember(localFilePath) {
        !localFilePath.isNullOrBlank() && File(localFilePath).exists()
    }

    if (offlineFileExists && localFilePath != null) {
        OfflineExoPlayerView(
            title = title,
            subtitle = subtitle,
            localFilePath = localFilePath,
            isHls = isHls,
            resumePositionMs = resumePositionMs,
            isArabic = isArabic,
            isLandscape = isLandscape,
            onToggleLandscape = { isLandscape = !isLandscape },
            onSaveProgress = onSaveProgress,
            onNextEpisode = onNextEpisode,
            onBack = onBack
        )
    } else {
        OnlineAdFreePlayerView(
            title = title,
            subtitle = subtitle,
            tmdbId = tmdbId,
            aniListId = aniListId,
            season = season,
            episode = episode,
            isArabic = isArabic,
            isLandscape = isLandscape,
            onToggleLandscape = { isLandscape = !isLandscape },
            onResolveAnimeTmdbId = onResolveAnimeTmdbId,
            onSaveProgress = { onSaveProgress(0L, 0L) },
            onDownloadCurrent = onDownloadCurrent,
            onNextEpisode = onNextEpisode,
            onBack = onBack
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun OfflineExoPlayerView(
    title: String,
    subtitle: String,
    localFilePath: String,
    isHls: Boolean,
    resumePositionMs: Long,
    isArabic: Boolean,
    isLandscape: Boolean,
    onToggleLandscape: () -> Unit,
    onSaveProgress: (Long, Long) -> Unit,
    onNextEpisode: (() -> Unit)?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showControls by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentPos by remember { mutableLongStateOf(resumePositionMs) }
    var duration by remember { mutableLongStateOf(0L) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

    val exoPlayer = remember(localFilePath) {
        ExoPlayer.Builder(context).build().apply {
            val uri = Uri.fromFile(File(localFilePath))
            val itemBuilder = MediaItem.Builder().setUri(uri)
            if (isHls || localFilePath.endsWith(".m3u8", ignoreCase = true)) {
                itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            }
            setMediaItem(itemBuilder.build())
            prepare()
            if (resumePositionMs > 2000L) {
                seekTo(resumePositionMs)
            }
            playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            currentPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            duration = exoPlayer.duration.coerceAtLeast(0L)
            if (duration > 0L) {
                onSaveProgress(currentPos, duration)
            }
            delay(1000L)
        }
    }

    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000L)
            showControls = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ApplePureBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showControls = !showControls
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    keepScreenOn = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.72f),
                            0.3f to Color.Black.copy(alpha = 0.25f),
                            0.7f to Color.Black.copy(alpha = 0.25f),
                            1.0f to Color.Black.copy(alpha = 0.8f)
                        )
                    )
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (!isLocked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (isArabic) "رجوع" else "Back",
                                    tint = Color.White
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.OfflinePin,
                                        contentDescription = null,
                                        tint = AppleGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (subtitle.isNotBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AppleTextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    IconButton(
                        onClick = { isLocked = !isLocked },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = if (isArabic) "قفل الشاشة" else "Lock controls",
                            tint = Color.White
                        )
                    }
                }

                // Center Play/Seek Controls
                if (!isLocked) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)) },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "-10s",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .size(72.dp)
                                .clickable {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { exoPlayer.seekTo(exoPlayer.currentPosition + 10_000L) },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "+10s",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    // Bottom Scrubber & Speed / Fullscreen
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        val safeDuration = duration.coerceAtLeast(1L)
                        Slider(
                            value = (currentPos.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { fraction ->
                                exoPlayer.seekTo((fraction * safeDuration).toLong())
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = AppleBlue,
                                activeTrackColor = AppleBlue,
                                inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${formatDurationMs(currentPos)} / ${formatDurationMs(duration)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AppleTextPrimary
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clickable {
                                            val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f, 0.75f)
                                            val next = speeds[(speeds.indexOf(playbackSpeed) + 1) % speeds.size]
                                            playbackSpeed = next
                                            exoPlayer.setPlaybackSpeed(next)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Speed,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${playbackSpeed}x",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }

                                if (onNextEpisode != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = AppleBlue,
                                        modifier = Modifier
                                            .height(36.dp)
                                            .clickable(onClick = onNextEpisode)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (isArabic) "التالية" else "Next",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.SkipNext,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = onToggleLandscape,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                        contentDescription = if (isArabic) "ملء الشاشة" else "Fullscreen",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnlineAdFreePlayerView(
    title: String,
    subtitle: String,
    tmdbId: Int?,
    aniListId: Int?,
    season: Int?,
    episode: Int?,
    isArabic: Boolean,
    isLandscape: Boolean,
    onToggleLandscape: () -> Unit,
    onResolveAnimeTmdbId: suspend (Int) -> Int?,
    onSaveProgress: () -> Unit,
    onDownloadCurrent: () -> Unit,
    onNextEpisode: (() -> Unit)?,
    onBack: () -> Unit
) {
    var resolvedTmdbId by remember(tmdbId, aniListId) { mutableStateOf(tmdbId) }
    var resolvingId by remember(tmdbId, aniListId) { mutableStateOf(tmdbId == null && aniListId != null) }
    var currentStreamIndex by remember { mutableIntStateOf(0) }
    var showOverlay by remember { mutableStateOf(true) }
    var showStreamSheet by remember { mutableStateOf(false) }
    var isPageLoading by remember { mutableStateOf(true) }

    LaunchedEffect(tmdbId, aniListId) {
        onSaveProgress()
        if (tmdbId == null && aniListId != null) {
            resolvingId = true
            resolvedTmdbId = onResolveAnimeTmdbId(aniListId)
            resolvingId = false
        }
    }

    val streamUrl = remember(resolvedTmdbId, currentStreamIndex, season, episode) {
        resolvedTmdbId?.let {
            StreamingSourceCatalog.buildUrl(currentStreamIndex, it, season, episode)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ApplePureBlack)
    ) {
        if (resolvingId) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = AppleBlue)
                Text(
                    text = if (isArabic) "جاري تجهيز البث..." else "Preparing stream...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleTextSecondary
                )
            }
        } else if (streamUrl == null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isArabic) "تعذر تشغيل هذا العمل حالياً" else "Stream unavailable right now",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppleTextPrimary
                )
                Surface(
                    shape = CircleShape,
                    color = AppleBlue,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onBack)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "رجوع" else "Back",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        } else {
            AdFreeEmbedWebView(
                url = streamUrl,
                onLoadingChanged = { loading -> isPageLoading = loading },
                onSilentFailover = {
                    if (currentStreamIndex < StreamingSourceCatalog.streamOptions.lastIndex) {
                        currentStreamIndex += 1
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isPageLoading && streamUrl != null) {
            CircularProgressIndicator(
                color = AppleBlue,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(36.dp)
            )
        }

        // Floating Translucent Apple Glass Control Bar
        AnimatedVisibility(
            visible = showOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.78f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.padding(end = 8.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = AppleTextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clean non-technical Switch Stream button
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(0.6.dp, AppleGlassStroke),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("player_switch_stream_button")
                            .clickable { showStreamSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "تبديل البث" else "Switch",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = onDownloadCurrent,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = if (isArabic) "تحميل بدون نت" else "Download offline",
                            tint = Color.White
                        )
                    }

                    if (onNextEpisode != null) {
                        IconButton(
                            onClick = onNextEpisode,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = if (isArabic) "الحلقة التالية" else "Next Episode",
                                tint = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleLandscape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = if (isArabic) "ملء الشاشة" else "Fullscreen",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Subtle Toggle Pill in bottom corner to show/hide top bar without blocking video taps
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            border = BorderStroke(0.5.dp, AppleGlassStroke),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(14.dp)
                .height(34.dp)
                .clickable { showOverlay = !showOverlay }
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (showOverlay) {
                        if (isArabic) "إخفاء الشريط" else "Hide Bar"
                    } else {
                        if (isArabic) "الأدوات" else "Controls"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }

    // Non-technical stream option sheet (ZERO server names, URLs, or technical tags!)
    if (showStreamSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStreamSheet = false },
            containerColor = AppleElevatedDark,
            contentColor = AppleTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = if (isArabic) "اختر مسار بث آخر" else "Select Another Stream",
                    style = MaterialTheme.typography.titleLarge,
                    color = AppleTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isArabic) "في حال لم يبدأ التشغيل أو تقطع، اختر مساراً بديلاً" else "If playback buffers, pick an alternate stream",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleTextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(StreamingSourceCatalog.streamOptions, key = { it.index }) { option ->
                        val selected = option.index == currentStreamIndex
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) AppleBlue.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(
                                0.7.dp,
                                if (selected) AppleBlue else AppleGlassStroke
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clickable {
                                    currentStreamIndex = option.index
                                    isPageLoading = true
                                    showStreamSheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option.label(isArabic),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) AppleBlue else AppleTextPrimary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = AppleBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdFreeEmbedWebView(
    url: String,
    onLoadingChanged: (Boolean) -> Unit,
    onSilentFailover: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef = null
        }
    }

    AndroidView(
        factory = { ctx ->
            val container = FrameLayout(ctx)
            var customView: View? = null

            val webView = WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(android.graphics.Color.BLACK)
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    javaScriptCanOpenWindowsAutomatically = false
                    setSupportMultipleWindows(false)
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    loadWithOverviewMode = true
                    useWideViewPort = true
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                        if (view == null) return
                        customView?.let { container.removeView(it) }
                        customView = view
                        container.addView(
                            view,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }

                    override fun onHideCustomView() {
                        customView?.let { container.removeView(it) }
                        customView = null
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val target = request?.url?.toString()
                        return !AdBlockEngine.isAllowedNavigation(url, target)
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val reqUrl = request?.url?.toString()
                        if (AdBlockEngine.isBlockedUrl(reqUrl)) {
                            return AdBlockEngine.emptyAdResponse()
                        }
                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: android.graphics.Bitmap?) {
                        super.onPageStarted(view, pageUrl, favicon)
                        onLoadingChanged(true)
                    }

                    override fun onPageFinished(view: WebView?, pageUrl: String?) {
                        super.onPageFinished(view, pageUrl)
                        onLoadingChanged(false)
                        view?.evaluateJavascript(AdBlockEngine.antiAdInjectionScript, null)
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        if (request?.isForMainFrame == true) {
                            onSilentFailover()
                        }
                    }
                }
            }
            webViewRef = webView
            container.addView(webView)
            webView.loadUrl(url)
            container
        },
        update = { container ->
            val wv = container.getChildAt(0) as? WebView
            if (wv != null && wv.url != url) {
                wv.loadUrl(url)
            }
        },
        modifier = modifier
    )
}

@Composable
fun TrailerScreen(
    youtubeKey: String,
    title: String,
    isArabic: Boolean,
    onBack: () -> Unit
) {
    val trailerUrl = remember(youtubeKey) {
        StreamingSourceCatalog.buildYoutubeTrailerUrl(youtubeKey)
    }
    var loading by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ApplePureBlack)
    ) {
        AdFreeEmbedWebView(
            url = trailerUrl,
            onLoadingChanged = { loading = it },
            onSilentFailover = {},
            modifier = Modifier.fillMaxSize()
        )
        if (loading) {
            CircularProgressIndicator(
                color = AppleBlue,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.65f),
                border = BorderStroke(0.6.dp, AppleGlassStroke),
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onBack)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isArabic) "رجوع" else "Back",
                        tint = Color.White
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000L
    val hours = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
