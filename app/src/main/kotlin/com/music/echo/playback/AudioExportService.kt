package echo.music.iad1tya.playback

import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Toast
import androidx.core.content.getSystemService
import androidx.datastore.preferences.core.edit
import androidx.documentfile.provider.DocumentFile
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import com.music.innertube.YouTube
import echo.music.iad1tya.constants.AudioQuality
import echo.music.iad1tya.constants.ExportProgressKey
import echo.music.iad1tya.constants.ExportedSongIdsKey
import echo.music.iad1tya.constants.ExportingSongIdsKey
import echo.music.iad1tya.utils.YTPlayerUtils
import echo.music.iad1tya.utils.dataStore
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber

class AudioExportService : Service() {
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val httpClient = OkHttpClient()

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val songId = intent?.getStringExtra(EXTRA_SONG_ID) ?: return START_NOT_STICKY
    val songTitle = intent.getStringExtra(EXTRA_SONG_TITLE).orEmpty()
    val songArtist = intent.getStringExtra(EXTRA_SONG_ARTIST).orEmpty()
    val songAlbum = intent.getStringExtra(EXTRA_SONG_ALBUM).orEmpty()
    val artworkUrl = intent.getStringExtra(EXTRA_ARTWORK_URL).orEmpty()
    val targetDirectoryUri =
      intent.getStringExtra(EXTRA_TARGET_DIRECTORY_URI) ?: return START_NOT_STICKY

