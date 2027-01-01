package echo.music.iad1tya.echomusic.component

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import echo.music.iad1tya.R
import echo.music.iad1tya.echomusic.updater.ChangelogSection
import echo.music.iad1tya.ui.component.glass.TuneifyGlassTokens
import echo.music.iad1tya.ui.utils.parseMarkdownToSections
import echo.music.iad1tya.ui.utils.parseSimpleMarkdown
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

private val updateDownloadClient: OkHttpClient by lazy {
  OkHttpClient.Builder()
    .followRedirects(true)
    .followSslRedirects(true)
    .connectTimeout(20, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .build()
}

/**
 * Tuneify In-App Auto-Update Dialog with embedded download manager and direct APK installer.
 */
@Composable
fun UpdateAvailableDialog(
  version: String,
  changelog: List<ChangelogSection>,
  description: String?,
  apkUrl: String? = null,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  var isDownloading by remember { mutableStateOf(false) }
  var downloadProgress by remember { mutableFloatStateOf(0f) }
  var downloadError by remember { mutableStateOf<String?>(null) }
  var downloadedFile by remember { mutableStateOf<File?>(null) }
  var isDownloaded by remember { mutableStateOf(false) }

  fun triggerInstall(file: File) {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        if (!context.packageManager.canRequestPackageInstalls()) {
          val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          context.startActivity(intent)
          downloadError = "Allow \"Install unknown apps\" for Tuneify, then tap Install Now."
          return
        }
      }

      downloadError = null
      val contentUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.FileProvider",
        file
      )

      val installIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(contentUri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(installIntent)
    } catch (e: SecurityException) {
      downloadError = "In-app install unavailable in this build. Opening download page..."
      val fallbackUrl = apkUrl?.takeIf { it.isNotBlank() }
        ?: "https://github.com/VivxKumar07/Tuneify/releases/tag/$version"
      runCatching {
        context.startActivity(
          Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        )
      }
    } catch (e: Exception) {
      downloadError = "Installation error: ${e.message}"
    }
  }

  fun startDownload() {
    val downloadEndpoint = apkUrl?.takeIf { it.isNotBlank() }
      ?: "https://github.com/VivxKumar07/Tuneify/releases/download/$version/Tuneify_${version}_arm64-v8a_release.apk"

    isDownloading = true
    downloadError = null
    downloadProgress = 0f

    coroutineScope.launch(Dispatchers.IO) {
      var outputFile: File? = null
      try {
        val request = Request.Builder()
          .url(downloadEndpoint)
          .header("User-Agent", "Tuneify-App")
          .build()

        val response = updateDownloadClient.newCall(request).execute()
        response.use { res ->
          if (!res.isSuccessful) {
            throw Exception("Server returned HTTP ${res.code}")
          }

          val body = res.body ?: throw Exception("Empty response body")
          val totalLength = body.contentLength()
          val downloadDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "tuneify_updates")
          if (!downloadDir.exists()) {
            downloadDir.mkdirs()
          }

          val targetFile = File(downloadDir, "Tuneify-$version.apk")
          outputFile = targetFile

          BufferedInputStream(body.byteStream(), 256 * 1024).use { inputStream ->
            BufferedOutputStream(FileOutputStream(targetFile), 256 * 1024).use { outputStream ->
              val buffer = ByteArray(128 * 1024)
              var bytesRead: Int
              var totalBytesRead = 0L
              var lastProgressUpdate = 0L

              while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                if (!isActive) {
                  throw CancellationException("Download cancelled")
                }
                outputStream.write(buffer, 0, bytesRead)
                totalBytesRead += bytesRead
                if (totalLength > 0) {
                  val now = System.currentTimeMillis()
                  if (now - lastProgressUpdate >= 100L || totalBytesRead == totalLength) {
                    lastProgressUpdate = now
                    val progress = (totalBytesRead.toFloat() / totalLength.toFloat()).coerceIn(0f, 1f)
                    withContext(Dispatchers.Main) {
                      downloadProgress = progress
                    }
                  }
                }
              }
              outputStream.flush()
            }
          }

          withContext(Dispatchers.Main) {
            downloadProgress = 1f
            isDownloading = false
            isDownloaded = true
            downloadedFile = targetFile
            // Automatically prompt installation
            triggerInstall(targetFile)
          }
        }
      } catch (e: CancellationException) {
        outputFile?.delete()
        throw e
      } catch (e: Exception) {
        outputFile?.delete()
        withContext(Dispatchers.Main) {
          isDownloading = false
          downloadError = e.message ?: "Failed to download update"
        }
      }
    }
  }

  Dialog(
    onDismissRequest = { if (!isDownloading) onDismiss() },
    properties = DialogProperties(dismissOnBackPress = !isDownloading, dismissOnClickOutside = !isDownloading)
  ) {
    val crimson = Color(0xFFFF3358)
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 6.dp),
      shape = RoundedCornerShape(28.dp),
      color = Color(0xFF101014),
      border = androidx.compose.foundation.BorderStroke(
        1.dp,
        Color(0x22FFFFFF)
      ),
      tonalElevation = 0.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Header with Tuneify emblem + close button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF180A0E))
                .border(1.dp, crimson.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
              contentAlignment = Alignment.Center
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.5.dp)
              ) {
                listOf(8.dp, 14.dp, 22.dp, 14.dp, 8.dp).forEachIndexed { idx, h ->
                  Box(
                    modifier = Modifier
                      .width(2.5.dp)
                      .height(h)
                      .clip(RoundedCornerShape(2.dp))
                      .background(if (idx == 2) crimson else Color.White)
                  )
                }
              }
            }

            Column {
              Text(
                text = "New Update Available",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "A fresh release of Tuneify is ready",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF9A9AA2)
              )
            }
          }
          if (!isDownloading) {
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
              Icon(
                painter = painterResource(R.drawable.close),
                contentDescription = "Close",
                tint = Color(0xFF9A9AA2),
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }

        // Version transition pill bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF16161B))
            .border(0.8.dp, Color(0x16FFFFFF), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .background(Color(0xFF232329))
              .padding(horizontal = 12.dp, vertical = 4.dp)
          ) {
            Text(
              text = "v${echo.music.iad1tya.BuildConfig.VERSION_NAME}",
              color = Color(0xFFA0A0A8),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
          Spacer(Modifier.width(12.dp))
          Icon(
            painter = painterResource(R.drawable.navigate_next),
            contentDescription = null,
            tint = crimson,
            modifier = Modifier.size(18.dp)
          )
          Spacer(Modifier.width(12.dp))
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .background(crimson.copy(alpha = 0.18f))
              .border(1.dp, crimson.copy(alpha = 0.50f), RoundedCornerShape(999.dp))
              .padding(horizontal = 12.dp, vertical = 4.dp)
          ) {
            Text(
              text = if (version.startsWith("v")) version else "v$version",
              color = Color(0xFFFF6B84),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }

        // Changelog Content
        val (effectiveDescription, effectiveSections) = remember(changelog, description) {
          if (changelog.isNotEmpty()) {
            Pair(description?.takeIf { it.isNotBlank() }, changelog)
          } else if (!description.isNullOrBlank()) {
            parseMarkdownToSections(description)
          } else {
            Pair("Performance improvements, UI refinements, and stability fixes.", emptyList())
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "WHAT'S NEW",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            color = Color(0xFF9A9AA2),
            modifier = Modifier.padding(start = 2.dp)
          )
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 220.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFF0A0A0D))
              .border(0.8.dp, Color(0x16FFFFFF), RoundedCornerShape(16.dp))
              .padding(14.dp)
              .verticalScroll(rememberScrollState())
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              if (!effectiveDescription.isNullOrBlank()) {
                Text(
                  text = parseSimpleMarkdown(effectiveDescription, crimson),
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFE0E0E5),
                  lineHeight = 19.sp
                )
              }

              if (effectiveSections.isNotEmpty()) {
                effectiveSections.forEach { section ->
                  if (section.title.isNotBlank()) {
                    Text(
                      text = section.title,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      modifier = Modifier.padding(top = 4.dp)
                    )
                  }
                  section.items.forEach { item ->
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = crimson,
                        fontWeight = FontWeight.Bold
                      )
                      Text(
                        text = parseSimpleMarkdown(item.trim(), crimson),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC8C8CE),
                        modifier = Modifier.weight(1f)
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Download progress or error
        if (isDownloading) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Downloading update…",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD0D0D6)
              )
              Text(
                text = "${(downloadProgress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = crimson
              )
            }

            LinearProgressIndicator(
              progress = { downloadProgress },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
              color = crimson,
              trackColor = Color(0xFF232329)
            )
          }
        } else if (downloadError != null) {
          Text(
            text = downloadError ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFFF6B84)
          )
        }

        // Full-width pill action buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          if (!isDownloading) {
            Button(
              onClick = onDismiss,
              modifier = Modifier.weight(1f).height(46.dp),
              shape = RoundedCornerShape(23.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF222228),
                contentColor = Color.White
              )
            ) {
              Text(
                text = "Later",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
              )
            }
          }

          Button(
            onClick = {
              if (isDownloaded && downloadedFile != null) {
                triggerInstall(downloadedFile!!)
              } else if (!isDownloading) {
                startDownload()
              }
            },
            enabled = !isDownloading,
            modifier = Modifier.weight(if (isDownloading) 1f else 1.4f).height(46.dp),
            shape = RoundedCornerShape(23.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = Color.Black,
              disabledContainerColor = Color(0xFF2A2A32),
              disabledContentColor = Color(0xFFA0A0A8)
            )
          ) {
            Text(
              text = when {
                isDownloading -> "Downloading…"
                isDownloaded -> "Install Now"
                else -> "Update Now"
              },
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
          }
        }
      }
    }
  }
}
