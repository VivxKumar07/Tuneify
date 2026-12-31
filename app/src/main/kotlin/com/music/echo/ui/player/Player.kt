package echo.music.iad1tya.ui.player

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.TextureView
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.Player.STATE_ENDED
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.size.Size as CoilSize
import coil3.toBitmap
import dagger.hilt.android.EntryPointAccessors
import echo.music.iad1tya.LocalDatabase
import echo.music.iad1tya.LocalDownloadUtil
import echo.music.iad1tya.LocalListenTogetherManager
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R

import echo.music.iad1tya.applecanvas.AppleMusicCanvasProvider
import echo.music.iad1tya.canvas.CanvasArtwork
import echo.music.iad1tya.canvas.TidalCanvasProvider
import echo.music.iad1tya.constants.AudioQuality
import echo.music.iad1tya.constants.AudioQualityKey
import echo.music.iad1tya.constants.CanvasThumbnailAnimationKey
import echo.music.iad1tya.constants.CropAlbumArtKey
import echo.music.iad1tya.constants.DarkModeKey
import echo.music.iad1tya.constants.EnableLyricsThumbnailPlayPauseKey
import echo.music.iad1tya.constants.HidePlayerThumbnailKey
import echo.music.iad1tya.constants.HideStatusBarOnFullscreenKey
import echo.music.iad1tya.constants.KeepScreenOn
import echo.music.iad1tya.constants.PlayerBackgroundStyle
import echo.music.iad1tya.constants.PlayerBackgroundStyleKey
import echo.music.iad1tya.constants.PlayerButtonsStyle
import echo.music.iad1tya.constants.PlayerButtonsStyleKey
import echo.music.iad1tya.constants.PlayerHorizontalPadding
import echo.music.iad1tya.constants.QueuePeekHeight
import echo.music.iad1tya.constants.ShowBestPartKey
import echo.music.iad1tya.constants.ShowLyricsOnPlayerKey
import echo.music.iad1tya.constants.SliderStyle
import echo.music.iad1tya.constants.SliderStyleKey
import echo.music.iad1tya.constants.SquigglySliderKey
import echo.music.iad1tya.constants.WavyPlayPauseKey
import echo.music.iad1tya.constants.SwipeLyricsKey
import echo.music.iad1tya.constants.ThumbnailCornerRadius
import echo.music.iad1tya.constants.UseNewPlayerDesignKey
import echo.music.iad1tya.db.entities.LyricsEntity
import echo.music.iad1tya.echomusic.getConnectedBluetoothDeviceName
import echo.music.iad1tya.echomusic.isBuds
import echo.music.iad1tya.echomusic.isSpeaker
import echo.music.iad1tya.echomusiccanvas.echomusicCanvasProvider
import echo.music.iad1tya.extensions.SwipeGesture
import echo.music.iad1tya.extensions.togglePlayPause
import echo.music.iad1tya.models.MediaMetadata
import echo.music.iad1tya.playback.BestParts
import echo.music.iad1tya.playback.ExoDownloadService
import echo.music.iad1tya.podcast.PodcastVideoProvider
import echo.music.iad1tya.utils.PlayerClient
import androidx.compose.material3.IconButton
import echo.music.iad1tya.extensions.toggleRepeatMode
import echo.music.iad1tya.ui.component.BottomSheet
import echo.music.iad1tya.ui.component.BottomSheetState
import echo.music.iad1tya.ui.component.HeartBurstIcon
import echo.music.iad1tya.ui.component.Icon as MIcon
import echo.music.iad1tya.ui.component.LocalBottomSheetPageState
import echo.music.iad1tya.ui.component.LocalMenuState
import echo.music.iad1tya.ui.component.Lyrics
import echo.music.iad1tya.ui.component.PlayerSliderTrack
import echo.music.iad1tya.ui.component.ResizableIconButton
import echo.music.iad1tya.ui.component.SquigglySlider
import echo.music.iad1tya.ui.theme.TuneifyTokens
import echo.music.iad1tya.ui.theme.neoShadow
import echo.music.iad1tya.ui.component.glass.AudioWaveformVisualizer
import echo.music.iad1tya.ui.component.glass.DynamicArtworkBackground
import echo.music.iad1tya.ui.component.glass.GlassPill
import echo.music.iad1tya.ui.component.glass.LocalDynamicAccentColor
import echo.music.iad1tya.ui.component.glass.OrganicArtworkContainer
import echo.music.iad1tya.ui.component.glass.TuneifyGlassTokens
import echo.music.iad1tya.ui.component.glass.dynamicGlassBase
import echo.music.iad1tya.ui.component.glass.dynamicGlassSurface
import com.music.innertube.YouTube
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import com.music.innertube.models.YouTubeClient
import echo.music.iad1tya.models.toMediaMetadata
import echo.music.iad1tya.playback.queues.YouTubeQueue
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.drawBehind
import echo.music.iad1tya.ui.component.WavySlider
import echo.music.iad1tya.ui.component.rememberBottomSheetState
import echo.music.iad1tya.ui.menu.OldPlayerMenu
import echo.music.iad1tya.ui.menu.PlayerMenu
import echo.music.iad1tya.ui.screens.settings.DarkMode
import echo.music.iad1tya.ui.theme.PlayerColorExtractor
import echo.music.iad1tya.ui.theme.PlayerSliderColors
import echo.music.iad1tya.ui.utils.ShowMediaInfo
import echo.music.iad1tya.ui.utils.ShowOffsetDialog
import echo.music.iad1tya.utils.isLocalMediaId
import echo.music.iad1tya.utils.makeTimeString
import echo.music.iad1tya.utils.rememberEnumPreference
import echo.music.iad1tya.utils.rememberPreference
import java.io.File
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private data class WavyShape(val sides: Int, val indent: Float, val rotationDegrees: Float) :
  Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density
  ): Outline {
    val path = Path()
    val maxRadiusX = size.width / 2f
    val maxRadiusY = size.height / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f

    val steps = 120
    val rotationRad = rotationDegrees * Math.PI / 180.0
    for (i in 0..steps) {
      val angle = i * Math.PI * 2 / steps
      val bumpAngle = angle - rotationRad
      val r = 1f - indent + indent * cos(sides * bumpAngle)
      val x = cx + maxRadiusX * r * cos(angle)
      val y = cy + maxRadiusY * r * sin(angle)
      if (i == 0) path.moveTo(x.toFloat(), y.toFloat()) else path.lineTo(x.toFloat(), y.toFloat())
    }
    path.close()
    return Outline.Generic(path)
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BottomSheetPlayer(
  state: BottomSheetState,
  navController: NavController,
  modifier: Modifier = Modifier,
  pureBlack: Boolean,
  expandQueueRequested: Boolean = false,
  onQueueExpanded: () -> Unit = {},
  showPlayerMenuRequested: Boolean = false,
  onPlayerMenuShown: () -> Unit = {},
  showLyricsRequested: Boolean = false,
  onLyricsShown: () -> Unit = {},
) {
  val context = LocalContext.current
  val database = LocalDatabase.current
  val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  val menuState = LocalMenuState.current
  val bottomSheetPageState = LocalBottomSheetPageState.current
  val playerConnection = LocalPlayerConnection.current ?: return

  val (useNewPlayerDesign, onUseNewPlayerDesignChange) =
    rememberPreference(UseNewPlayerDesignKey, defaultValue = true)
  val showCodecOnPlayer by
    rememberPreference(echo.music.iad1tya.constants.ShowCodecOnPlayerKey, false)
  val hidePlayerSlider by
    rememberPreference(echo.music.iad1tya.constants.HidePlayerSliderKey, false)
  val (hidePlayerThumbnail, onHidePlayerThumbnailChange) =
    rememberPreference(HidePlayerThumbnailKey, false)
  val cropAlbumArt by rememberPreference(CropAlbumArtKey, false)
  val showLyricsOnPlayer by rememberPreference(ShowLyricsOnPlayerKey, false)
  val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
  val isLocalMedia = mediaMetadata?.id?.isLocalMediaId() == true

  val playerBackgroundPref by
    rememberEnumPreference(
      key = PlayerBackgroundStyleKey,
      defaultValue = PlayerBackgroundStyle.DEFAULT
    )
  val playerBackground = playerBackgroundPref
  val playerButtonsStyle by
    rememberEnumPreference(key = PlayerButtonsStyleKey, defaultValue = PlayerButtonsStyle.DEFAULT)

  val isSystemInDarkTheme = isSystemInDarkTheme()
  val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
  val useDarkTheme =
    remember(darkTheme, isSystemInDarkTheme) {
      if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
    }

  val dataSaverEnabled by
    rememberPreference(key = echo.music.iad1tya.constants.DataSaverEnabledKey, defaultValue = false)
  val enableCanvasPref by rememberPreference(CanvasThumbnailAnimationKey, true)
  val enableCanvas = if (dataSaverEnabled) false else enableCanvasPref

  val shouldUseDarkButtonColors =
    remember(playerBackground, useDarkTheme) {
      when (playerBackground) {
        PlayerBackgroundStyle.BLUR,
        PlayerBackgroundStyle.GRADIENT,
        PlayerBackgroundStyle.GLOW_ANIMATED,
        PlayerBackgroundStyle.APPLE_MUSIC,
        PlayerBackgroundStyle.LIVE_MESH,
        PlayerBackgroundStyle.LIQUID_GLASS -> true
        PlayerBackgroundStyle.DEFAULT -> useDarkTheme
      }
    }
  val isPlaying by playerConnection.isPlaying.collectAsState()
  val isCrossfading by playerConnection.isCrossfading.collectAsState()
  val isAutomixing by playerConnection.isAutomixing.collectAsState()
  val automixDebug by playerConnection.automixDebugInfo.collectAsState()
  val automixDebugOverlayEnabled by
    rememberPreference(echo.music.iad1tya.constants.AutomixDebugOverlayKey, false)

  var currentAudioFormat by remember { mutableStateOf<androidx.media3.common.Format?>(null) }
  DisposableEffect(playerConnection, isCrossfading) {
    val playerToListen = playerConnection.player
    val listener =
      object : Player.Listener {
        override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
          val audioTrack = tracks.groups.firstOrNull { it.type == C.TRACK_TYPE_AUDIO }
          currentAudioFormat = audioTrack?.getTrackFormat(0)
        }
      }
    playerToListen.addListener(listener)
    currentAudioFormat =
      playerToListen.currentTracks.groups
        .firstOrNull { it.type == C.TRACK_TYPE_AUDIO }
        ?.getTrackFormat(0)
    onDispose { playerToListen.removeListener(listener) }
  }
  val swipeLyrics by rememberPreference(SwipeLyricsKey, false)
  val enableLyricsThumbnailPlayPause by rememberPreference(EnableLyricsThumbnailPlayPauseKey, false)
  val isKeepScreenOn by rememberPreference(KeepScreenOn, false)
  val keepScreenOn = isPlaying && isKeepScreenOn

  DisposableEffect(
    playerBackground,
    state.isExpanded,
    useDarkTheme,
    keepScreenOn,
    mediaMetadata?.id
  ) {
    val window = (context as? android.app.Activity)?.window
    if (window != null && state.isExpanded) {
      val insetsController = WindowCompat.getInsetsController(window, window.decorView)

      val isLocal = mediaMetadata?.id?.isLocalMediaId() == true
      if (
        isLocal ||
          playerBackground in
            listOf(
              PlayerBackgroundStyle.BLUR,
              PlayerBackgroundStyle.GRADIENT,
              PlayerBackgroundStyle.GLOW_ANIMATED,
              PlayerBackgroundStyle.APPLE_MUSIC,
              PlayerBackgroundStyle.LIVE_MESH
            )
      ) {
        insetsController.isAppearanceLightStatusBars = false
      } else {
        insetsController.isAppearanceLightStatusBars = !useDarkTheme
      }

      if (keepScreenOn && state.isExpanded)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    onDispose {
      if (window != null) {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = !useDarkTheme
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      }
    }
  }
  val onBackgroundColor =
    when (playerBackground) {
      PlayerBackgroundStyle.DEFAULT -> MaterialTheme.colorScheme.onSurface
      else -> MaterialTheme.colorScheme.onSurface
    }
  val useBlackBackground =
    remember(isSystemInDarkTheme, darkTheme, pureBlack) {
      val useDarkTheme =
        if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
      useDarkTheme && pureBlack
    }

  val playbackState by playerConnection.playbackState.collectAsState()
  val currentFormatEntity by database.format(mediaMetadata?.id).collectAsState(initial = null)
  val currentSong by playerConnection.currentSong.collectAsState(initial = null)
  val automix by playerConnection.service.automixItems.collectAsState()
  val repeatMode by playerConnection.repeatMode.collectAsState()
  val canSkipPrevious by playerConnection.canSkipPrevious.collectAsState()
  val canSkipNext by playerConnection.canSkipNext.collectAsState()
  val isMuted by playerConnection.isMuted.collectAsState()
  val playerVolume by playerConnection.service.playerVolume.collectAsState()

  val (audioQuality) = rememberEnumPreference(AudioQualityKey, defaultValue = AudioQuality.OPUS)
  val sliderStyle by rememberEnumPreference(SliderStyleKey, SliderStyle.SLIM)
  val squigglySlider by rememberPreference(SquigglySliderKey, defaultValue = false)
  val wavyPlayPause by rememberPreference(WavyPlayPauseKey, defaultValue = true)

  val listenTogetherManager = LocalListenTogetherManager.current
  val isListenTogetherGuest by
    listenTogetherManager?.guestPlaybackRestricted?.collectAsState(initial = false)
      ?: remember { mutableStateOf(false) }

  val castHandler =
    remember(playerConnection) {
      try {
        playerConnection.service.castConnectionHandler
      } catch (e: Exception) {
        null
      }
    }
  val isCasting by castHandler?.isCasting?.collectAsState() ?: remember { mutableStateOf(false) }
  val castDeviceName by
    castHandler?.castDeviceName?.collectAsState() ?: remember { mutableStateOf(null) }
  val castPosition by
    castHandler?.castPosition?.collectAsState() ?: remember { mutableLongStateOf(0L) }
  val castDuration by
    castHandler?.castDuration?.collectAsState() ?: remember { mutableLongStateOf(0L) }
  val castIsPlaying by
    castHandler?.castIsPlaying?.collectAsState() ?: remember { mutableStateOf(false) }
  val castVolume by
    castHandler?.castVolume?.collectAsState() ?: remember { mutableFloatStateOf(1f) }

  val effectiveIsPlaying = if (isCasting) castIsPlaying else isPlaying

  val positionState = remember { mutableLongStateOf(0L) }
  val durationState = remember { mutableLongStateOf(0L) }

  var position by positionState
  var duration by durationState

  val effectivePosition by remember {
    derivedStateOf {
      if (isCasting) {
        castPosition
      } else {
        position
      }
    }
  }

  var sliderPosition by remember { mutableStateOf<Long?>(null) }

  val automixDebugOverlay: @Composable () -> Unit = {
    if (automixDebugOverlayEnabled) {
      automixDebug?.let { dbg ->
        val mono =
          MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
          )
        Column(
          modifier =
            Modifier.padding(horizontal = PlayerHorizontalPadding, vertical = 4.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .padding(6.dp)
        ) {
          Text("AUTOMIX  ${dbg.status}", style = mono, color = Color.White)
          Text(
            "out: ${dbg.outBpm?.let { "%.1f bpm".format(it) } ?: "â€”"}" +
              (dbg.outConfidence?.let { "  conf %.2f".format(it) } ?: "") +
              (dbg.outMixOutMs?.takeIf { it > 0 }?.let { "  mixOut ${makeTimeString(it)}" } ?: ""),
            style = mono,
            color = Color.White.copy(alpha = 0.85f)
          )
          Text(
            "in:  ${dbg.inBpm?.let { "%.1f bpm".format(it) } ?: "â€”"}" +
              (dbg.inConfidence?.let { "  conf %.2f".format(it) } ?: "") +
              (dbg.inMixInMs?.takeIf { it > 0 }?.let { "  mixIn ${makeTimeString(it)}" } ?: ""),
            style = mono,
            color = Color.White.copy(alpha = 0.85f)
          )
          if (dbg.triggerTimeMs != null) {
            val remainingS =
              ((dbg.triggerTimeMs - (sliderPosition ?: effectivePosition)) / 1000).coerceAtLeast(0)
            Text(
              "mix @ ${makeTimeString(dbg.triggerTimeMs)} (in ${remainingS}s)" +
                (dbg.incomingStartMs?.let { "  from ${makeTimeString(it)}" } ?: "") +
                (dbg.tempoRatio?.let { "  Ã—%.3f".format(it) } ?: ""),
              style = mono,
              color = Color.White.copy(alpha = 0.85f)
            )
          }
        }
      }
    }
  }

  var lastManualSeekTime by remember { mutableLongStateOf(0L) }

  var gradientColors by remember { mutableStateOf<List<Color>>(emptyList()) }
  val gradientColorsCache = remember { mutableMapOf<String, List<Color>>() }

  if (!canSkipNext && automix.isNotEmpty()) {
    playerConnection.service.addToQueueAutomix(automix[0], 0)
  }

  val bluetoothDeviceName by
    produceState<String?>(initialValue = getConnectedBluetoothDeviceName(context)) {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

      val receiver =
        object : BroadcastReceiver() {
          override fun onReceive(context: Context, intent: Intent) {
            value = getConnectedBluetoothDeviceName(context)
          }
        }

      val callback =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
          object : android.media.AudioDeviceCallback() {
            override fun onAudioDevicesAdded(
              addedDevices: Array<out android.media.AudioDeviceInfo>?
            ) {
              value = getConnectedBluetoothDeviceName(context)
            }

            override fun onAudioDevicesRemoved(
              removedDevices: Array<out android.media.AudioDeviceInfo>?
            ) {
              value = getConnectedBluetoothDeviceName(context)
            }
          }
        } else null

      val filter =
        IntentFilter().apply {
          addAction(AudioManager.ACTION_HEADSET_PLUG)
          addAction("android.bluetooth.adapter.action.STATE_CHANGED")
          addAction("android.bluetooth.device.action.ACL_CONNECTED")
          addAction("android.bluetooth.device.action.ACL_DISCONNECTED")
          addAction("android.media.AUDIO_BECOMING_NOISY")
        }

      context.registerReceiver(receiver, filter)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && callback != null) {
        audioManager.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
      }

      awaitDispose {
        context.unregisterReceiver(receiver)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && callback != null) {
          audioManager.unregisterAudioDeviceCallback(callback)
        }
      }
    }

  val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
  val maxSystemVolume = remember {
    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat()
  }
  val systemVolume by
    produceState(
      initialValue =
        audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxSystemVolume
    ) {
      val receiver =
        object : BroadcastReceiver() {
          override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == "android.media.VOLUME_CHANGED_ACTION") {
              value =
                audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxSystemVolume
            }
          }
        }
      val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
      context.registerReceiver(receiver, filter)
      awaitDispose { context.unregisterReceiver(receiver) }
    }

  val defaultGradientColors =
    listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant)
  val fallbackColor = MaterialTheme.colorScheme.surface.toArgb()

  LaunchedEffect(mediaMetadata?.id, playerBackground) {
    if (
      playerBackground == PlayerBackgroundStyle.GRADIENT ||
        playerBackground == PlayerBackgroundStyle.GLOW_ANIMATED
    ) {
      val currentMetadata = mediaMetadata
      if (currentMetadata != null && currentMetadata.thumbnailUrl != null) {
        val cachedColors = gradientColorsCache[currentMetadata.id]
        if (cachedColors != null) {
          gradientColors = cachedColors
          return@LaunchedEffect
        }
        withContext(Dispatchers.IO) {
          val request =
            ImageRequest.Builder(context)
              .data(currentMetadata.thumbnailUrl)
              .size(100, 100)
              .allowHardware(false)
              .memoryCacheKey("gradient_${currentMetadata.id}")
              .build()

          val result = runCatching { context.imageLoader.execute(request) }.getOrNull()
          if (result != null) {
            val bitmap = result.image?.toBitmap()
            if (bitmap != null) {
              val palette =
                withContext(Dispatchers.Default) {
                  Palette.from(bitmap).maximumColorCount(8).resizeBitmapArea(100 * 100).generate()
                }
              val extractedColors =
                if (playerBackground == PlayerBackgroundStyle.GLOW_ANIMATED) {
                  listOfNotNull(
                      palette.getVibrantColor(fallbackColor).let { Color(it) },
                      palette.getLightVibrantColor(fallbackColor).let { Color(it) },
                      palette.getDarkVibrantColor(fallbackColor).let { Color(it) },
                      palette.getMutedColor(fallbackColor).let { Color(it) },
                      palette.getLightMutedColor(fallbackColor).let { Color(it) },
                      palette.getDarkMutedColor(fallbackColor).let { Color(it) }
                    )
                    .distinct()
                } else {
                  PlayerColorExtractor.extractGradientColors(
                    palette = palette,
                    fallbackColor = fallbackColor
                  )
                }
              gradientColorsCache[currentMetadata.id] = extractedColors
              withContext(Dispatchers.Main) { gradientColors = extractedColors }
            }
          }
        }
      }
    } else {
      gradientColors = emptyList()
    }
  }

  val TextBackgroundColor by
    animateColorAsState(
      targetValue =
        when {
          isLocalMedia -> Color.White
          playerBackground == PlayerBackgroundStyle.DEFAULT ->
            MaterialTheme.colorScheme.onBackground
          else -> Color.White
        },
      label = "TextBackgroundColor"
    )

  val icBackgroundColor by
    animateColorAsState(
      targetValue =
        when {
          isLocalMedia -> Color.Black
          playerBackground == PlayerBackgroundStyle.DEFAULT -> MaterialTheme.colorScheme.surface
          else -> Color.Black
        },
      label = "icBackgroundColor"
    )

  var canvasArtwork by remember(mediaMetadata?.id) { mutableStateOf<CanvasArtwork?>(null) }
  var canvasFetchInFlight by remember(mediaMetadata?.id) { mutableStateOf(false) }

  LaunchedEffect(mediaMetadata?.id, playerBackground) {
    if (playerBackground != PlayerBackgroundStyle.APPLE_MUSIC || !enableCanvas) {
      canvasArtwork = null
      return@LaunchedEffect
    }
    val item = mediaMetadata ?: return@LaunchedEffect

    CanvasArtworkPlaybackCache.get(item.id)?.let { cached ->
      canvasArtwork = cached
      return@LaunchedEffect
    }

    try {
      val file = File(context.filesDir, "canvas_${item.id}.json")
      if (file.exists()) {
        val cached = Json.decodeFromString<echo.music.iad1tya.canvas.CanvasArtwork>(file.readText())
        CanvasArtworkPlaybackCache.put(item.id, cached)
        canvasArtwork = cached
        return@LaunchedEffect
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }

    if (canvasFetchInFlight) return@LaunchedEffect
    canvasFetchInFlight = true

    withContext(Dispatchers.IO) {
      val storefront =
        Locale.getDefault().country.lowercase(Locale.ROOT).takeIf { it.length == 2 } ?: "us"
      val requestedTitle = item.title
      val requestedArtist = item.artists.joinToString { it.name }
      val requestedAlbum = item.album?.title ?: ""

      val s = normalizeCanvasSongTitle(requestedTitle)
      val a = normalizeCanvasArtistName(requestedArtist)

      val fetched =
        echomusicCanvasProvider.getBySongArtist(s, a)?.takeIf {
          !it.preferredAnimationUrl.isNullOrBlank()
        }
          ?: TidalCanvasProvider.getBySongArtist(s, a, requestedAlbum)?.takeIf {
            !it.preferredAnimationUrl.isNullOrBlank()
          }
          ?: AppleMusicCanvasProvider.getBySongArtist(s, a, requestedAlbum, storefront)?.takeIf {
            !it.preferredAnimationUrl.isNullOrBlank()
          }

      val validated =
        fetched?.let { artwork ->
          val localArtists = splitAndNormalizeArtists(requestedArtist)
          val returnedArtists = splitAndNormalizeArtists(artwork.artist ?: "")
          val artistMatches =
            localArtists.isNotEmpty() &&
              returnedArtists.isNotEmpty() &&
              (localArtists.any { local ->
                returnedArtists.any { it.equals(local, ignoreCase = true) }
              })

          if (artistMatches) artwork else null
        }

      withContext(Dispatchers.Main) {
        canvasArtwork = validated
        if (validated != null) {
          CanvasArtworkPlaybackCache.put(item.id, validated)
        }
        canvasFetchInFlight = false
      }
    }
  }

  val (textButtonColor, iconButtonColor) =
    when {
      isLocalMedia ||
        playerBackground == PlayerBackgroundStyle.BLUR ||
        playerBackground == PlayerBackgroundStyle.GRADIENT ||
        playerBackground == PlayerBackgroundStyle.GLOW_ANIMATED ||
        playerBackground == PlayerBackgroundStyle.APPLE_MUSIC ||
        playerBackground == PlayerBackgroundStyle.LIVE_MESH ||
        playerBackground == PlayerBackgroundStyle.LIQUID_GLASS -> {
        when (playerButtonsStyle) {
          PlayerButtonsStyle.DEFAULT -> Pair(Color.White, Color.Black)
          PlayerButtonsStyle.PRIMARY ->
            Pair(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
          PlayerButtonsStyle.TERTIARY ->
            Pair(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
        }
      }
      else -> {
        when (playerButtonsStyle) {
          PlayerButtonsStyle.DEFAULT ->
            if (useDarkTheme) Pair(Color.White, Color.Black) else Pair(Color.Black, Color.White)
          PlayerButtonsStyle.PRIMARY ->
            Pair(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
          PlayerButtonsStyle.TERTIARY ->
            Pair(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
        }
      }
    }

  val (sideButtonContainerColor, sideButtonContentColor) =
    when (playerButtonsStyle) {
      PlayerButtonsStyle.DEFAULT -> Pair(Color.White.copy(alpha = 0.2f), Color.White)
      PlayerButtonsStyle.PRIMARY ->
        Pair(
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer
        )
      PlayerButtonsStyle.TERTIARY ->
        Pair(
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer
        )
    }

  val download by
    LocalDownloadUtil.current.getDownload(mediaMetadata?.id ?: "").collectAsState(initial = null)

  val sleepTimerEnabled =
    remember(
      playerConnection.service.sleepTimer.triggerTime,
      playerConnection.service.sleepTimer.pauseWhenSongEnd
    ) {
      playerConnection.service.sleepTimer.isActive
    }

  var sleepTimerTimeLeft by remember { mutableLongStateOf(0L) }

  LaunchedEffect(sleepTimerEnabled) {
    if (sleepTimerEnabled) {
      while (isActive) {
        sleepTimerTimeLeft =
          if (playerConnection.service.sleepTimer.pauseWhenSongEnd) {
            playerConnection.player.duration - playerConnection.player.currentPosition
          } else {
            playerConnection.service.sleepTimer.triggerTime - System.currentTimeMillis()
          }
        delay(1000L)
      }
    }
  }

  var showSleepTimerDialog by remember { mutableStateOf(false) }

  var sleepTimerValue by remember { mutableFloatStateOf(30f) }
  if (showSleepTimerDialog) {
    AlertDialog(
      properties = DialogProperties(usePlatformDefaultWidth = false),
      onDismissRequest = { showSleepTimerDialog = false },
      icon = { Icon(painter = painterResource(R.drawable.bedtime), contentDescription = null) },
      title = { Text(stringResource(R.string.sleep_timer)) },
      confirmButton = {
        TextButton(
          onClick = {
            showSleepTimerDialog = false
            playerConnection.service.sleepTimer.start(sleepTimerValue.roundToInt())
          },
        ) {
          Text(stringResource(android.R.string.ok))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showSleepTimerDialog = false },
        ) {
          Text(stringResource(android.R.string.cancel))
        }
      },
      text = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text =
              pluralStringResource(
                R.plurals.minute,
                sleepTimerValue.roundToInt(),
                sleepTimerValue.roundToInt()
              ),
            style = MaterialTheme.typography.bodyLarge,
          )

          Slider(
            value = sleepTimerValue,
            onValueChange = { sleepTimerValue = it },
            valueRange = 5f..120f,
            steps = (120 - 5) / 5 - 1,
          )

          OutlinedIconButton(
            onClick = {
              showSleepTimerDialog = false
              playerConnection.service.sleepTimer.start(-1)
            },
          ) {
            Text(stringResource(R.string.end_of_song))
          }
        }
      },
    )
  }

  var showChoosePlaylistDialog by rememberSaveable { mutableStateOf(false) }

  var showInlineLyrics by rememberSaveable { mutableStateOf(false) }

  var isFullScreen by rememberSaveable { mutableStateOf(false) }

  val hideStatusBarOnFullscreen by
    rememberPreference(HideStatusBarOnFullscreenKey, defaultValue = false)

  DisposableEffect(isFullScreen, hideStatusBarOnFullscreen) {
    val window = (context as? android.app.Activity)?.window
    if (window != null) {
      val insetsController = WindowCompat.getInsetsController(window, window.decorView)
      if (isFullScreen && hideStatusBarOnFullscreen) {
        insetsController.hide(WindowInsetsCompat.Type.statusBars())
        insetsController.systemBarsBehavior =
          WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      } else {
        insetsController.show(WindowInsetsCompat.Type.statusBars())
      }
    }

    onDispose {
      if (window != null) {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.show(WindowInsetsCompat.Type.statusBars())
      }
    }
  }

  LaunchedEffect(isPlaying, isCasting) {
    if (!isCasting && isPlaying) {
      while (isActive) {
        delay(200)
        if (sliderPosition == null) {
          position = playerConnection.player.currentPosition
          duration = echo.music.iad1tya.playback.PlaybackCutoffGuard.computeEffectiveDuration(
            mediaMetadata?.duration,
            playerConnection.player.duration
          )
        }
      }
    }
  }

  LaunchedEffect(playbackState, mediaMetadata?.id) {
    if (!isCasting) {
      position = playerConnection.player.currentPosition
      duration = echo.music.iad1tya.playback.PlaybackCutoffGuard.computeEffectiveDuration(
        mediaMetadata?.duration,
        playerConnection.player.duration
      )
    }
  }

  LaunchedEffect(isCasting, castPosition, castDuration) {
    if (isCasting && sliderPosition == null) {
      val timeSinceManualSeek = System.currentTimeMillis() - lastManualSeekTime
      if (timeSinceManualSeek > 1500) {

        position = castPosition
        if (castDuration > 0) duration = castDuration
      }
    }
  }

  val dismissedBound =
    QueuePeekHeight + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

  val queueSheetState =
    rememberBottomSheetState(
      dismissedBound = dismissedBound,
      expandedBound = state.expandedBound,
      collapsedBound = dismissedBound + 1.dp,
      initialAnchor = 1
    )

  LaunchedEffect(expandQueueRequested) {
    if (expandQueueRequested) {
      state.expandSoft()
      queueSheetState.expandSoft()
      onQueueExpanded()
    }
  }

  LaunchedEffect(showPlayerMenuRequested, mediaMetadata) {
    if (showPlayerMenuRequested && mediaMetadata != null) {
      state.expandSoft()
      menuState.show {
        PlayerMenu(
          mediaMetadata = mediaMetadata!!,
          navController = navController,
          playerBottomSheetState = state,
          onShowDetailsDialog = {
            mediaMetadata?.id?.let { id ->
              bottomSheetPageState.show { ShowMediaInfo(id) }
            }
          },
          onDismiss = menuState::dismiss
        )
      }
      onPlayerMenuShown()
    }
  }

  LaunchedEffect(showLyricsRequested) {
    if (showLyricsRequested) {
      state.expandSoft()
      showInlineLyrics = true
      onLyricsShown()
    }
  }

  val playerAccentColor = gradientColors.firstOrNull() ?: LocalDynamicAccentColor.current
  val bottomSheetBackgroundColor =
    if (pureBlack) Color.Black else dynamicGlassBase(playerAccentColor)

  val showBestPart by rememberPreference(ShowBestPartKey, true)
  var showVideoMode by rememberSaveable { mutableStateOf(false) }
  var showFlowOverlay by remember { mutableStateOf(false) }
  var resolvedVideoId by remember(mediaMetadata?.id) { mutableStateOf<String?>(null) }
  var isResolvingVideoId by remember(mediaMetadata?.id) { mutableStateOf(false) }
  var videoStartPositionMs by remember(mediaMetadata?.id) { mutableStateOf(0L) }
  var lastVideoPositionMs by remember(mediaMetadata?.id) { mutableStateOf(0L) }

  LaunchedEffect(mediaMetadata?.id) {
    val meta = mediaMetadata ?: run {
      resolvedVideoId = null
      isResolvingVideoId = false
      showVideoMode = false
      return@LaunchedEffect
    }
    videoStartPositionMs = 0L
    lastVideoPositionMs = 0L
    isResolvingVideoId = true
    val foundVideoId = withContext(Dispatchers.IO) {
      if (meta.isVideoSong) {
        return@withContext meta.id
      }
      if (!meta.counterpartVideoId.isNullOrBlank()) {
        return@withContext meta.counterpartVideoId
      }
      val fromNext = try {
        YouTube.counterpartVideoId(meta.id)
      } catch (_: Exception) {
        null
      }
      if (!fromNext.isNullOrBlank()) {
        return@withContext fromNext
      }
      val title = meta.title.trim()
      val artist = meta.artists.firstOrNull()?.name.orEmpty().trim()
      if (title.isNotEmpty()) {
        PodcastVideoProvider.findOfficialMusicVideoId(title, artist)
      } else {
        null
      }
    }
    resolvedVideoId = foundVideoId?.takeIf { it.isNotBlank() }
    isResolvingVideoId = false
    if (resolvedVideoId == null && showVideoMode) {
      showVideoMode = false
    }
  }

  val backgroundAlphaProvider = remember(state) { { state.progress.coerceIn(0f, 1f) } }
  val showCanvas by remember(state) { derivedStateOf { backgroundAlphaProvider() > 0.01f } }

  BottomSheet(
    state = state,
    modifier = modifier,
    background = {
      val backgroundThumbnailUrl =
        mediaMetadata?.thumbnailUrl
          ?: playerConnection.player.currentMediaItem?.mediaMetadata?.artworkUri?.toString()
      Box(modifier = Modifier.fillMaxSize().background(bottomSheetBackgroundColor)) {
        when (playerBackground) {
          PlayerBackgroundStyle.BLUR -> {
            AnimatedContent(
              targetState = backgroundThumbnailUrl,
              transitionSpec = { fadeIn(tween(800)).togetherWith(fadeOut(tween(800))) },
              label = "blurBackground"
            ) { thumbnailUrl ->
              if (thumbnailUrl != null) {
                Box(modifier = Modifier.graphicsLayer { alpha = backgroundAlphaProvider() }) {
                  AsyncImage(
                    model =
                      ImageRequest.Builder(context)
                        .data(thumbnailUrl)
                        .size(100, 100)
                        .allowHardware(false)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().blur(if (useDarkTheme) 150.dp else 100.dp)
                  )
                  Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
                }
              }
            }
          }
          PlayerBackgroundStyle.GRADIENT -> {
            AnimatedContent(
              targetState = gradientColors,
              transitionSpec = { fadeIn(tween(800)).togetherWith(fadeOut(tween(800))) },
              label = "gradientBackground"
            ) { colors ->
              if (colors.isNotEmpty()) {
                val gradientColorStops =
                  if (colors.size >= 3) {
                    arrayOf(0.0f to colors[0], 0.5f to colors[1], 1.0f to colors[2])
                  } else {
                    arrayOf(
                      0.0f to colors[0],
                      0.6f to colors[0].copy(alpha = 0.7f),
                      1.0f to Color.Black
                    )
                  }
                Box(
                  Modifier.fillMaxSize()
                    .graphicsLayer { alpha = backgroundAlphaProvider() }
                    .background(Brush.verticalGradient(colorStops = gradientColorStops))
                    .background(Color.Black.copy(alpha = 0.2f))
                )
              }
            }
          }
          PlayerBackgroundStyle.GLOW_ANIMATED -> {
            AnimatedContent(
              targetState = gradientColors,
              transitionSpec = { fadeIn(tween(1200)) togetherWith fadeOut(tween(1200)) },
              label = "GlowAnimatedContent"
            ) { colors ->
              if (colors.isNotEmpty()) {
                val infiniteTransition = rememberInfiniteTransition(label = "GlowAnimation")

                val progress by
                  infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec =
                      infiniteRepeatable(
                        animation = tween(20000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                      ),
                    label = "glowProgress"
                  )

                fun rotatedColorAt(index: Int): Color {
                  val size = colors.size
                  val idx = index.toFloat() + progress * size
                  val a = kotlin.math.floor(idx).toInt() % size
                  val b = (a + 1) % size
                  val frac = idx - kotlin.math.floor(idx)
                  return androidx.compose.ui.graphics.lerp(
                    colors.getOrElse(a) { Color.DarkGray },
                    colors.getOrElse(b) { Color.DarkGray },
                    frac
                  )
                }

                fun oscillate(min: Float, max: Float, phase: Float, speed: Float = 1f): Float {
                  val v =
                    kotlin.math.sin(2f * kotlin.math.PI.toFloat() * (progress * speed + phase))
                  return min + (max - min) * ((v + 1f) * 0.5f)
                }

                val color1 = rotatedColorAt(0)
                val color2 = rotatedColorAt(1)
                val color3 = rotatedColorAt(2)
                val color4 = rotatedColorAt(3)
                val color5 = rotatedColorAt(4)
                val color6 = rotatedColorAt(5)

                val o1x = oscillate(0.0f, 1.0f, 0.00f, 1.0f)
                val o1y = oscillate(0.0f, 0.5f, 0.07f, 1.0f)
                val r1 = oscillate(0.8f, 1.6f, 0.12f, 1.0f)

                val o2x = oscillate(1.0f, 0.0f, 0.2f, 1.0f)
                val o2y = oscillate(0.5f, 1.0f, 0.25f, 1.0f)
                val r2 = oscillate(0.7f, 1.5f, 0.18f, 1.0f)

                val o3x = oscillate(0.2f, 0.8f, 0.33f, 1.0f)
                val o3y = oscillate(0.8f, 0.2f, 0.36f, 1.0f)
                val r3 = oscillate(0.6f, 1.4f, 0.29f, 1.0f)

                val o4x = oscillate(0.3f, 0.7f, 0.44f, 1.0f)
                val o4y = oscillate(0.2f, 0.8f, 0.41f, 1.0f)
                val r4 = oscillate(0.9f, 1.7f, 0.47f, 1.0f)

                val o5x = oscillate(0.4f, 0.6f, 0.55f, 1.0f)
                val o5y = oscillate(0.0f, 1.0f, 0.51f, 1.0f)
                val r5 = oscillate(0.7f, 1.5f, 0.58f, 1.0f)

                val o6x = oscillate(0.0f, 1.0f, 0.66f, 1.0f)
                val o6y = oscillate(0.5f, 0.7f, 0.62f, 1.0f)
                val r6 = oscillate(0.8f, 1.8f, 0.69f, 1.0f)

                Box(
                  modifier =
                    Modifier.fillMaxSize()
                      .graphicsLayer { alpha = backgroundAlphaProvider() }
                      .drawWithCache {
                        val width = size.width
                        val height = size.height
                        val baseColor = Color(0xFF050505)

                        val brush1 =
                          Brush.radialGradient(
                            colors =
                              listOf(
                                color1.copy(alpha = 0.85f),
                                color1.copy(alpha = 0.5f),
                                Color.Transparent
                              ),
                            center = Offset(width * o1x, height * o1y),
                            radius = width * r1
                          )
                        val brush2 =
                          Brush.radialGradient(
                            colors =
                              listOf(
                                color2.copy(alpha = 0.8f),
                                color2.copy(alpha = 0.45f),
                                Color.Transparent
                              ),
                            center = Offset(width * o2x, height * o2y),
                            radius = width * r2
                          )
                        val brush3 =
                          Brush.radialGradient(
                            colors =
                              listOf(
                                color3.copy(alpha = 0.75f),
                                color3.copy(alpha = 0.4f),
                                Color.Transparent
                              ),
                            center = Offset(width * o3x, height * o3y),
                            radius = width * r3
                          )
                        val brush4 =
                          Brush.radialGradient(
                            colors =
                              listOf(
                                color4.copy(alpha = 0.7f),
                                color4.copy(alpha = 0.35f),
                                Color.Transparent
                              ),
                            center = Offset(width * o4x, height * o4y),
                            radius = width * r4
                          )
                        val brush5 =
                          Brush.radialGradient(
                            colors =
                              listOf(
                                color5.copy(alpha = 0.65f),
                                color5.copy(alpha = 0.3f),
                                Color.Transparent
                              ),
                            center = Offset(width * o5x, height * o5y),
                            radius = width * r5
                          )
                        val brush6 =
                          Brush.radialGradient(
                            colors =
                              listOf(
                                color6.copy(alpha = 0.6f),
                                color6.copy(alpha = 0.25f),
                                Color.Transparent
                              ),
                            center = Offset(width * o6x, height * o6y),
                            radius = width * r6
                          )

                        onDrawBehind {
                          drawRect(color = baseColor)
                          drawRect(brush = brush1)
                          drawRect(brush = brush2)
                          drawRect(brush = brush3)
                          drawRect(brush = brush4)
                          drawRect(brush = brush5)
                          drawRect(brush = brush6)
                        }
                      }
                )
              }
            }
          }
          PlayerBackgroundStyle.APPLE_MUSIC -> {
            AnimatedContent(
              targetState = backgroundThumbnailUrl,
              transitionSpec = { fadeIn(tween(1200)).togetherWith(fadeOut(tween(1200))) },
              label = "appleMusicBackground"
            ) { thumbnailUrl ->
              if (thumbnailUrl != null) {
                Box(
                  modifier =
                    Modifier.fillMaxSize().graphicsLayer { alpha = backgroundAlphaProvider() }
                ) {
                  AsyncImage(
                    model =
                      ImageRequest.Builder(context)
                        .data(thumbnailUrl)
                        .size(128, 128)
                        .allowHardware(false)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().blur(150.dp)
                  )

                  val clearArtworkAlpha by
                    animateFloatAsState(
                      targetValue = if (showInlineLyrics) 0f else 1f,
                      animationSpec = tween(500),
                      label = "clearArtworkAlpha"
                    )

                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .fillMaxHeight(0.65f)
                        .alpha(clearArtworkAlpha)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                          drawContent()

                          drawRect(
                            brush =
                              Brush.verticalGradient(
                                colorStops =
                                  arrayOf(
                                    0.00f to Color.Black,
                                    0.75f to Color.Black,
                                    0.92f to Color.Black.copy(alpha = 0.4f),
                                    1.00f to Color.Transparent,
                                  )
                              ),
                            blendMode = BlendMode.DstIn
                          )
                        }
                  ) {
                    AsyncImage(
                      model =
                        ImageRequest.Builder(context)
                          .data(thumbnailUrl)
                          .size(CoilSize.ORIGINAL)
                          .build(),
                      contentDescription = null,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize()
                    )

                    if (enableCanvas && canvasArtwork != null && showCanvas) {
                      BackgroundVideoView(
                        videoUrl = canvasArtwork?.animated ?: canvasArtwork?.videoUrl ?: "",
                        isPlaying = isPlaying,
                        modifier = Modifier.fillMaxSize()
                      )
                    }
                  }

                  Box(
                    modifier =
                      Modifier.fillMaxSize()
                        .background(
                          Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.05f), Color.Black.copy(alpha = 0.4f))
                          )
                        )
                  )
                }
              }
            }
          }
          PlayerBackgroundStyle.LIVE_MESH,
          PlayerBackgroundStyle.LIQUID_GLASS -> {
            val infiniteTransition = rememberInfiniteTransition(label = "liveMeshRotation")

            val anchorRotation by
              infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -360f,
                animationSpec =
                  infiniteRepeatable(
                    animation = tween(80000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                  ),
                label = "anchorRotation"
              )

            val fastRotation by
              infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec =
                  infiniteRepeatable(
                    animation = tween(40000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                  ),
                label = "fastRotation"
              )

            val slowRotation by
              infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec =
                  infiniteRepeatable(
                    animation = tween(60000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                  ),
                label = "slowRotation"
              )

            AnimatedContent(
              targetState = backgroundThumbnailUrl,
              transitionSpec = { fadeIn(tween(1500)).togetherWith(fadeOut(tween(1500))) },
              label = "liveMeshBackground"
            ) { thumbnailUrl ->
              if (thumbnailUrl != null) {
                Box(
                  modifier =
                    Modifier.fillMaxSize()
                      .graphicsLayer { alpha = backgroundAlphaProvider() }
                      .graphicsLayer {
                        scaleX = 1.7f
                        scaleY = 1.7f
                      }
                ) {
                  val matrix = remember {
                    val m = ColorMatrix()
                    m.setToSaturation(1.8f)
                    m
                  }
                  val colorFilter = ColorFilter.colorMatrix(matrix)

                  AsyncImage(
                    model =
                      ImageRequest.Builder(context)
                        .data(thumbnailUrl)
                        .size(128, 128)
                        .allowHardware(false)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier =
                      Modifier.fillMaxSize().blur(100.dp).graphicsLayer {
                        rotationZ = anchorRotation
                      }
                  )

                  AsyncImage(
                    model =
                      ImageRequest.Builder(context)
                        .data(thumbnailUrl)
                        .size(128, 128)
                        .allowHardware(false)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    alignment = Alignment.TopStart,
                    modifier =
                      Modifier.fillMaxSize().blur(120.dp).graphicsLayer {
                        rotationZ = fastRotation
                        alpha = 0.6f
                      }
                  )

                  AsyncImage(
                    model =
                      ImageRequest.Builder(context)
                        .data(thumbnailUrl)
                        .size(128, 128)
                        .allowHardware(false)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    alignment = Alignment.BottomEnd,
                    modifier =
                      Modifier.fillMaxSize().blur(120.dp).graphicsLayer {
                        rotationZ = slowRotation
                        alpha = 0.5f
                      }
                  )

                  Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                  Box(
                    modifier =
                      Modifier.fillMaxSize()
                        .background(
                          Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f))
                          )
                        )
                  )
                }
              }
            }
          }
          PlayerBackgroundStyle.DEFAULT -> {
            DynamicArtworkBackground(accentColor = playerAccentColor) {}
            if (backgroundThumbnailUrl != null) {
              AsyncImage(
                model =
                  ImageRequest.Builder(context)
                    .data(backgroundThumbnailUrl)
                    .size(140, 140)
                    .allowHardware(false)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.fillMaxSize()
                    .graphicsLayer { alpha = backgroundAlphaProvider() * 0.42f }
                    .blur(75.dp)
              )
            }
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color(0x66050608),
                      Color(0x99050608),
                      Color(0xDE050608)
                    )
                  )
                )
            )
          }
        }
      }
    },
    onDismiss = {
      playerConnection.service.clearAutomix()
      playerConnection.player.stop()
      playerConnection.player.clearMediaItems()
      playerConnection.service.clearPersistedQueueFiles()
    },
    collapsedContent = {
      MiniPlayer(
        positionState = positionState,
        durationState = durationState,
        onClick = { state.expandSoft() }
      )
    },
  ) {
    val controlsContent: @Composable ColumnScope.(MediaMetadata) -> Unit = { mediaMetadata ->
      val playPauseRoundness by
        animateDpAsState(
          targetValue = if (isPlaying) 24.dp else 36.dp,
          animationSpec = tween(durationMillis = 90, easing = LinearEasing),
          label = "playPauseRoundness",
        )

      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = PlayerHorizontalPadding),
      ) {
        AnimatedContent(targetState = showInlineLyrics, label = "ThumbnailAnimation") { showLyrics
          ->
          if (showLyrics) {
            Row {
              if (hidePlayerThumbnail) {
                Box(
                  modifier =
                    Modifier.size(56.dp)
                      .clip(RoundedCornerShape(ThumbnailCornerRadius))
                      .background(MaterialTheme.colorScheme.surfaceVariant),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    painter = painterResource(R.drawable.ic_launcher_nobg),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = textButtonColor.copy(alpha = 0.7f)
                  )
                }
              } else {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(56.dp).clip(RoundedCornerShape(ThumbnailCornerRadius)).clickable(
                      enabled = isFullScreen && enableLyricsThumbnailPlayPause
                    ) {
                      playerConnection.togglePlayPause()
                    }
                ) {
                  AsyncImage(
                    model = mediaMetadata.thumbnailUrl,
                    contentDescription = null,
                    contentScale = if (cropAlbumArt) ContentScale.Crop else ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                  )

                  if (isFullScreen && enableLyricsThumbnailPlayPause) {
                    Box(
                      modifier =
                        Modifier.fillMaxSize()
                          .background(Color.Black.copy(alpha = if (isPlaying) 0f else 0.4f))
                    )

                    androidx.compose.animation.AnimatedVisibility(
                      visible = !isPlaying,
                      enter = fadeIn(),
                      exit = fadeOut()
                    ) {
                      Icon(
                        painter =
                          painterResource(
                            if (playbackState == Player.STATE_ENDED) R.drawable.replay
                            else R.drawable.play
                          ),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                      )
                    }
                  }
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
            }
          } else {
            Spacer(modifier = Modifier.width(0.dp))
          }
        }
        Column(
          modifier =
            Modifier.weight(1f)
              .SwipeGesture(
                enabled = isFullScreen && swipeLyrics,
                onSwipeRight = { playerConnection.seekToPrevious() },
                onSwipeLeft = { playerConnection.seekToNext() }
              )
        ) {
          AnimatedContent(
            targetState = mediaMetadata.title,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "",
          ) { title ->
            Text(
              text = title,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              color = TextBackgroundColor,
              modifier =
                Modifier.basicMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp)
                  .combinedClickable(
                    enabled = true,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {
                      mediaMetadata.album?.let { album ->
                        navController.navigate("album/${album.id}")
                        state.collapseSoft()
                      }
                    },
                    onLongClick = {
                      val clip =
                        ClipData.newPlainText(context.getString(R.string.copied_title), title)
                      clipboardManager.setPrimaryClip(clip)
                      Toast.makeText(
                          context,
                          context.getString(R.string.copied_title),
                          Toast.LENGTH_SHORT
                        )
                        .show()
                    }
                  ),
            )
          }

          Spacer(Modifier.height(4.dp))

          if (isCasting && castDeviceName != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(vertical = 2.dp)
            ) {
              Icon(
                painter = painterResource(R.drawable.cast_connected),
                contentDescription = null,
                tint = TextBackgroundColor.copy(alpha = 0.7f),
                modifier = Modifier.size(14.dp)
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = "Casting to $castDeviceName",
                style = MaterialTheme.typography.labelMedium,
                color = TextBackgroundColor.copy(alpha = 0.7f)
              )
            }
            Spacer(Modifier.height(2.dp))
          }

          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (mediaMetadata.explicit) MIcon.Explicit(tint = TextBackgroundColor)

            if (mediaMetadata.artists.any { it.name.isNotBlank() }) {
              val annotatedString = buildAnnotatedString {
                mediaMetadata.artists.forEachIndexed { index, artist ->
                  val tag = "artist_${artist.id.orEmpty()}"
                  pushStringAnnotation(tag = tag, annotation = artist.id.orEmpty())
                  withStyle(SpanStyle(color = TextBackgroundColor, fontSize = 16.sp)) {
                    append(artist.name)
                  }
                  pop()
                  if (index != mediaMetadata.artists.lastIndex) append(", ")
                }
              }

              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .basicMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp)
                    .padding(end = 12.dp)
              ) {
                var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                var clickOffset by remember { mutableStateOf<Offset?>(null) }
                Text(
                  text = annotatedString,
                  style = MaterialTheme.typography.titleMedium.copy(color = TextBackgroundColor),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  onTextLayout = { layoutResult = it },
                  modifier =
                    Modifier.pointerInput(Unit) {
                        awaitPointerEventScope {
                          while (true) {
                            val event = awaitPointerEvent()
                            val tapPosition = event.changes.firstOrNull()?.position
                            if (tapPosition != null) {
                              clickOffset = tapPosition
                            }
                          }
                        }
                      }
                      .combinedClickable(
                        enabled = true,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {
                          val tapPosition = clickOffset
                          val layout = layoutResult
                          if (tapPosition != null && layout != null) {
                            val offset = layout.getOffsetForPosition(tapPosition)
                            annotatedString
                              .getStringAnnotations(offset, offset)
                              .firstOrNull()
                              ?.let { ann ->
                                val artistId = ann.item
                                if (artistId.isNotBlank()) {
                                  navController.navigate("artist/$artistId")
                                  state.collapseSoft()
                                }
                              }
                          }
                        },
                        onLongClick = {
                          val clip =
                            ClipData.newPlainText(
                              context.getString(R.string.copied_artist),
                              annotatedString
                            )
                          clipboardManager.setPrimaryClip(clip)
                          Toast.makeText(
                              context,
                              context.getString(R.string.copied_artist),
                              Toast.LENGTH_SHORT
                            )
                            .show()
                        }
                      )
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          // Favorite / Heart Button
          IconButton(
            onClick = playerConnection::toggleLike,
            modifier = Modifier.size(42.dp)
          ) {
            Icon(
              painter = painterResource(
                if (currentSong?.song?.liked == true) R.drawable.favorite
                else R.drawable.favorite_border
              ),
              contentDescription = "Favorite",
              tint = if (currentSong?.song?.liked == true) (gradientColors.firstOrNull() ?: TuneifyGlassTokens.VoltLime) else Color.White,
              modifier = Modifier.size(24.dp)
            )
          }

          // Dedicated Download Button next to Like Button
          IconButton(
            onClick = {
              if (download?.state == Download.STATE_COMPLETED || download?.state == Download.STATE_DOWNLOADING) {
                DownloadService.sendRemoveDownload(
                  context,
                  ExoDownloadService::class.java,
                  mediaMetadata.id,
                  false
                )
              } else {
                database.transaction { insert(mediaMetadata) }
                val downloadRequest = DownloadRequest.Builder(mediaMetadata.id, mediaMetadata.id.toUri())
                  .setCustomCacheKey(mediaMetadata.id)
                  .setData(mediaMetadata.title.toByteArray())
                  .build()
                DownloadService.sendAddDownload(
                  context,
                  ExoDownloadService::class.java,
                  downloadRequest,
                  false
                )
              }
            },
            modifier = Modifier.size(42.dp)
          ) {
            when (download?.state) {
              Download.STATE_COMPLETED -> {
                Icon(
                  painter = painterResource(R.drawable.offline),
                  contentDescription = "Downloaded",
                  tint = gradientColors.firstOrNull() ?: TuneifyGlassTokens.VoltLime,
                  modifier = Modifier.size(23.dp)
                )
              }
              Download.STATE_DOWNLOADING, Download.STATE_QUEUED -> {
                CircularProgressIndicator(
                  modifier = Modifier.size(19.dp),
                  strokeWidth = 2.dp,
                  color = gradientColors.firstOrNull() ?: TuneifyGlassTokens.VoltLime
                )
              }
              else -> {
                Icon(
                  painter = painterResource(R.drawable.download),
                  contentDescription = "Download",
                  tint = Color.White.copy(alpha = 0.85f),
                  modifier = Modifier.size(23.dp)
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      val dynamicAccent = gradientColors.firstOrNull() ?: TuneifyGlassTokens.VoltLime

      // 1. Audio-Reactive Dancing Waveform Visualizer
      AudioWaveformVisualizer(
        positionMs = sliderPosition ?: effectivePosition,
        durationMs = if (duration == C.TIME_UNSET) 0L else duration,
        isPlaying = effectiveIsPlaying,
        songId = mediaMetadata.id,
        onSeek = { seekTarget ->
          if (!isListenTogetherGuest) {
            if (isCasting) {
              castHandler?.seekTo(seekTarget)
              lastManualSeekTime = System.currentTimeMillis()
            } else {
              playerConnection.player.seekTo(seekTarget)
            }
            position = seekTarget
          }
        },
        accentColor = dynamicAccent
      )

      Spacer(Modifier.height(6.dp))

      // 2. Dedicated Player Slider directly below waveform, respecting user settings
      val totalDuration = if (duration == C.TIME_UNSET || duration <= 0) 1L else duration
      val currentProg = ((sliderPosition ?: effectivePosition).toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = PlayerHorizontalPadding)
      ) {
        when {
          squigglySlider -> {
            SquigglySlider(
              value = currentProg,
              onValueChange = { newProg ->
                sliderPosition = (newProg * totalDuration).toLong()
              },
              onValueChangeFinished = {
                sliderPosition?.let { seekTarget ->
                  if (!isListenTogetherGuest) {
                    if (isCasting) {
                      castHandler?.seekTo(seekTarget)
                      lastManualSeekTime = System.currentTimeMillis()
                    } else {
                      playerConnection.player.seekTo(seekTarget)
                    }
                    position = seekTarget
                  }
                }
                sliderPosition = null
              },
              colors = SliderDefaults.colors(
                activeTrackColor = dynamicAccent,
                thumbColor = dynamicAccent
              ),
              modifier = Modifier.fillMaxWidth()
            )
          }
          sliderStyle == SliderStyle.WAVY -> {
            WavySlider(
              value = currentProg,
              onValueChange = { newProg ->
                sliderPosition = (newProg * totalDuration).toLong()
              },
              onValueChangeFinished = {
                sliderPosition?.let { seekTarget ->
                  if (!isListenTogetherGuest) {
                    if (isCasting) {
                      castHandler?.seekTo(seekTarget)
                      lastManualSeekTime = System.currentTimeMillis()
                    } else {
                      playerConnection.player.seekTo(seekTarget)
                    }
                    position = seekTarget
                  }
                }
                sliderPosition = null
              },
              colors = SliderDefaults.colors(
                activeTrackColor = dynamicAccent,
                thumbColor = dynamicAccent
              ),
              modifier = Modifier.fillMaxWidth()
            )
          }
          else -> {
            Slider(
              value = currentProg,
              onValueChange = { newProg ->
                sliderPosition = (newProg * totalDuration).toLong()
              },
              onValueChangeFinished = {
                sliderPosition?.let { seekTarget ->
                  if (!isListenTogetherGuest) {
                    if (isCasting) {
                      castHandler?.seekTo(seekTarget)
                      lastManualSeekTime = System.currentTimeMillis()
                    } else {
                      playerConnection.player.seekTo(seekTarget)
                    }
                    position = seekTarget
                  }
                }
                sliderPosition = null
              },
              colors = SliderDefaults.colors(
                activeTrackColor = dynamicAccent,
                inactiveTrackColor = Color(0x35FFFFFF),
                thumbColor = dynamicAccent
              ),
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }

      // 3. Timestamps row directly underneath the slider
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = PlayerHorizontalPadding + 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        val displayPos = sliderPosition ?: effectivePosition
        Text(
          text = makeTimeString(displayPos.coerceAtLeast(0)),
          color = TuneifyGlassTokens.TextSecondary,
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium
        )
        Text(
          text = if (duration != C.TIME_UNSET && duration > 0) makeTimeString(duration) else "--:--",
          color = TuneifyGlassTokens.TextSecondary,
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium
        )
      }

      automixDebugOverlay()

      Spacer(Modifier.height(if (useNewPlayerDesign) 16.dp else 10.dp))

      AnimatedVisibility(
        visible = !isFullScreen,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit =
          shrinkVertically(shrinkTowards = Alignment.Top) +
            slideOutVertically(targetOffsetY = { it }) +
            fadeOut()
      ) {
        Column {
          if (useNewPlayerDesign) {
            val backInteractionSource = remember { MutableInteractionSource() }
              val nextInteractionSource = remember { MutableInteractionSource() }
              val playPauseInteractionSource = remember { MutableInteractionSource() }

              val isPlayPausePressed by playPauseInteractionSource.collectIsPressedAsState()
              val isBackPressed by backInteractionSource.collectIsPressedAsState()
              val isNextPressed by nextInteractionSource.collectIsPressedAsState()

              val playPauseScale by
                animateFloatAsState(
                  targetValue = if (isPlayPausePressed) 0.9f else 1f,
                  animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                  label = "playPauseScale"
                )

              val backButtonScale by
                animateFloatAsState(
                  targetValue = if (isBackPressed) 0.9f else 1f,
                  animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                  label = "backButtonScale"
                )

              val nextButtonScale by
                animateFloatAsState(
                  targetValue = if (isNextPressed) 0.9f else 1f,
                  animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                  label = "nextButtonScale"
                )

              val shuffleModeEnabledInside by playerConnection.shuffleModeEnabled.collectAsState()
              val accentYellow = TuneifyTokens.Lime
              val accentRed = TuneifyTokens.Lime
              val playPauseBg = TuneifyTokens.Lime
              val playPauseContent = TuneifyTokens.OnLime

              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
              ) {
                // Shuffle
                IconButton(
                  onClick = { playerConnection.player.shuffleModeEnabled = !shuffleModeEnabledInside },
                  enabled = !isListenTogetherGuest,
                  modifier = Modifier.size(44.dp)
                ) {
                  Icon(
                    painter = painterResource(R.drawable.shuffle),
                    contentDescription = "Shuffle",
                    tint = if (shuffleModeEnabledInside) accentRed else sideButtonContentColor.copy(alpha = 0.55f),
                    modifier = Modifier.size(24.dp)
                  )
                }

                // Previous
                FilledIconButton(
                  onClick = playerConnection::seekToPrevious,
                  enabled = canSkipPrevious && !isListenTogetherGuest,
                  shape = androidx.compose.foundation.shape.CircleShape,
                  interactionSource = backInteractionSource,
                  colors =
                    IconButtonDefaults.filledIconButtonColors(
                      containerColor = sideButtonContainerColor,
                      contentColor = sideButtonContentColor,
                    ),
                  modifier =
                    Modifier.size(56.dp)
                      .graphicsLayer {
                        scaleX = backButtonScale
                        scaleY = backButtonScale
                      }
                ) {
                  Icon(
                    painter = painterResource(R.drawable.skip_previous),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                  )
                }

                // Play / Pause (the one loud control on the screen)
                FilledIconButton(
                  onClick = {
                    if (isListenTogetherGuest) {
                      playerConnection.toggleMute()
                      return@FilledIconButton
                    }
                    if (isCasting) {
                      if (castIsPlaying) {
                        castHandler?.pause()
                      } else {
                        castHandler?.play()
                      }
                    } else if (playbackState == STATE_ENDED) {
                      playerConnection.player.seekTo(0, 0)
                      playerConnection.player.playWhenReady = true
                    } else {
                      playerConnection.togglePlayPause()
                    }
                  },
                  shape = androidx.compose.foundation.shape.CircleShape,
                  interactionSource = playPauseInteractionSource,
                  colors =
                    IconButtonDefaults.filledIconButtonColors(
                      containerColor = playPauseBg,
                      contentColor = playPauseContent,
                    ),
                  modifier =
                    Modifier.size(72.dp)
                      .shadow(
                        elevation = 12.dp,
                        shape = androidx.compose.foundation.shape.CircleShape,
                        clip = false,
                        ambientColor = TuneifyGlassTokens.VoltLime,
                        spotColor = TuneifyGlassTokens.VoltLime
                      )
                      .graphicsLayer {
                        scaleX = playPauseScale
                        scaleY = playPauseScale
                      }
                ) {
                  Icon(
                    painter =
                      painterResource(
                        if (isListenTogetherGuest) {
                          if (isMuted) R.drawable.volume_off else R.drawable.volume_up
                        } else {
                          if (effectiveIsPlaying) R.drawable.pause else R.drawable.play
                        }
                      ),
                    contentDescription =
                      if (isListenTogetherGuest) {
                        if (isMuted) stringResource(R.string.unmute)
                        else stringResource(R.string.mute)
                      } else {
                        if (effectiveIsPlaying) stringResource(R.string.pause)
                        else stringResource(R.string.play)
                      },
                    tint = playPauseContent,
                    modifier = Modifier.size(36.dp)
                  )
                }

                // Next
                FilledIconButton(
                  onClick = playerConnection::seekToNext,
                  enabled = canSkipNext && !isListenTogetherGuest,
                  shape = androidx.compose.foundation.shape.CircleShape,
                  interactionSource = nextInteractionSource,
                  colors =
                    IconButtonDefaults.filledIconButtonColors(
                      containerColor = sideButtonContainerColor,
                      contentColor = sideButtonContentColor,
                    ),
                  modifier =
                    Modifier.size(56.dp)
                      .graphicsLayer {
                        scaleX = nextButtonScale
                        scaleY = nextButtonScale
                      }
                ) {
                  Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                  )
                }

                // Repeat
                IconButton(
                  onClick = { playerConnection.player.toggleRepeatMode() },
                  enabled = !isListenTogetherGuest,
                  modifier = Modifier.size(44.dp)
                ) {
                  Icon(
                    painter = painterResource(
                      when (repeatMode) {
                        androidx.media3.common.Player.REPEAT_MODE_ONE -> R.drawable.repeat_one
                        else -> R.drawable.repeat
                      }
                    ),
                    contentDescription = "Repeat",
                    tint = if (repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) accentRed else sideButtonContentColor.copy(alpha = 0.55f),
                    modifier = Modifier.size(24.dp)
                  )
                }
              }

              Spacer(Modifier.height(18.dp))

              // 3 Bottom Action Glass Shortcuts: Lyrics, Queue, Equalizer
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                // 1. Lyrics
                GlassPill(
                  text = "Lyrics",
                  selected = showInlineLyrics,
                  onClick = { showInlineLyrics = !showInlineLyrics },
                  icon = {
                    Icon(
                      painter = painterResource(R.drawable.lyrics),
                      contentDescription = "Lyrics",
                      modifier = Modifier.size(16.dp)
                    )
                  },
                  accentColor = dynamicAccent,
                  modifier = Modifier.weight(1f)
                )

                // 2. Queue
                GlassPill(
                  text = "Queue",
                  selected = queueSheetState.isExpanded,
                  onClick = { queueSheetState.expandSoft() },
                  icon = {
                    Icon(
                      painter = painterResource(R.drawable.queue_music),
                      contentDescription = "Queue",
                      modifier = Modifier.size(16.dp)
                    )
                  },
                  accentColor = dynamicAccent,
                  modifier = Modifier.weight(1f)
                )

                // 3. Equalizer
                GlassPill(
                  text = "Equalizer",
                  selected = false,
                  onClick = { navController.navigate("equalizer") },
                  icon = {
                    Icon(
                      painter = painterResource(R.drawable.equalizer),
                      contentDescription = "Equalizer",
                      modifier = Modifier.size(16.dp)
                    )
                  },
                  accentColor = dynamicAccent,
                  modifier = Modifier.weight(1f)
                )
              }
          } else {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth().padding(horizontal = PlayerHorizontalPadding),
            ) {
              Box(modifier = Modifier.weight(1f)) {
                ResizableIconButton(
                  icon = R.drawable.apple_skip_previous,
                  enabled = canSkipPrevious && !isListenTogetherGuest,
                  color = TextBackgroundColor,
                  modifier =
                    Modifier.size(48.dp)
                      .align(Alignment.Center)
                      .alpha(if (isListenTogetherGuest) 0.5f else 1f),
                  onClick = playerConnection::seekToPrevious,
                )
              }

              Spacer(Modifier.width(8.dp))

              Box(
                modifier =
                  Modifier.size(100.dp).clip(RoundedCornerShape(playPauseRoundness)).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                  ) {
                    if (isListenTogetherGuest) {
                      playerConnection.toggleMute()
                      return@clickable
                    }
                    if (isCasting) {
                      if (castIsPlaying) {
                        castHandler?.pause()
                      } else {
                        castHandler?.play()
                      }
                    } else if (playbackState == STATE_ENDED) {
                      playerConnection.player.seekTo(0, 0)
                      playerConnection.player.playWhenReady = true
                    } else {
                      playerConnection.player.togglePlayPause()
                    }
                  },
              ) {
                Image(
                  painter =
                    painterResource(
                      if (isListenTogetherGuest) {
                        if (isMuted) R.drawable.volume_off else R.drawable.volume_up
                      } else if (playbackState == STATE_ENDED) {
                        R.drawable.replay
                      } else if (effectiveIsPlaying) {
                        R.drawable.pause_applemusic
                      } else {
                        R.drawable.play_applemusic
                      },
                    ),
                  contentDescription = null,
                  colorFilter = ColorFilter.tint(TextBackgroundColor),
                  modifier = Modifier.align(Alignment.Center).size(72.dp),
                )
              }

              Spacer(Modifier.width(8.dp))

              Box(modifier = Modifier.weight(1f)) {
                ResizableIconButton(
                  icon = R.drawable.apple_skip_next,
                  enabled = canSkipNext && !isListenTogetherGuest,
                  color = TextBackgroundColor,
                  modifier =
                    Modifier.size(48.dp)
                      .align(Alignment.Center)
                      .alpha(if (isListenTogetherGuest) 0.5f else 1f),
                  onClick = playerConnection::seekToNext,
                )
              }
            }

            if (!hidePlayerSlider) {
              Spacer(modifier = Modifier.height(8.dp))

              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = PlayerHorizontalPadding)
              ) {
                val volumeInteractionSource = remember { MutableInteractionSource() }
                val isVolumeDragged by volumeInteractionSource.collectIsDraggedAsState()
                val isVolumePressed by volumeInteractionSource.collectIsPressedAsState()
                val isVolumeActive = isVolumeDragged || isVolumePressed

                var dragVolume by remember { mutableFloatStateOf(systemVolume) }

                val scope = rememberCoroutineScope()

                LaunchedEffect(systemVolume) { if (!isVolumeActive) dragVolume = systemVolume }

                val animatedSystemVolume by
                  animateFloatAsState(
                    targetValue = systemVolume,
                    animationSpec = tween(150, easing = LinearOutSlowInEasing),
                    label = "animatedSystemVolume"
                  )

                val volume =
                  if (isCasting) castVolume
                  else {
                    if (isVolumeActive) dragVolume else animatedSystemVolume
                  }

                val volumeTrackHeight by
                  animateDpAsState(
                    targetValue = if (isVolumeActive) 16.dp else 10.dp,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
                    label = "volumeTrackHeight"
                  )

                val volumeIconScale by
                  animateFloatAsState(
                    targetValue = if (isVolumeActive) 1.15f else 1f,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
                    label = "volumeIconScale"
                  )

                Icon(
                  painter = painterResource(R.drawable.volume_mute),
                  contentDescription = null,
                  tint = textButtonColor,
                  modifier =
                    Modifier.size(20.dp)
                      .graphicsLayer(scaleX = volumeIconScale, scaleY = volumeIconScale)
                )

                Spacer(Modifier.width(12.dp))

                Slider(
                  value = volume,
                  onValueChange = { newVolume ->
                    dragVolume = newVolume
                    if (isCasting) {
                      castHandler?.setVolume(newVolume)
                    } else {
                      scope.launch(Dispatchers.Default) {
                        val newStep = (newVolume * maxSystemVolume).roundToInt()
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newStep, 0)
                      }
                    }
                  },
                  modifier = Modifier.weight(1f),
                  interactionSource = volumeInteractionSource,
                  thumb = {},
                  track = { sliderState ->
                    PlayerSliderTrack(
                      sliderState = sliderState,
                      colors =
                        SliderDefaults.colors(
                          activeTrackColor = textButtonColor.copy(alpha = 0.7f),
                          inactiveTrackColor = textButtonColor.copy(alpha = 0.15f)
                        ),
                      trackHeight = volumeTrackHeight
                    )
                  }
                )

                Spacer(Modifier.width(12.dp))

                Icon(
                  painter = painterResource(R.drawable.volume_up),
                  contentDescription = null,
                  tint = textButtonColor,
                  modifier =
                    Modifier.size(20.dp)
                      .graphicsLayer(scaleX = volumeIconScale, scaleY = volumeIconScale)
                )
              }
            }

            val displayBluetoothName =
              remember(bluetoothDeviceName) {
                if (bluetoothDeviceName != null) bluetoothDeviceName else bluetoothDeviceName
              }

            var lastNonNullName by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(bluetoothDeviceName) {
              if (bluetoothDeviceName != null) lastNonNullName = bluetoothDeviceName
            }

            AnimatedVisibility(
              visible = !useNewPlayerDesign && bluetoothDeviceName != null,
              enter = fadeIn(tween(400)) + expandVertically(tween(400)),
              exit = fadeOut(tween(400)) + shrinkVertically(tween(400)),
              label = "BluetoothInfoVisibility"
            ) {
              val nameToShow = bluetoothDeviceName ?: lastNonNullName
              Column {
                Spacer(Modifier.height(8.dp))
                Row(
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Icon(
                    painter =
                      painterResource(
                        when {
                          isSpeaker(nameToShow) -> R.drawable.speaker_applemusic
                          isBuds(nameToShow) -> R.drawable.apple_airpods
                          else -> R.drawable.apple_headset
                        }
                      ),
                    contentDescription = null,
                    tint = textButtonColor.copy(alpha = 0.7f),
                    modifier =
                      Modifier.size(
                        when {
                          isSpeaker(nameToShow) -> 18.dp
                          isBuds(nameToShow) -> 20.dp
                          else -> 16.dp
                        }
                      )
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = nameToShow ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = textButtonColor.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }
          }
        }
      }
    }

    when (LocalConfiguration.current.orientation) {
      Configuration.ORIENTATION_LANDSCAPE -> {

        val density = LocalDensity.current
        val verticalPadding =
          max(WindowInsets.systemBars.getTop(density), WindowInsets.systemBars.getBottom(density))
        val verticalPaddingDp = with(density) { verticalPadding.toDp() }
        val verticalWindowInsets =
          WindowInsets(
            left = 0.dp,
            top = verticalPaddingDp,
            right = 0.dp,
            bottom = verticalPaddingDp
          )

        Row(
          modifier =
            Modifier.windowInsetsPadding(
                WindowInsets.systemBars.only(WindowInsetsSides.Horizontal).add(verticalWindowInsets)
              )
              .padding(bottom = 24.dp)
              .fillMaxSize()
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f).nestedScroll(state.preUpPostDownNestedScrollConnection)
          ) {
            val currentSliderPosition by rememberUpdatedState(sliderPosition)
            val sliderPositionProvider = remember { { currentSliderPosition } }
            val isExpandedProvider = remember(state) { { state.isExpanded } }
            AnimatedContent(
              targetState = showInlineLyrics,
              label = "Lyrics",
              transitionSpec = { fadeIn() togetherWith fadeOut() }
            ) { showLyrics ->
              if (showLyrics) {
                InlineLyricsView(
                  mediaMetadata = mediaMetadata,
                  showLyrics = showLyrics,
                  positionProvider = { effectivePosition },
                )
              } else {
                Thumbnail(
                  sliderPositionProvider = sliderPositionProvider,
                  modifier = Modifier.animateContentSize(),
                  isPlayerExpanded = isExpandedProvider,
                  isLandscape = true,
                  isListenTogetherGuest = isListenTogetherGuest
                )
              }
            }
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
              Modifier.weight(if (showInlineLyrics) 0.65f else 1f, false)
                .animateContentSize()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top))
          ) {
            Spacer(Modifier.weight(1f))

            if (showLyricsOnPlayer && !showInlineLyrics) {
              PlayerSyncedLyricsView(
                mediaMetadata = mediaMetadata,
                positionProvider = { effectivePosition },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
              )
            }

            mediaMetadata?.let { controlsContent(it) }

            Spacer(Modifier.weight(1f))
          }
        }
      }
      else -> {
        val bottomPadding by
          animateDpAsState(
            targetValue = if (isFullScreen) 0.dp else queueSheetState.collapsedBound,
            label = "bottomPadding"
          )
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier =
            Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
              .padding(bottom = bottomPadding)
              .pointerInput(state) {
                var dragAccumulated = 0f
                detectVerticalDragGestures(
                  onDragStart = { dragAccumulated = 0f },
                  onVerticalDrag = { change, dragAmount ->
                    if (dragAmount > 0f || dragAccumulated > 0f) {
                      change.consume()
                      dragAccumulated += dragAmount
                      state.dispatchRawDelta(dragAmount)
                    }
                  },
                  onDragEnd = {
                    if (dragAccumulated > 110f) {
                      state.collapseSoft()
                    } else {
                      state.performFling(0f, null)
                    }
                    dragAccumulated = 0f
                  },
                  onDragCancel = {
                    state.expandSoft()
                    dragAccumulated = 0f
                  }
                )
              }
              .animateContentSize(),
        ) {
          // Top bar: Collapse (left), Centered Video | Flow segmented glass switcher, Cast (right)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp)
              .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = { state.collapseSoft() },
              modifier = Modifier.size(40.dp)
            ) {
              Icon(
                painter = painterResource(R.drawable.expand_more),
                contentDescription = "Collapse",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
              )
            }

            // Centered Charcoal Liquid Glass segmented Video / Flow switcher
            Row(
              modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xCC161619))
                .border(1.dp, Color(0x22FFFFFF), CircleShape)
                .padding(3.dp),
              horizontalArrangement = Arrangement.spacedBy(2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              val isVideoActive = showVideoMode
              val hasResolvedVideo = !resolvedVideoId.isNullOrBlank()
              Row(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(if (isVideoActive) Color.White else Color.Transparent)
                  .graphicsLayer {
                    alpha = if (hasResolvedVideo || isVideoActive || isResolvingVideoId) 1f else 0.55f
                  }
                  .clickable {
                    if (!showVideoMode) {
                      when {
                        isResolvingVideoId -> {
                          Toast.makeText(
                            context,
                            "Checking for music video...",
                            Toast.LENGTH_SHORT
                          ).show()
                        }
                        !hasResolvedVideo -> {
                          Toast.makeText(
                            context,
                            "No video available for this song",
                            Toast.LENGTH_SHORT
                          ).show()
                        }
                        else -> {
                          videoStartPositionMs = playerConnection.player.currentPosition.coerceAtLeast(0L)
                          lastVideoPositionMs = videoStartPositionMs
                          showVideoMode = true
                        }
                      }
                    } else {
                      if (lastVideoPositionMs > 0L) {
                        playerConnection.player.seekTo(lastVideoPositionMs)
                      }
                      showVideoMode = false
                    }
                  }
                  .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  painter = painterResource(R.drawable.play),
                  contentDescription = "Video",
                  tint = if (isVideoActive) Color.Black else Color(0xFFD1D1D6),
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = "Video",
                  color = if (isVideoActive) Color.Black else Color(0xFFD1D1D6),
                  fontSize = 12.sp,
                  fontWeight = if (isVideoActive) FontWeight.SemiBold else FontWeight.Medium
                )
              }

              val isFlowActive = showFlowOverlay
              Row(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(if (isFlowActive) Color.White else Color.Transparent)
                  .clickable { showFlowOverlay = true }
                  .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  painter = painterResource(R.drawable.graphic_eq),
                  contentDescription = "Flow",
                  tint = if (isFlowActive) Color.Black else Color(0xFFD1D1D6),
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = "Flow",
                  color = if (isFlowActive) Color.Black else Color(0xFFD1D1D6),
                  fontSize = 12.sp,
                  fontWeight = if (isFlowActive) FontWeight.SemiBold else FontWeight.Medium
                )
              }
            }

            IconButton(
              onClick = {
                // Cast handler
              },
              modifier = Modifier.size(40.dp)
            ) {
              Icon(
                painter = painterResource(if (isCasting) R.drawable.cast_connected else R.drawable.cast),
                contentDescription = "Cast",
                tint = if (isCasting) Color.White else Color(0xFFD1D1D6),
                modifier = Modifier.size(22.dp)
              )
            }
          }

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .clipToBounds()
              .padding(horizontal = if (showInlineLyrics) 8.dp else 12.dp, vertical = 4.dp),
          ) {
            val currentSliderPosition by rememberUpdatedState(sliderPosition)
            val sliderPositionProvider = remember { { currentSliderPosition } }
            val isExpandedProvider = remember(state) { { state.isExpanded } }
            val swipeThumbnailEnabled by rememberPreference(
              echo.music.iad1tya.constants.SwipeThumbnailKey,
              defaultValue = false
            )

            if (showVideoMode && mediaMetadata != null && !resolvedVideoId.isNullOrBlank()) {
              val targetVideoId = resolvedVideoId!!
              var videoCandidates by remember(mediaMetadata!!.id, targetVideoId) {
                mutableStateOf<List<VideoStreamCandidate>>(emptyList())
              }
              var candidateIndex by remember(mediaMetadata!!.id, targetVideoId) { mutableStateOf(0) }
              var videoLoading by remember(mediaMetadata!!.id, targetVideoId) { mutableStateOf(true) }
              var videoError by remember(mediaMetadata!!.id, targetVideoId) { mutableStateOf(false) }

              LaunchedEffect(mediaMetadata!!.id, targetVideoId) {
                videoCandidates = emptyList()
                candidateIndex = 0
                videoLoading = true
                videoError = false
                val collected = withContext(Dispatchers.IO) {
                  val meta = mediaMetadata ?: return@withContext emptyList()
                  val candidateIds = buildList {
                    add(targetVideoId)
                    if (meta.id != targetVideoId && meta.isVideoSong) {
                      add(meta.id)
                    }
                  }.toMutableList()

                  val clients = listOf(
                    YouTubeClient.VISIONOS,
                    YouTubeClient.TVHTML5,
                    YouTubeClient.ANDROID_VR_1_65_10,
                    YouTubeClient.ANDROID_VR_1_43_32,
                    YouTubeClient.IPADOS,
                    YouTubeClient.IOS,
                    YouTubeClient.WEB_REMIX
                  )
                  val results = mutableListOf<VideoStreamCandidate>()
                  val seenUrls = mutableSetOf<String>()

                  fun addCandidate(url: String?, mimeType: String, headers: Map<String, String>) {
                    if (!url.isNullOrBlank() && seenUrls.add(url)) {
                      results.add(VideoStreamCandidate(url = url, mimeType = mimeType, headers = headers))
                    }
                  }

                  fun headersForClient(client: YouTubeClient, url: String): Map<String, String> {
                    val base = LinkedHashMap<String, String>()
                    base["User-Agent"] = client.userAgent.ifBlank { YouTubeClient.USER_AGENT_WEB }
                    val isWebClient =
                      client.clientName.startsWith("WEB", ignoreCase = true) ||
                        client.clientName.startsWith("MWEB", ignoreCase = true) ||
                        url.contains("c=WEB", ignoreCase = true)
                    if (isWebClient) {
                      base["Origin"] = YouTubeClient.ORIGIN_YOUTUBE_MUSIC
                      base["Referer"] = YouTubeClient.REFERER_YOUTUBE_MUSIC
                    } else if (client.clientName.startsWith("TV", ignoreCase = true)) {
                      base["Origin"] = "https://www.youtube.com"
                      base["Referer"] = "https://www.youtube.com/tv"
                    }
                    return base
                  }

                  suspend fun collectForVideoId(targetId: String) {
                    for (client in clients) {
                      val res = try {
                        YouTube.player(targetId, client = client).getOrNull()
                      } catch (_: Exception) {
                        null
                      } ?: continue
                      val streamingData = res.streamingData ?: continue
                      val formats = streamingData.formats.orEmpty()
                      val adaptiveFormats = streamingData.adaptiveFormats.orEmpty()

                      // 1. Progressive muxed MP4 formats (widest codec compatibility)
                      formats
                        .filter { (it.width ?: 0) > 0 && it.mimeType.startsWith("video/mp4") }
                        .sortedByDescending { (it.height ?: 0).coerceAtMost(720) }
                        .take(2)
                        .forEach { fmt ->
                          val url = fmt.url?.takeIf { it.isNotBlank() }
                            ?: try {
                              com.music.innertube.NewPipeExtractor.getStreamUrl(fmt, targetId)
                            } catch (_: Exception) {
                              null
                            }
                          if (!url.isNullOrBlank()) {
                            addCandidate(url, MimeTypes.VIDEO_MP4, headersForClient(client, url))
                          }
                        }

                      // 2. Adaptive video-only H.264 MP4 up to 720p (BackgroundVideoView is muted)
                      adaptiveFormats
                        .filter {
                          (it.width ?: 0) > 0 &&
                            it.mimeType.startsWith("video/mp4") &&
                            it.mimeType.contains("avc1", ignoreCase = true)
                        }
                        .sortedByDescending { (it.height ?: 0).coerceAtMost(720) }
                        .take(2)
                        .forEach { fmt ->
                          val url = fmt.url?.takeIf { it.isNotBlank() }
                            ?: try {
                              com.music.innertube.NewPipeExtractor.getStreamUrl(fmt, targetId)
                            } catch (_: Exception) {
                              null
                            }
                          if (!url.isNullOrBlank()) {
                            addCandidate(url, MimeTypes.VIDEO_MP4, headersForClient(client, url))
                          }
                        }

                      // 3. Adaptive WebM / VP9 fallback up to 720p
                      if (results.isEmpty()) {
                        adaptiveFormats
                          .filter {
                            (it.width ?: 0) > 0 && it.mimeType.startsWith("video/webm")
                          }
                          .sortedByDescending { (it.height ?: 0).coerceAtMost(720) }
                          .take(2)
                          .forEach { fmt ->
                            val url = fmt.url?.takeIf { it.isNotBlank() }
                              ?: try {
                                com.music.innertube.NewPipeExtractor.getStreamUrl(fmt, targetId)
                              } catch (_: Exception) {
                                null
                              }
                            if (!url.isNullOrBlank()) {
                              addCandidate(url, MimeTypes.VIDEO_WEBM, headersForClient(client, url))
                            }
                          }
                      }

                      if (results.size >= 4) break
                    }

                    // 4. Final fallback: NewPipeExtractor muxed MP4 itags (22 = 720p, 18 = 360p)
                    if (results.isEmpty()) {
                      val npStreams = try {
                        com.music.innertube.NewPipeExtractor.newPipePlayer(targetId)
                      } catch (_: Exception) {
                        emptyList()
                      }
                      val webHeaders = mapOf("User-Agent" to YouTubeClient.USER_AGENT_WEB)
                      addCandidate(
                        npStreams.firstOrNull { it.first == 22 }?.second,
                        MimeTypes.VIDEO_MP4,
                        webHeaders
                      )
                      addCandidate(
                        npStreams.firstOrNull { it.first == 18 }?.second,
                        MimeTypes.VIDEO_MP4,
                        webHeaders
                      )
                    }
                  }

                  for (targetId in candidateIds) {
                    collectForVideoId(targetId)
                    if (results.isNotEmpty()) break
                  }

                  // If the initial counterpart/search ID had no playable streams, try searching official MV
                  if (results.isEmpty() && meta.title.isNotBlank()) {
                    val altId = PodcastVideoProvider.findOfficialMusicVideoId(
                      meta.title,
                      meta.artists.firstOrNull()?.name.orEmpty()
                    )
                    if (!altId.isNullOrBlank() && altId !in candidateIds) {
                      collectForVideoId(altId)
                    }
                  }

                  results
                }

                videoCandidates = collected
                videoLoading = false
                if (collected.isEmpty()) {
                  videoError = true
                }
              }

              LaunchedEffect(videoError) {
                if (videoError) {
                  Toast.makeText(
                    context,
                    "No video available for this song",
                    Toast.LENGTH_SHORT
                  ).show()
                  showVideoMode = false
                }
              }

              val activeCandidate = videoCandidates.getOrNull(candidateIndex)

              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .aspectRatio(16f / 9f)
                  .clip(RoundedCornerShape(16.dp))
                  .background(Color(0xFF050506))
                  .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                      listOf(Color(0x28FFFFFF), Color(0x0DFFFFFF))
                    ),
                    shape = RoundedCornerShape(16.dp)
                  ),
                contentAlignment = Alignment.Center
              ) {
                if (activeCandidate != null && !videoError) {
                  androidx.compose.runtime.key(activeCandidate.url) {
                    BackgroundVideoView(
                      videoUrl = activeCandidate.url,
                      mimeType = activeCandidate.mimeType,
                      headers = activeCandidate.headers,
                      isPlaying = effectiveIsPlaying,
                      initialPositionMs = videoStartPositionMs,
                      audioPositionProvider = { playerConnection.player.currentPosition.coerceAtLeast(0L) },
                      onPositionChanged = { lastVideoPositionMs = it },
                      onError = {
                        if (candidateIndex + 1 < videoCandidates.size) {
                          candidateIndex += 1
                        } else {
                          videoError = true
                        }
                      },
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                } else if (videoError || !videoLoading) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Icon(
                      painter = painterResource(R.drawable.slow_motion_video),
                      contentDescription = null,
                      tint = Color(0xFF8E8E93),
                      modifier = Modifier.size(28.dp)
                    )
                    Text(
                      text = "No video available for this song",
                      color = Color(0xFF8E8E93),
                      fontSize = 13.sp
                    )
                  }
                } else {
                  CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(26.dp)
                  )
                }
              }
            } else {
              AnimatedContent(
                targetState = showInlineLyrics,
                contentAlignment = Alignment.Center,
                label = "Lyrics",
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(260)) },
                modifier = Modifier.fillMaxSize().clipToBounds()
              ) { showLyrics ->
                if (showLyrics) {
                  InlineLyricsView(
                    mediaMetadata = mediaMetadata,
                    showLyrics = showLyrics,
                    positionProvider = { effectivePosition },
                    modifier = Modifier
                      .fillMaxSize()
                      .clipToBounds()
                      .pointerInput(Unit) {
                        awaitPointerEventScope {
                          while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull() ?: continue
                            val deltaX = change.position.x - change.previousPosition.x
                            val deltaY = change.position.y - change.previousPosition.y
                            if (deltaX > 24f && deltaX > kotlin.math.abs(deltaY) * 1.4f) {
                              change.consume()
                              showInlineLyrics = false
                            }
                          }
                        }
                      }
                  )
                } else {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().clipToBounds()
                  ) {
                    OrganicArtworkContainer(
                      thumbnailUrl = mediaMetadata?.thumbnailUrl,
                      isPlaying = effectiveIsPlaying,
                      accentColor = playerAccentColor,
                      onSwipeLeft = {
                        if (swipeThumbnailEnabled) playerConnection.seekToNext()
                        else showInlineLyrics = true
                      },
                      onSwipeRight = {
                        if (swipeThumbnailEnabled) playerConnection.seekToPrevious()
                        else showInlineLyrics = true
                      },
                      modifier = Modifier
                        .fillMaxHeight(0.98f)
                        .aspectRatio(1f, matchHeightConstraintsFirst = true)
                        .nestedScroll(state.preUpPostDownNestedScrollConnection)
                    )
                    mediaMetadata?.let { meta ->
                      BestPartPill(
                        songId = meta.id,
                        durationMs =
                          maxOf(playerConnection.player.duration, meta.duration * 1000L)
                            .coerceAtLeast(0L),
                        isLocal = meta.id.startsWith("content://") || meta.id.startsWith("file://"),
                        enabled = showBestPart,
                        positionProvider = { effectivePosition },
                        onSeek = { targetMs ->
                          playerConnection.player.seekTo(targetMs)
                          if (!playerConnection.player.isPlaying) {
                            playerConnection.player.play()
                          }
                        },
                        modifier = Modifier
                          .align(Alignment.BottomStart)
                          .padding(start = 14.dp, bottom = 14.dp)
                      )
                    }
                  }
                }
              }
            }
          }

          if (showLyricsOnPlayer && !showInlineLyrics) {
            PlayerSyncedLyricsView(
              mediaMetadata = mediaMetadata,
              positionProvider = { effectivePosition },
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
            )
          }

          mediaMetadata?.let { controlsContent(it) }

          Spacer(Modifier.height(if (useNewPlayerDesign) 30.dp else 8.dp))
        }
      }
    }

    AnimatedVisibility(
      visible = !isFullScreen,
      enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
      exit =
        shrinkVertically(shrinkTowards = Alignment.Top) +
          slideOutVertically(targetOffsetY = { it }) +
          fadeOut()
    ) {
      Queue(
        state = queueSheetState,
        playerBottomSheetState = state,
        navController = navController,
        background =
          if (useBlackBackground) {
            Color.Black
          } else {
            MaterialTheme.colorScheme.surface
          },
        onBackgroundColor = onBackgroundColor,
        TextBackgroundColor = TextBackgroundColor,
        textButtonColor = textButtonColor,
        iconButtonColor = iconButtonColor,
        pureBlack = pureBlack,
        showInlineLyrics = showInlineLyrics,
        playerBackground = playerBackground,
        onToggleLyrics = { showInlineLyrics = !showInlineLyrics },
      )
    }

    if (showFlowOverlay && mediaMetadata != null) {
      FlowShortsModal(
        initialSong = mediaMetadata!!,
        accentColor = playerAccentColor,
        onDismiss = { showFlowOverlay = false },
        onPlaySong = { songItem ->
          playerConnection.playQueue(
            YouTubeQueue(
              endpoint = songItem.endpoint ?: WatchEndpoint(videoId = songItem.id),
              preloadItem = songItem.toMediaMetadata()
            )
          )
        }
      )
    }
  }
}