    serviceScope.launch {
      exportSong(
        songId = songId,
        songTitle = songTitle,
        songArtist = songArtist,
        songAlbum = songAlbum,
        artworkUrl = artworkUrl,
        targetDirectoryUri = targetDirectoryUri,
      )
    }
    return START_NOT_STICKY
  }

  private suspend fun exportSong(
    songId: String,
    songTitle: String,
    songArtist: String,
    songAlbum: String,
    artworkUrl: String,
    targetDirectoryUri: String,
  ) {
    val safeTitle = sanitizeTitle(songTitle.ifBlank { songId })
    addExportingSongId(songId)
    showToast("Downloading \"$safeTitle\"...")

    var tempSourceFile: File? = null
    val tempArtworkFile = File.createTempFile("export_cover_", ".jpg", cacheDir)
    val tempMp3File = File.createTempFile("export_result_", ".mp3", cacheDir)

    try {
      val connectivityManager =
        getSystemService<ConnectivityManager>() ?: error("No connectivity manager")
      val playbackData =
        YTPlayerUtils.playerResponseForPlayback(
            videoId = songId,
            audioQuality = AudioQuality.OPUS,
            connectivityManager = connectivityManager,
          )
          .getOrThrow()

      val rawMime = playbackData.format.mimeType.substringBefore(";").trim().lowercase()
      val sourceExt = sourceExtensionForMime(rawMime)
      val sourceFile = File.createTempFile("export_source_", ".$sourceExt", cacheDir)
      tempSourceFile = sourceFile

      val year = fetchSongYear(songId)
      downloadStream(playbackData, sourceFile) { percent ->
        updateExportProgress(songId, percent)
      }
      val artworkDownloaded = downloadArtwork(artworkUrl, tempArtworkFile)
      val convertedToMp3 =
        runCatching {
          convertToMp3(
            sourceFile = sourceFile,
            outputFile = tempMp3File,
            songTitle = songTitle,
            songArtist = songArtist,
            songAlbum = songAlbum,
            year = year,
            artworkFile = if (artworkDownloaded) tempArtworkFile else null,
          )
        }
          .onFailure { Timber.w(it, "FFmpeg MP3 conversion failed, falling back to .$sourceExt") }
          .isSuccess

      if (convertedToMp3) {
        writeOutputFile(
          safeTitle = safeTitle,
          extension = "mp3",
          mimeType = "audio/mpeg",
          targetDirectoryUri = targetDirectoryUri,
          sourceFile = tempMp3File,
        )
        showToast("Saved $safeTitle.mp3")
      } else {
        val fallbackMime = rawMime.ifBlank { mimeTypeForExtension(sourceExt) }
        writeOutputFile(
          safeTitle = safeTitle,
          extension = sourceExt,
          mimeType = fallbackMime,
          targetDirectoryUri = targetDirectoryUri,
          sourceFile = sourceFile,
        )
        showToast("Saved $safeTitle.$sourceExt")
      }
      addExportedSongId(songId)
    } catch (e: Exception) {
      Timber.e(e, "Export failed for songId=$songId")
      showToast("Download failed: ${e.message ?: "Unknown error"}")
    } finally {
      tempSourceFile?.delete()
      tempArtworkFile.delete()
      tempMp3File.delete()
      clearExportProgress(songId)
      removeExportingSongId(songId)
      stopSelf()
    }
  }

  private fun showToast(message: String) {
    Handler(Looper.getMainLooper()).post {
      Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }
  }

  private fun sourceExtensionForMime(mimeType: String): String =
    when {
      mimeType.contains("webm") || mimeType.contains("opus") -> "webm"
      mimeType.contains("mp4") || mimeType.contains("m4a") || mimeType.contains("aac") -> "m4a"
      mimeType.contains("ogg") || mimeType.contains("vorbis") -> "ogg"
      mimeType.contains("mpeg") || mimeType.contains("mp3") -> "mp3"
      mimeType.contains("flac") -> "flac"
      else -> "m4a"
    }

  private fun mimeTypeForExtension(ext: String): String =
    when (ext.lowercase()) {
      "mp3" -> "audio/mpeg"
      "m4a" -> "audio/mp4"
      "webm" -> "audio/webm"
      "ogg" -> "audio/ogg"
      "flac" -> "audio/flac"
      else -> "audio/mp4"
    }

  private suspend fun fetchSongYear(songId: String): Int? =
    YouTube.getMediaInfo(songId).getOrNull()?.uploadDate?.let {
      Regex("(19|20)\\d{2}").find(it)?.value?.toIntOrNull()
    }

  private fun downloadStream(
    playbackData: echo.music.iad1tya.utils.YTPlayerUtils.PlaybackData,
    destFile: File,
    onProgress: suspend (Int) -> Unit = {},
  ) {
    val requestBuilder = Request.Builder().url(playbackData.streamUrl)
    playbackData.headers?.forEach { (key, value) ->
      requestBuilder.header(key, value)
    }
    requestBuilder.header("Range", "bytes=0-")

    var response = httpClient.newCall(requestBuilder.build()).execute()
    if (!response.isSuccessful && response.code == 416) {
      response.close()
      val plainBuilder = Request.Builder().url(playbackData.streamUrl)
      playbackData.headers?.forEach { (key, value) ->
        plainBuilder.header(key, value)
      }
      response = httpClient.newCall(plainBuilder.build()).execute()
    }

    var totalBytes = -1L
    var bytesWritten = 0L
    var lastReportedPercent = -1

    response.use { res ->
      if (!res.isSuccessful) error("Stream request failed with HTTP ${res.code}")
      val body = res.body ?: error("No response body")
      val contentRangeTotal =
        res.header("Content-Range")?.substringAfterLast('/')?.trim()?.toLongOrNull()
      totalBytes =
        contentRangeTotal
          ?: body.contentLength().takeIf { it > 0 }
          ?: playbackData.format.contentLength?.takeIf { it > 0 }
          ?: -1L
      val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
      body.byteStream().use { input ->
        destFile.outputStream().use { output ->
          var read: Int
          while (input.read(buffer).also { read = it } != -1) {
            output.write(buffer, 0, read)
            bytesWritten += read
            if (totalBytes > 0) {
              val percent = ((bytesWritten * 100) / totalBytes).toInt().coerceIn(0, 99)
              if (percent >= lastReportedPercent + 2) {
                lastReportedPercent = percent
                kotlinx.coroutines.runBlocking { onProgress(percent) }
              }
            }
          }
          output.flush()
        }
      }
    }
    if (bytesWritten <= 0L) {
      error("Downloaded audio stream is empty")
    }
  }

  private fun downloadArtwork(artworkUrl: String, destFile: File): Boolean {
    if (artworkUrl.isBlank()) return false
    return runCatching {
        httpClient.newCall(Request.Builder().url(artworkUrl).build()).execute().use { response ->
          if (!response.isSuccessful) return@use
          response.body?.byteStream()?.use { input ->
            destFile.outputStream().use { output ->
              input.copyTo(output)
              output.flush()
            }
          }
        }
      }
      .isSuccess && destFile.length() > 0L
  }

  private fun convertToMp3(
    sourceFile: File,
    outputFile: File,
    songTitle: String,
    songArtist: String,
    songAlbum: String,
    year: Int?,
    artworkFile: File?,
  ) {
    val command =
      buildFfmpegCommand(
        inputPath = sourceFile.absolutePath,
        outputPath = outputFile.absolutePath,
        title = songTitle,
        artist = songArtist,
        album = songAlbum,
        year = year,
        coverPath = artworkFile?.absolutePath,
      )
    val session = FFmpegKit.execute(command)
    val returnCode = session.returnCode
    if (returnCode == null || !ReturnCode.isSuccess(returnCode)) {
      error("FFmpeg failed: ${session.output}")
    }
    if (!outputFile.exists() || outputFile.length() <= 0L) {
      error("Exported MP3 file is empty")
    }
  }

  private fun writeOutputFile(
    safeTitle: String,
    extension: String,
    mimeType: String,
    targetDirectoryUri: String,
    sourceFile: File,
  ) {
    val cleanExt = extension.trimStart('.').ifBlank { "mp3" }
    val targetName = "$safeTitle.$cleanExt"
    val uri = Uri.parse(targetDirectoryUri)
    if (uri.scheme == "file") {
      val folder = File(uri.path ?: error("Invalid export directory"))
      if (!folder.exists() && !folder.mkdirs()) error("Unable to create export directory")
      sourceFile.copyTo(File(folder, targetName), overwrite = true)
    } else {
      val destinationDir =
        DocumentFile.fromTreeUri(this, uri) ?: error("Export directory unavailable")
      val existing = destinationDir.findFile(targetName)
      val outputFile =
        existing
          ?: destinationDir.createFile(mimeType, targetName)
          ?: error("Unable to create output file")
      // Some SAF providers append a second extension (e.g. "Song.mp3.mp3"); clean it up.
      val createdName = outputFile.name
      if (createdName != null && createdName.endsWith(".$cleanExt.$cleanExt", ignoreCase = true)) {
        runCatching { outputFile.renameTo(targetName) }
      }
      sourceFile.inputStream().use { input ->
        contentResolver.openOutputStream(outputFile.uri, "wt")!!.use { input.copyTo(it) }
      }
    }
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onDestroy() {
    serviceScope.cancel()
    super.onDestroy()
  }

  private suspend fun addExportedSongId(songId: String) {
    dataStore.edit { preferences ->
      val current =
        preferences[ExportedSongIdsKey]
          .orEmpty()
          .split(',')
          .map { it.trim() }
          .filter { it.isNotBlank() }
      val updated = listOf(songId) + current.filterNot { it == songId }
      preferences[ExportedSongIdsKey] = updated.take(1000).joinToString(",")
    }
  }

  private suspend fun addExportingSongId(songId: String) {
    dataStore.edit { preferences ->
      val current =
        preferences[ExportingSongIdsKey]
          .orEmpty()
          .split(',')
          .map { it.trim() }
          .filter { it.isNotBlank() }
      val updated = listOf(songId) + current.filterNot { it == songId }
      preferences[ExportingSongIdsKey] = updated.take(1000).joinToString(",")
    }
  }

  private suspend fun removeExportingSongId(songId: String) {
    dataStore.edit { preferences ->
      val current =
        preferences[ExportingSongIdsKey]
          .orEmpty()
          .split(',')
          .map { it.trim() }
          .filter { it.isNotBlank() }
      preferences[ExportingSongIdsKey] = current.filterNot { it == songId }.joinToString(",")
    }
  }

  private suspend fun updateExportProgress(songId: String, percent: Int) {
    dataStore.edit { preferences ->
      val current =
        preferences[ExportProgressKey]
          .orEmpty()
          .split(',')
          .filter { it.isNotBlank() }
          .associate {
            val parts = it.split(':')
            parts[0] to (parts.getOrNull(1)?.toIntOrNull() ?: 0)
          }
          .toMutableMap()
      current[songId] = percent
      preferences[ExportProgressKey] = current.map { "${it.key}:${it.value}" }.joinToString(",")
    }
  }

  private suspend fun clearExportProgress(songId: String) {
    dataStore.edit { preferences ->
      val current =
        preferences[ExportProgressKey]
          .orEmpty()
          .split(',')
          .filter { it.isNotBlank() }
          .associate {
            val parts = it.split(':')
            parts[0] to (parts.getOrNull(1)?.toIntOrNull() ?: 0)
          }
          .toMutableMap()
      current.remove(songId)
      preferences[ExportProgressKey] = current.map { "${it.key}:${it.value}" }.joinToString(",")
    }
  }

  companion object {
    private const val EXTRA_SONG_ID = "extra_song_id"
    private const val EXTRA_SONG_TITLE = "extra_song_title"
    private const val EXTRA_SONG_ARTIST = "extra_song_artist"
    private const val EXTRA_SONG_ALBUM = "extra_song_album"
    private const val EXTRA_ARTWORK_URL = "extra_artwork_url"
    private const val EXTRA_TARGET_DIRECTORY_URI = "extra_target_directory_uri"

    fun start(
      context: Context,
      songId: String,
      songTitle: String,
      songArtist: String,
      songAlbum: String,
      artworkUrl: String,
      targetDirectoryUri: String,
    ) {
      val intent =
        Intent(context, AudioExportService::class.java).apply {
          putExtra(EXTRA_SONG_ID, songId)
          putExtra(EXTRA_SONG_TITLE, songTitle)
          putExtra(EXTRA_SONG_ARTIST, songArtist)
          putExtra(EXTRA_SONG_ALBUM, songAlbum)
          putExtra(EXTRA_ARTWORK_URL, artworkUrl)
          putExtra(EXTRA_TARGET_DIRECTORY_URI, targetDirectoryUri)
        }
      context.startService(intent)
    }

    private fun sanitizeTitle(title: String): String =
      title.replace(Regex("[\\\\/:*?\"<>|]"), "_").replace(Regex("\\s+"), " ").trim().ifBlank {
        "song_${System.currentTimeMillis()}"
      }

    private fun buildFfmpegCommand(
      inputPath: String,
      outputPath: String,
      title: String,
      artist: String,
      album: String,
      year: Int?,
      coverPath: String?,
    ): String {
      val escapedInput = inputPath.ffmpegEscape()
      val escapedOutput = outputPath.ffmpegEscape()
      val titleMeta = title.ffmpegEscape()
      val artistMeta = artist.ffmpegEscape()
      val albumMeta = album.ffmpegEscape()
      val yearMeta = year?.toString()?.ffmpegEscape()
      val dateFlags =
        if (yearMeta != null) " -metadata date='$yearMeta' -metadata year='$yearMeta'" else ""
      return if (coverPath != null) {
        val escapedCover = coverPath.ffmpegEscape()
        "-y -i '$escapedInput' -i '$escapedCover' -map 0:a -map 1:v -c:v mjpeg -disposition:v attached_pic -c:a libmp3lame -b:a 320k -id3v2_version 3 -metadata title='$titleMeta' -metadata artist='$artistMeta' -metadata album='$albumMeta'$dateFlags -metadata:s:v title='Album cover' -metadata:s:v comment='Cover (front)' '$escapedOutput'"
      } else {
        "-y -i '$escapedInput' -c:a libmp3lame -b:a 320k -id3v2_version 3 -metadata title='$titleMeta' -metadata artist='$artistMeta' -metadata album='$albumMeta'$dateFlags '$escapedOutput'"
      }
    }

    private fun String.ffmpegEscape(): String = replace("'", "'\\''")
  }
}
