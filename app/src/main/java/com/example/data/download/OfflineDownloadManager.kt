package com.example.data.download

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.CinnmxDao
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.AniZipApi
import com.example.data.remote.NetworkModule
import com.example.domain.model.MediaType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

class OfflineDownloadManager(
    private val context: Context,
    private val dao: CinnmxDao,
    private val prefsRepo: UserPreferencesRepository,
    private val aniZipApi: AniZipApi
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val okHttp: OkHttpClient = NetworkModule.getOkHttpClient(context)
    private val streamResolver = StreamResolver(context)

    private val downloadsRoot: File
        get() = File(context.filesDir, "cinnmx_downloads").apply { mkdirs() }

    fun buildDownloadId(mediaKey: String, season: Int?, episode: Int?): String {
        return if (season != null && episode != null) {
            "${mediaKey}_s${season}_e${episode}"
        } else {
            mediaKey
        }
    }

    fun enqueueDownload(
        mediaKey: String,
        tmdbId: Int?,
        aniListId: Int?,
        mediaType: MediaType,
        title: String,
        subtitle: String,
        posterUrl: String?,
        backdropUrl: String?,
        season: Int? = null,
        episode: Int? = null
    ) {
        val downloadId = buildDownloadId(mediaKey, season, episode)
        if (activeJobs[downloadId]?.isActive == true) return

        val job = scope.launch {
            val prefs = prefsRepo.preferences.first()
            val isArabic = prefs.isArabic

            val initial = DownloadEntity(
                downloadId = downloadId,
                mediaKey = mediaKey,
                tmdbId = tmdbId,
                aniListId = aniListId,
                mediaType = mediaType.name,
                title = title,
                subtitle = subtitle,
                posterUrl = posterUrl,
                backdropUrl = backdropUrl,
                season = season,
                episode = episode,
                status = DownloadStatus.QUEUED
            )
            dao.upsertDownload(initial)

            if (prefs.wifiOnlyDownloads && !isOnWifi()) {
                dao.updateDownloadProgress(
                    downloadId = downloadId,
                    status = DownloadStatus.PAUSED,
                    progress = 0,
                    bytes = 0L,
                    total = 0L,
                    localPath = null,
                    isHls = false,
                    error = if (isArabic) "بانتظار الاتصال بشبكة Wi-Fi" else "Waiting for Wi-Fi connection"
                )
                return@launch
            }

            try {
                dao.updateDownloadProgress(
                    downloadId = downloadId,
                    status = DownloadStatus.RESOLVING,
                    progress = 0,
                    bytes = 0L,
                    total = 0L,
                    localPath = null,
                    isHls = false,
                    error = null
                )

                val resolvedTmdbId = tmdbId ?: resolveAnimeTmdbId(aniListId)
                if (resolvedTmdbId == null) {
                    dao.updateDownloadProgress(
                        downloadId = downloadId,
                        status = DownloadStatus.FAILED,
                        progress = 0,
                        bytes = 0L,
                        total = 0L,
                        localPath = null,
                        isHls = false,
                        error = if (isArabic) "تعذر تجهيز هذا العمل للتحميل حالياً" else "Unable to prepare this title for download"
                    )
                    return@launch
                }

                val stream = streamResolver.resolvePlayableStream(
                    tmdbId = resolvedTmdbId,
                    season = season,
                    episode = episode
                )

                if (stream == null) {
                    dao.updateDownloadProgress(
                        downloadId = downloadId,
                        status = DownloadStatus.FAILED,
                        progress = 0,
                        bytes = 0L,
                        total = 0L,
                        localPath = null,
                        isHls = false,
                        error = if (isArabic) "لم يتم العثور على رابط تحميل مباشر لهذا العمل" else "No offline stream available right now"
                    )
                    return@launch
                }

                val targetDir = File(downloadsRoot, downloadId.replace(":", "_")).apply {
                    mkdirs()
                }

                if (stream.isHls) {
                    downloadHlsStream(
                        downloadId = downloadId,
                        playlistUrl = stream.streamUrl,
                        headers = stream.headers,
                        preferredQuality = prefs.preferredQuality,
                        targetDir = targetDir
                    )
                } else {
                    downloadDirectVideo(
                        downloadId = downloadId,
                        videoUrl = stream.streamUrl,
                        headers = stream.headers,
                        targetDir = targetDir
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                val existing = dao.getDownloadById(downloadId)
                if (existing?.status != DownloadStatus.PAUSED) {
                    dao.updateDownloadProgress(
                        downloadId = downloadId,
                        status = DownloadStatus.FAILED,
                        progress = existing?.progressPercent ?: 0,
                        bytes = existing?.bytesDownloaded ?: 0L,
                        total = existing?.totalBytes ?: 0L,
                        localPath = null,
                        isHls = existing?.isHls ?: false,
                        error = if (isArabic) "حدث خطأ أثناء التحميل، حاول مجدداً" else "Download failed, tap to retry"
                    )
                }
            } finally {
                activeJobs.remove(downloadId)
            }
        }
        activeJobs[downloadId] = job
    }

    fun pauseDownload(downloadId: String) {
        activeJobs[downloadId]?.cancel()
        activeJobs.remove(downloadId)
        scope.launch {
            val existing = dao.getDownloadById(downloadId) ?: return@launch
            dao.updateDownloadProgress(
                downloadId = downloadId,
                status = DownloadStatus.PAUSED,
                progress = existing.progressPercent,
                bytes = existing.bytesDownloaded,
                total = existing.totalBytes,
                localPath = existing.localFilePath,
                isHls = existing.isHls,
                error = null
            )
        }
    }

    fun resumeOrRetry(download: DownloadEntity) {
        val type = runCatching { MediaType.valueOf(download.mediaType) }.getOrDefault(MediaType.MOVIE)
        enqueueDownload(
            mediaKey = download.mediaKey,
            tmdbId = download.tmdbId,
            aniListId = download.aniListId,
            mediaType = type,
            title = download.title,
            subtitle = download.subtitle,
            posterUrl = download.posterUrl,
            backdropUrl = download.backdropUrl,
            season = download.season,
            episode = download.episode
        )
    }

    fun deleteDownload(downloadId: String) {
        activeJobs[downloadId]?.cancel()
        activeJobs.remove(downloadId)
        scope.launch {
            dao.deleteDownload(downloadId)
            val dir = File(downloadsRoot, downloadId.replace(":", "_"))
            if (dir.exists()) {
                dir.deleteRecursively()
            }
        }
    }

    fun clearAllDownloads() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        scope.launch {
            dao.clearAllDownloads()
            if (downloadsRoot.exists()) {
                downloadsRoot.deleteRecursively()
            }
        }
    }

    fun getTotalStorageUsedBytes(): Long {
        if (!downloadsRoot.exists()) return 0L
        return downloadsRoot.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private suspend fun resolveAnimeTmdbId(aniListId: Int?): Int? {
        if (aniListId == null) return null
        return runCatching {
            aniZipApi.getMappings(aniListId).mappings?.themoviedb_id
        }.getOrNull()
    }

    private fun downloadDirectVideo(
        downloadId: String,
        videoUrl: String,
        headers: Map<String, String>,
        targetDir: File
    ) {
        val outputFile = File(targetDir, "media.mp4")
        val request = Request.Builder().url(videoUrl).apply {
            headers.forEach { (k, v) -> header(k, v) }
        }.build()

        okHttp.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            val body = response.body ?: error("Empty body")
            val total = body.contentLength().coerceAtLeast(0L)
            var downloaded = 0L
            var lastReported = 0L

            body.byteStream().use { input ->
                FileOutputStream(outputFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastReported > 350L) {
                            lastReported = now
                            val percent = if (total > 0L) ((downloaded * 100) / total).toInt().coerceIn(0, 99) else 0
                            kotlinx.coroutines.runBlocking {
                                dao.updateDownloadProgress(
                                    downloadId = downloadId,
                                    status = DownloadStatus.DOWNLOADING,
                                    progress = percent,
                                    bytes = downloaded,
                                    total = total,
                                    localPath = null,
                                    isHls = false,
                                    error = null
                                )
                            }
                        }
                    }
                }
            }

            kotlinx.coroutines.runBlocking {
                dao.updateDownloadProgress(
                    downloadId = downloadId,
                    status = DownloadStatus.COMPLETED,
                    progress = 100,
                    bytes = outputFile.length(),
                    total = outputFile.length(),
                    localPath = outputFile.absolutePath,
                    isHls = false,
                    error = null
                )
            }
        }
    }

    private suspend fun downloadHlsStream(
        downloadId: String,
        playlistUrl: String,
        headers: Map<String, String>,
        preferredQuality: String,
        targetDir: File
    ) {
        val masterText = fetchText(playlistUrl, headers)
        val (mediaPlaylistUrl, mediaPlaylistText) = if (masterText.contains("#EXT-X-STREAM-INF")) {
            val selectedUrl = pickVariantPlaylist(playlistUrl, masterText, preferredQuality)
            selectedUrl to fetchText(selectedUrl, headers)
        } else {
            playlistUrl to masterText
        }

        val lines = mediaPlaylistText.lines()
        val rewrittenLines = mutableListOf<String>()
        val downloadTasks = mutableListOf<Pair<String, File>>()
        var segmentIndex = 0
        var keyIndex = 0

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) {
                rewrittenLines.add(rawLine)
                continue
            }

            when {
                line.startsWith("#EXT-X-KEY") && line.contains("URI=\"") -> {
                    val uriPart = line.substringAfter("URI=\"").substringBefore("\"")
                    val absKeyUrl = resolveUrl(mediaPlaylistUrl, uriPart)
                    val localKeyName = "key_${keyIndex++}.key"
                    downloadTasks.add(absKeyUrl to File(targetDir, localKeyName))
                    rewrittenLines.add(line.replace("URI=\"$uriPart\"", "URI=\"$localKeyName\""))
                }

                line.startsWith("#EXT-X-MAP") && line.contains("URI=\"") -> {
                    val uriPart = line.substringAfter("URI=\"").substringBefore("\"")
                    val absMapUrl = resolveUrl(mediaPlaylistUrl, uriPart)
                    val localMapName = "init_${keyIndex++}.mp4"
                    downloadTasks.add(absMapUrl to File(targetDir, localMapName))
                    rewrittenLines.add(line.replace("URI=\"$uriPart\"", "URI=\"$localMapName\""))
                }

                !line.startsWith("#") -> {
                    val absSegUrl = resolveUrl(mediaPlaylistUrl, line)
                    val ext = line.substringBefore('?').substringAfterLast('.', "ts")
                        .takeIf { it.length in 2..4 } ?: "ts"
                    val localSegName = "seg_${segmentIndex.toString().padStart(5, '0')}.$ext"
                    segmentIndex++
                    downloadTasks.add(absSegUrl to File(targetDir, localSegName))
                    rewrittenLines.add(localSegName)
                }

                else -> rewrittenLines.add(rawLine)
            }
        }

        if (downloadTasks.isEmpty()) {
            error("No HLS segments found")
        }

        val totalSegments = downloadTasks.size
        val completedSegments = AtomicLong(0L)
        val totalBytes = AtomicLong(0L)
        val semaphore = Semaphore(3)

        coroutineScope {
            downloadTasks.map { (url, destFile) ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        if (!destFile.exists() || destFile.length() == 0L) {
                            downloadBinary(url, headers, destFile)
                        }
                        totalBytes.addAndGet(destFile.length())
                        val done = completedSegments.incrementAndGet()
                        val percent = ((done * 100) / totalSegments).toInt().coerceIn(0, 99)
                        if (done % 3L == 0L || done == totalSegments.toLong()) {
                            dao.updateDownloadProgress(
                                downloadId = downloadId,
                                status = DownloadStatus.DOWNLOADING,
                                progress = percent,
                                bytes = totalBytes.get(),
                                total = 0L,
                                localPath = null,
                                isHls = true,
                                error = null
                            )
                        }
                    }
                }
            }.awaitAll()
        }

        val localIndex = File(targetDir, "local_index.m3u8")
        localIndex.writeText(rewrittenLines.joinToString("\n"))

        val finalBytes = targetDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        dao.updateDownloadProgress(
            downloadId = downloadId,
            status = DownloadStatus.COMPLETED,
            progress = 100,
            bytes = finalBytes,
            total = finalBytes,
            localPath = localIndex.absolutePath,
            isHls = true,
            error = null
        )
    }

    private fun pickVariantPlaylist(
        masterUrl: String,
        masterText: String,
        preferredQuality: String
    ): String {
        val targetHeight = when (preferredQuality) {
            "1080p" -> 1080
            "720p" -> 720
            "480p" -> 480
            else -> 1080
        }
        data class Variant(val url: String, val height: Int, val bandwidth: Int)
        val variants = mutableListOf<Variant>()
        val lines = masterText.lines()
        for (i in lines.indices) {
            val line = lines[i].trim()
            if (line.startsWith("#EXT-X-STREAM-INF")) {
                val resMatch = Regex("RESOLUTION=\\d+x(\\d+)").find(line)
                val bwMatch = Regex("BANDWIDTH=(\\d+)").find(line)
                val height = resMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 720
                val bw = bwMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                val nextLine = lines.drop(i + 1).firstOrNull { it.trim().isNotEmpty() && !it.trim().startsWith("#") }
                if (nextLine != null) {
                    variants.add(Variant(resolveUrl(masterUrl, nextLine.trim()), height, bw))
                }
            }
        }
        if (variants.isEmpty()) return masterUrl
        val underOrEqual = variants.filter { it.height <= targetHeight }.maxByOrNull { it.height * 100000L + it.bandwidth }
        return (underOrEqual ?: variants.minByOrNull { kotlin.math.abs(it.height - targetHeight) } ?: variants.first()).url
    }

    private fun fetchText(url: String, headers: Map<String, String>): String {
        val req = Request.Builder().url(url).apply {
            headers.forEach { (k, v) -> header(k, v) }
        }.build()
        okHttp.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            return resp.body?.string().orEmpty()
        }
    }

    private fun downloadBinary(url: String, headers: Map<String, String>, dest: File) {
        val req = Request.Builder().url(url).apply {
            headers.forEach { (k, v) -> header(k, v) }
        }.build()
        okHttp.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            val bytes = resp.body?.bytes() ?: ByteArray(0)
            dest.writeBytes(bytes)
        }
    }

    private fun resolveUrl(baseUrl: String, relativeOrAbs: String): String {
        return if (relativeOrAbs.startsWith("http://") || relativeOrAbs.startsWith("https://")) {
            relativeOrAbs
        } else {
            runCatching { URI(baseUrl).resolve(relativeOrAbs).toString() }.getOrDefault(relativeOrAbs)
        }
    }

    private fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }
}