@Composable
private fun FlowShortsModal(
  initialSong: MediaMetadata,
  accentColor: Color,
  onDismiss: () -> Unit,
  onPlaySong: (SongItem) -> Unit
) {
  val playerConnection = LocalPlayerConnection.current
  val isPlaying by playerConnection?.isPlaying?.collectAsState() ?: remember { mutableStateOf(false) }

  // Lock seed song ID so swiping down to the next track NEVER resets the Flow queue or pagerState!
  val seedSongId = remember { initialSong.id }
  var flowSongs by remember {
    mutableStateOf(
      listOf(
        SongItem(
          id = initialSong.id,
          title = initialSong.title,
          artists = initialSong.artists.map { com.music.innertube.models.Artist(it.name, it.id) },
          album = initialSong.album?.let { com.music.innertube.models.Album(it.title, it.id) },
          duration = initialSong.duration,
          thumbnail = initialSong.thumbnailUrl ?: "",
          endpoint = WatchEndpoint(videoId = initialSong.id)
        )
      )
    )
  }

  val pagerState = rememberPagerState(pageCount = { flowSongs.size })

  LaunchedEffect(seedSongId) {
    withContext(Dispatchers.IO) {
      val nextResult = YouTube.next(WatchEndpoint(videoId = seedSongId)).getOrNull()
      val related = nextResult?.items?.filter { it.id != seedSongId }.orEmpty()
      if (related.isNotEmpty()) {
        flowSongs = (flowSongs + related).distinctBy { it.id }
      }
    }
  }

  LaunchedEffect(pagerState.currentPage) {
    val target = flowSongs.getOrNull(pagerState.currentPage)
    if (target != null && target.id != playerConnection?.mediaMetadata?.value?.id) {
      onPlaySong(target)
    }
    // Infinite scroll: prefetch more related songs when approaching the end of Flow
    if (target != null && flowSongs.size - pagerState.currentPage <= 3) {
      withContext(Dispatchers.IO) {
        val more = YouTube.next(WatchEndpoint(videoId = target.id)).getOrNull()?.items.orEmpty()
        if (more.isNotEmpty()) {
          flowSongs = (flowSongs + more).distinctBy { it.id }
        }
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF050608))
  ) {
    VerticalPager(
      state = pagerState,
      modifier = Modifier.fillMaxSize()
    ) { page ->
      val song = flowSongs[page]
      Box(modifier = Modifier.fillMaxSize()) {
        DynamicArtworkBackground(accentColor = accentColor) {}

        if (song.thumbnail.isNotBlank()) {
          AsyncImage(
            model = song.thumbnail,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxSize()
              .alpha(0.55f)
              .blur(18.dp)
          )
        }

        // Centered crisp Shorts artwork card
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(Color(0x66050608), Color.Transparent, Color(0xCC050608))
              )
            ),
          contentAlignment = Alignment.Center
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 28.dp)
          ) {
            AsyncImage(
              model = song.thumbnail,
              contentDescription = song.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(280.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(26.dp))
                .clickable { playerConnection?.togglePlayPause() }
            )

            Spacer(Modifier.height(22.dp))

            Text(
              text = song.title,
              color = Color.White,
              fontSize = 22.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
              text = song.artists.joinToString(", ") { it.name },
              color = Color.White.copy(alpha = 0.78f),
              fontSize = 15.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Row(
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              FilledIconButton(
                onClick = { playerConnection?.togglePlayPause() },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = accentColor),
                modifier = Modifier.size(54.dp)
              ) {
                Icon(
                  painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                  contentDescription = null,
                  tint = Color(0xFF070A08),
                  modifier = Modifier.size(26.dp)
                )
              }
            }

            Spacer(Modifier.height(22.dp))

            Text(
              text = "Swipe up for next track in Flow",
              color = Color.White.copy(alpha = 0.55f),
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }
    }

    // Top Flow header + close button
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      GlassPill(
        text = "Tuneify Flow",
        selected = true,
        onClick = {},
        accentColor = accentColor,
        modifier = Modifier.height(34.dp)
      )

      IconButton(
        onClick = onDismiss,
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(Color(0x55000000))
      ) {
        Icon(
          painter = painterResource(R.drawable.close),
          contentDescription = "Close Flow",
          tint = Color.White
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InlineLyricsView(
  mediaMetadata: MediaMetadata?,
  showLyrics: Boolean,
  modifier: Modifier = Modifier,
  positionProvider: () -> Long
) {
  val playerConnection = LocalPlayerConnection.current ?: return
  val currentLyrics by playerConnection.currentLyrics.collectAsState(initial = null)
  val lyrics = remember(currentLyrics) { currentLyrics?.lyrics?.trim() }
  val context = LocalContext.current
  val database = LocalDatabase.current
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(mediaMetadata?.id, currentLyrics) {
    if (mediaMetadata != null && currentLyrics == null) {
      delay(500)
      coroutineScope.launch(Dispatchers.IO) {
        try {
          val existing = database.lyrics(mediaMetadata.id).firstOrNull()
          if (existing != null) return@launch
          val entryPoint =
            EntryPointAccessors.fromApplication(
              context.applicationContext,
              echo.music.iad1tya.di.LyricsHelperEntryPoint::class.java
            )
          val lyricsHelper = entryPoint.lyricsHelper()
          val fetchedLyricsWithProvider = lyricsHelper.getLyrics(mediaMetadata)
          val fetchedLyrics = fetchedLyricsWithProvider.lyrics
          if (!fetchedLyrics.isNullOrBlank()) {
            database.query {
              upsert(
                LyricsEntity(
                  mediaMetadata.id,
                  fetchedLyrics,
                  fetchedLyricsWithProvider.providerName
                )
              )
            }
          }
        } catch (e: Exception) {}
      }
    }
  }

  Box(
    modifier = modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
    contentAlignment = Alignment.Center
  ) {
    when {
      lyrics == null -> {
        ContainedLoadingIndicator()
      }
      lyrics == LyricsEntity.LYRICS_NOT_FOUND -> {
        Text(
          text = stringResource(R.string.lyrics_not_found),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
          textAlign = TextAlign.Center
        )
      }
      else -> {
        val lyricsContent: @Composable () -> Unit = {
          Lyrics(
            sliderPositionProvider = { null },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            showLyrics = showLyrics
          )
        }
        ProvideTextStyle(
          value =
            MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, lineHeight = 34.sp, textAlign = TextAlign.Center)
        ) {
          lyricsContent()
        }
      }
    }
  }
}

@Composable
fun MoreActionsButton(
  mediaMetadata: MediaMetadata,
  navController: NavController,
  state: BottomSheetState,
  textButtonColor: Color,
  iconButtonColor: Color
) {
  val menuState = LocalMenuState.current
  val bottomSheetPageState = LocalBottomSheetPageState.current

  Box(
    modifier =
      Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).background(textButtonColor).clickable {
        menuState.show {
          PlayerMenu(
            mediaMetadata = mediaMetadata,
            navController = navController,
            playerBottomSheetState = state,
            onShowDetailsDialog = {
              mediaMetadata.id.let { bottomSheetPageState.show { ShowMediaInfo(it) } }
            },
            onDismiss = menuState::dismiss
          )
        }
      }
  ) {
    Image(
      painter = painterResource(R.drawable.more_vert),
      contentDescription = null,
      colorFilter = ColorFilter.tint(iconButtonColor)
    )
  }
}

@Composable
private fun PlayerMoreMenuButton(
  mediaMetadata: MediaMetadata,
  navController: NavController,
  state: BottomSheetState,
  textButtonColor: Color,
  iconButtonColor: Color,
) {
  val menuState = LocalMenuState.current
  val bottomSheetPageState = LocalBottomSheetPageState.current

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).background(textButtonColor).clickable {
        menuState.show {
          PlayerMenu(
            mediaMetadata = mediaMetadata,
            navController = navController,
            playerBottomSheetState = state,
            onShowDetailsDialog = {
              mediaMetadata.id.let { bottomSheetPageState.show { ShowMediaInfo(it) } }
            },
            onDismiss = menuState::dismiss,
          )
        }
      },
  ) {
    Image(
      painter = painterResource(R.drawable.more_horiz),
      contentDescription = null,
      colorFilter = ColorFilter.tint(iconButtonColor),
    )
  }
}

private data class VideoStreamCandidate(
  val url: String,
  val mimeType: String,
  val headers: Map<String, String>,
)

private const val BEST_PART_AHEAD_SLACK_MS = 3_000L
private const val BEST_PART_HEARD_WINDOW_MS = 10_000L

@Composable
private fun BestPartPill(
  songId: String,
  durationMs: Long,
  isLocal: Boolean,
  enabled: Boolean,
  positionProvider: () -> Long,
  onSeek: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!enabled || songId.isBlank()) return

  val context = LocalContext.current
  val database = LocalDatabase.current
  val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

  var bestPartMs by remember(songId) { mutableStateOf<Long?>(null) }
  LaunchedEffect(songId, durationMs, isLocal) {
    bestPartMs =
      runCatching {
          BestParts.startMsFor(
            context = context.applicationContext,
            database = database,
            songId = songId,
            durationMs = durationMs,
            isLocal = isLocal,
          )
        }
        .getOrNull()
  }

  var heard by remember(songId) { mutableStateOf(false) }
  val at = bestPartMs
  val ahead by
    remember(at) {
      derivedStateOf { at != null && positionProvider() < at - BEST_PART_AHEAD_SLACK_MS }
    }
  val reaching by
    remember(at) {
      derivedStateOf {
        at != null &&
          positionProvider() in (at - BEST_PART_AHEAD_SLACK_MS)..(at + BEST_PART_HEARD_WINDOW_MS)
      }
    }
  LaunchedEffect(reaching) {
    if (reaching) heard = true
  }

  AnimatedVisibility(
    visible = at != null && ahead && !heard,
    enter =
      androidx.compose.animation.expandHorizontally(
        expandFrom = Alignment.Start,
        animationSpec = tween(durationMillis = 180),
      ) + fadeIn(animationSpec = tween(durationMillis = 140)),
    exit =
      fadeOut(animationSpec = tween(durationMillis = 100)) +
        androidx.compose.animation.shrinkHorizontally(
          shrinkTowards = Alignment.Start,
          animationSpec = tween(durationMillis = 150),
        ),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .clip(CircleShape)
        .background(Color(0xD9161619))
        .border(1.dp, Color(0x2EFFFFFF), CircleShape)
        .clickable {
          val target = at ?: return@clickable
          haptics.performHapticFeedback(
            androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove
          )
          heard = true
          onSeek(target)
        }
        .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
      Icon(
        painter = painterResource(R.drawable.ic_best_part),
        contentDescription = stringResource(R.string.best_part_description),
        tint = Color.White,
        modifier = Modifier.size(14.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.best_part),
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun BackgroundVideoView(
  videoUrl: String,
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
  mimeType: String = MimeTypes.VIDEO_MP4,
  headers: Map<String, String> = mapOf("User-Agent" to YouTubeClient.USER_AGENT_WEB),
  initialPositionMs: Long = 0L,
  audioPositionProvider: (() -> Long)? = null,
  onPositionChanged: ((Long) -> Unit)? = null,
  onError: (() -> Unit)? = null
) {
  val context = LocalContext.current
  var isVideoReady by remember(videoUrl) { mutableStateOf(false) }

  val trackSelector = remember {
    DefaultTrackSelector(context).apply {
      parameters =
        buildUponParameters()
          .setMaxVideoSize(1920, 1080)
          .build()
    }
  }

  val okHttpClient = remember(headers) {
    okhttp3.OkHttpClient.Builder()
      .proxy(YouTube.proxy)
      .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
      .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
      .addInterceptor { chain ->
        val request = chain.request()
        val url = request.url.toString()
        val resolvedHeaders =
          if (headers.isNotEmpty()) headers
          else PlayerClient.forStreamUrl(url).mediaHeaders()
        val builder = request.newBuilder()
        resolvedHeaders.forEach { (key, value) ->
          builder.header(key, value)
        }
        chain.proceed(builder.build())
      }
      .build()
  }

  val mediaSourceFactory = remember(okHttpClient) {
    DefaultMediaSourceFactory(OkHttpDataSource.Factory(okHttpClient))
  }

  val exoPlayer = remember(mediaSourceFactory) {
    ExoPlayer.Builder(context)
      .setMediaSourceFactory(mediaSourceFactory)
      .setTrackSelector(trackSelector)
      .setLoadControl(DefaultLoadControl.Builder().setTargetBufferBytes(20 * 1024 * 1024).build())
      .build()
      .apply {
        repeatMode = androidx.media3.common.Player.REPEAT_MODE_ONE
        volume = 0f
        videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
        playWhenReady = isPlaying
      }
  }

  val aspectRatioFrameLayout = remember {
    AspectRatioFrameLayout(context).apply {
      resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
      setBackgroundColor(android.graphics.Color.BLACK)
    }
  }

  val currentOnError by rememberUpdatedState(onError)

  DisposableEffect(exoPlayer) {
    val listener =
      object : Player.Listener {
        override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
          if (videoSize.width > 0 && videoSize.height > 0) {
            aspectRatioFrameLayout.setAspectRatio(videoSize.width.toFloat() / videoSize.height)
          }
        }

        override fun onRenderedFirstFrame() {
          isVideoReady = true
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
          currentOnError?.invoke()
        }
      }
    exoPlayer.addListener(listener)
    onDispose {
      exoPlayer.removeListener(listener)
      exoPlayer.release()
    }
  }

  LaunchedEffect(videoUrl, mimeType) {
    isVideoReady = false
    val resolvedMime = when {
      videoUrl.contains(".m3u8", ignoreCase = true) -> MimeTypes.APPLICATION_M3U8
      mimeType.isNotBlank() -> mimeType
      videoUrl.contains("webm", ignoreCase = true) -> MimeTypes.VIDEO_WEBM
      else -> MimeTypes.VIDEO_MP4
    }
    val mediaItem =
      MediaItem.Builder()
        .setUri(videoUrl)
        .setMimeType(resolvedMime)
        .build()
    exoPlayer.setMediaItem(mediaItem)
    if (initialPositionMs > 0L) {
      exoPlayer.seekTo(initialPositionMs)
    }
    exoPlayer.playWhenReady = isPlaying
    exoPlayer.prepare()
    // Advance to the next candidate if the stream stalls without rendering a frame.
    kotlinx.coroutines.delay(14_000L)
    if (!isVideoReady) {
      currentOnError?.invoke()
    }
  }

  LaunchedEffect(isPlaying) { exoPlayer.playWhenReady = isPlaying }

  LaunchedEffect(exoPlayer, isPlaying, onPositionChanged, audioPositionProvider) {
    if (onPositionChanged == null && audioPositionProvider == null) return@LaunchedEffect
    while (true) {
      val videoPos = exoPlayer.currentPosition
      if (videoPos > 0L) {
        onPositionChanged?.invoke(videoPos)
      }
      if (isPlaying && isVideoReady && audioPositionProvider != null) {
        val audioPos = audioPositionProvider()
        if (audioPos > 0L && exoPlayer.duration > 0L && kotlin.math.abs(videoPos - audioPos) > 1_500L) {
          exoPlayer.seekTo(audioPos.coerceAtMost(exoPlayer.duration))
        }
      }
      kotlinx.coroutines.delay(750L)
    }
  }

  val alpha by
    animateFloatAsState(
      targetValue = if (isVideoReady) 1f else 0f,
      animationSpec = tween(400),
      label = "videoAlpha"
    )

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    AndroidView(
      factory = { _ ->
        aspectRatioFrameLayout.apply {
          isEnabled = false
          isClickable = false
          isFocusable = false

          if (childCount == 0) {
            val textureView =
              TextureView(context).apply {
                layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
              }
            addView(textureView)
            exoPlayer.setVideoTextureView(textureView)
          }
        }
      },
      modifier = Modifier.fillMaxSize().alpha(alpha)
    )
    if (!isVideoReady) {
      CircularProgressIndicator(
        color = Color.White,
        strokeWidth = 2.dp,
        modifier = Modifier.size(26.dp)
      )
    }
  }
}

