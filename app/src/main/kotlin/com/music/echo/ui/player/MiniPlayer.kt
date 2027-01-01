package echo.music.iad1tya.ui.player

import android.content.res.Configuration
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.luminance
import echo.music.iad1tya.constants.ShowCodecOnPlayerKey
import echo.music.iad1tya.ui.component.LocalNewYear2027Effects
import echo.music.iad1tya.ui.component.NewYear2027Tokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import echo.music.iad1tya.ui.component.reportTuneiMiniPlayerBounds
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import echo.music.iad1tya.LocalDatabase
import echo.music.iad1tya.LocalListenTogetherManager
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.CropAlbumArtKey
import echo.music.iad1tya.constants.DarkModeKey
import echo.music.iad1tya.constants.MiniPlayerBackgroundStyleKey
import echo.music.iad1tya.constants.MiniPlayerHeight
import echo.music.iad1tya.constants.PlayerBackgroundStyle
import echo.music.iad1tya.constants.PureBlackKey
import echo.music.iad1tya.constants.PureBlackMiniPlayerKey
import echo.music.iad1tya.constants.SwipeSensitivityKey
import echo.music.iad1tya.constants.SwipeThumbnailKey
import echo.music.iad1tya.constants.ThumbnailCornerRadius
import echo.music.iad1tya.constants.UseFloatingNavBarKey
import echo.music.iad1tya.constants.UseNewMiniPlayerDesignKey
import echo.music.iad1tya.echomusic.AudioDeviceBottomSheet
import echo.music.iad1tya.echomusic.isBluetoothHeadphoneConnected
import echo.music.iad1tya.listentogether.ListenTogetherManager
import echo.music.iad1tya.models.MediaMetadata
import echo.music.iad1tya.playback.CastConnectionHandler
import echo.music.iad1tya.playback.PlayerConnection
import echo.music.iad1tya.ui.component.GlassComponent
import echo.music.iad1tya.ui.component.HeartBurstIcon
import echo.music.iad1tya.ui.component.Icon as MIcon
import echo.music.iad1tya.ui.component.LocalGlassEffectConfig
import echo.music.iad1tya.ui.component.isGlassSupported
import echo.music.iad1tya.ui.component.liquidGlass
import echo.music.iad1tya.ui.screens.settings.DarkMode
import echo.music.iad1tya.ui.theme.PlayerColorExtractor
import echo.music.iad1tya.utils.rememberEnumPreference
import echo.music.iad1tya.utils.rememberPreference
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import echo.music.iad1tya.ui.theme.TuneifyTokens

private data class PolygonCookieShape(val sides: Int, val indent: Float) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density
  ): Outline {
    val path = Path()
    val maxRadius = minOf(size.width, size.height) / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f

    val steps = 120
    for (i in 0..steps) {
      val angle = i * Math.PI * 2 / steps
      val r = maxRadius * (1f - indent + indent * cos(sides * angle))
      val x = cx + r * cos(angle)
      val y = cy + r * sin(angle)
      if (i == 0) path.moveTo(x.toFloat(), y.toFloat()) else path.lineTo(x.toFloat(), y.toFloat())
    }
    path.close()
    return Outline.Generic(path)
  }
}

@Stable
class ProgressState(
  private val positionState: MutableLongState,
  private val durationState: MutableLongState
) {
  val progress: Float
    get() {
      val duration = durationState.longValue
      return if (duration > 0) (positionState.longValue.toFloat() / duration).coerceIn(0f, 1f)
      else 0f
    }
}

@Composable
fun MiniPlayer(
  positionState: MutableLongState,
  durationState: MutableLongState,
  modifier: Modifier = Modifier,
  onClick: () -> Unit = {}
) {
  val useNewMiniPlayerDesign by rememberPreference(UseNewMiniPlayerDesignKey, true)

  val (useFloatingNavBar) = rememberPreference(UseFloatingNavBarKey, defaultValue = false)
  val progressState = remember { ProgressState(positionState, durationState) }

  if (useFloatingNavBar) {
    val miniPlayerBackground by
      rememberEnumPreference(
        MiniPlayerBackgroundStyleKey,
        defaultValue = PlayerBackgroundStyle.BLUR
      )
    val pureBlackMini by rememberPreference(PureBlackMiniPlayerKey, defaultValue = false)

    val isSystemInDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
    val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
    val useDarkTheme =
      remember(darkTheme, isSystemInDarkTheme) {
        if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
      }
    val pureBlackGlobalPref by
      rememberPreference(echo.music.iad1tya.constants.PureBlackKey, defaultValue = false)
    val globalPureBlack = pureBlackGlobalPref && useDarkTheme

    val isFollowTheme = miniPlayerBackground == PlayerBackgroundStyle.DEFAULT
    val pureBlack = if (isFollowTheme) globalPureBlack else pureBlackMini

    val glassConfig = LocalGlassEffectConfig.current
    val useGlass =
      (miniPlayerBackground == PlayerBackgroundStyle.LIQUID_GLASS ||
        glassConfig.isEnabledFor(GlassComponent.MINI_PLAYER)) && isGlassSupported()

    val contentColor =
      if (useGlass && glassConfig.textColor != androidx.compose.ui.graphics.Color.Unspecified)
        glassConfig.textColor
      else if (pureBlack) Color.White else MaterialTheme.colorScheme.onSurface
    val bgTint =
      if (useGlass) Color.Transparent
      else if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh
    android.util.Log.d(
      "COLOR_MATCH",
      "MiniPlayer - isFollowTheme: $isFollowTheme, globalPureBlack: $globalPureBlack, pureBlackMini: $pureBlackMini, pureBlack final: $pureBlack, bgTint: $bgTint"
    )

    val tabBarContentModifier =
      if (useGlass) {
        Modifier.liquidGlass(
          config = glassConfig,
          shape = TuneifyTokens.ShapeSheet,
        )
      } else {
        Modifier.clip(TuneifyTokens.ShapeSheet).background(bgTint)
      }

    Box(
      modifier =
        modifier
          .fillMaxWidth()
          .height(MiniPlayerHeight)
          .padding(horizontal = 16.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center
    ) {
      FloatingMiniPlayer(
        isInline = false,
        contentColor =
          if (useGlass && glassConfig.textColor != androidx.compose.ui.graphics.Color.Unspecified)
            glassConfig.textColor
          else if (pureBlack) androidx.compose.ui.graphics.Color.White
          else androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().then(tabBarContentModifier).reportTuneiMiniPlayerBounds()
      )
    }
  } else if (useNewMiniPlayerDesign) {
    NewMiniPlayer(progressState = progressState, modifier = modifier.reportTuneiMiniPlayerBounds())
  } else {
    Box(modifier = modifier.fillMaxWidth()) {
      LegacyMiniPlayer(progressState = progressState, modifier = Modifier.align(Alignment.Center).reportTuneiMiniPlayerBounds())
    }
  }
}

@Composable
private fun NewMiniPlayer(progressState: ProgressState, modifier: Modifier = Modifier) {
  val playerConnection = LocalPlayerConnection.current ?: return

  val pureBlackMini by rememberPreference(PureBlackMiniPlayerKey, defaultValue = false)
  val isSystemInDarkTheme = isSystemInDarkTheme()
  val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
  val useDarkTheme =
    remember(darkTheme, isSystemInDarkTheme) {
      if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
    }

  val miniPlayerBackground by
    rememberEnumPreference(
      MiniPlayerBackgroundStyleKey,
      defaultValue = PlayerBackgroundStyle.BLUR
    )

  val pureBlackGlobalPref by
    rememberPreference(echo.music.iad1tya.constants.PureBlackKey, defaultValue = false)
  val globalPureBlack = pureBlackGlobalPref && useDarkTheme
  val isFollowTheme = miniPlayerBackground == PlayerBackgroundStyle.DEFAULT
  val pureBlack = if (isFollowTheme) globalPureBlack else pureBlackMini

  val glassConfig = LocalGlassEffectConfig.current
  val useGlass =
    (miniPlayerBackground == PlayerBackgroundStyle.LIQUID_GLASS ||
      glassConfig.isEnabledFor(GlassComponent.MINI_PLAYER)) && isGlassSupported()
  val bgTint =
    if (useGlass) Color.Transparent
    else if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh

  val playbackState by playerConnection.playbackState.collectAsState()
  val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
  val canSkipNext by playerConnection.canSkipNext.collectAsState()
  val canSkipPrevious by playerConnection.canSkipPrevious.collectAsState()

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

  val context = LocalContext.current
  val isBluetoothConnected = isBluetoothHeadphoneConnected(context)
  var showAudioDeviceBottomSheet by remember { mutableStateOf(false) }

  val swipeSensitivity by rememberPreference(SwipeSensitivityKey, 0.73f)
  val swipeThumbnailPref by rememberPreference(SwipeThumbnailKey, true)

  val listenTogetherManager = LocalListenTogetherManager.current
  val isListenTogetherGuest = listenTogetherManager?.let { it.isGuestPlaybackRestricted } ?: false
  val swipeThumbnail = swipeThumbnailPref && !isListenTogetherGuest

  val layoutDirection = LocalLayoutDirection.current
  val coroutineScope = rememberCoroutineScope()

  val configuration = LocalConfiguration.current
  val isTabletLandscape =
    remember(configuration.screenWidthDp, configuration.orientation) {
      configuration.screenWidthDp >= 600 &&
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

  val offsetXAnimatable = remember { Animatable(0f) }
  var dragStartTime by remember { mutableLongStateOf(0L) }
  var totalDragDistance by remember { mutableFloatStateOf(0f) }

  val animationSpec = remember {
    spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)
  }

  val autoSwipeThreshold =
    remember(swipeSensitivity) {
      (600 / (1f + kotlin.math.exp(-(-11.44748 * swipeSensitivity + 9.04945)))).roundToInt()
    }

  val ny2027 = LocalNewYear2027Effects.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val showCodecOnPlayer by rememberPreference(ShowCodecOnPlayerKey, defaultValue = true)
  val isAutomixing by playerConnection.isAutomixing.collectAsState()
  val database = LocalDatabase.current
  val currentFormat by database.format(mediaMetadata?.id).collectAsState(initial = null)
  val codecLabel = remember(isAutomixing, currentFormat, showCodecOnPlayer) {
    when {
      isAutomixing -> "Mixing"
      !showCodecOnPlayer -> null
      currentFormat == null -> null
      else -> {
        val mime = currentFormat?.mimeType.orEmpty().lowercase()
        when {
          mime.contains("flac") -> "FLAC"
          mime.contains("opus") -> "OPUS"
          mime.contains("mp4a") || mime.contains("aac") -> "AAC"
          mime.contains("mpeg") || mime.contains("mp3") -> "MP3"
          mime.contains("webm") -> "WEBM"
          else -> currentFormat?.codecs?.uppercase()?.take(6)?.ifBlank { null }
        }
      }
    }
  }

  val (gradientColors, onGradientColorsChange) =
    remember { mutableStateOf<List<Color>>(emptyList()) }

  // Extract a single restrained artwork accent for the left-side dock glow
  val ambientAlbumColor = echo.music.iad1tya.ui.component.glass.LocalAmbientAlbumColor.current
  if (!ny2027) {
    MiniPlayerColorExtractor(
      mediaMetadata = mediaMetadata,
      miniPlayerBackground = miniPlayerBackground,
      onGradientColorsChange = onGradientColorsChange
    )
  }

  val dockShape = RoundedCornerShape(22.dp)
  val dockBg = when {
    ny2027 && isDark -> if (pureBlack) Color(0xF00A0907) else NewYear2027Tokens.DarkCardGlass.copy(alpha = 0.93f)
    !isDark -> Color.White.copy(alpha = 0.95f)
    pureBlack -> Color.Black.copy(alpha = 0.92f)
    else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
  }
  val dockRimBrush = when {
    ny2027 && isDark -> NewYear2027Tokens.darkRimBrush(topAlpha = 0.36f, midAlpha = 0.08f, bottomAlpha = 0.20f)
    !isDark -> NewYear2027Tokens.lightRimBrush()
    else -> Brush.verticalGradient(
      listOf(Color(0x38FFFFFF), Color(0x10FFFFFF), Color(0x1FFFFFFF))
    )
  }

  val primaryColor = when {
    ny2027 && isDark -> NewYear2027Tokens.StarburstIvory
    ny2027 && !isDark -> NewYear2027Tokens.OnGold
    useGlass && glassConfig.textColor != Color.Unspecified -> glassConfig.textColor
    else -> MaterialTheme.colorScheme.primary
  }
  val onPrimaryColor = when {
    ny2027 && isDark -> NewYear2027Tokens.OnGold
    ny2027 && !isDark -> Color.White
    useGlass && glassConfig.textColor != Color.Unspecified -> glassConfig.textColor
    else -> MaterialTheme.colorScheme.onPrimary
  }
  val onSurfaceColor = MaterialTheme.colorScheme.onSurface
  val errorColor = MaterialTheme.colorScheme.error
  val progressPrimaryColor = MaterialTheme.colorScheme.primary
  val leftGlowColor = if (ambientAlbumColor != Color.Unspecified) ambientAlbumColor else NewYear2027Tokens.Champagne

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max = if (isTabletLandscape) 560.dp else 440.dp)
        .height(MiniPlayerHeight)
        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
        .padding(horizontal = 16.dp)
        .let { baseModifier ->
          if (swipeThumbnail) {
            baseModifier.pointerInput(Unit) {
              detectHorizontalDragGestures(
                onDragStart = {
                  dragStartTime = System.currentTimeMillis()
                  totalDragDistance = 0f
                },
                onDragCancel = {
                  coroutineScope.launch { offsetXAnimatable.animateTo(0f, animationSpec) }
                },
                onHorizontalDrag = { _, dragAmount ->
                  val adjustedDragAmount =
                    if (layoutDirection == LayoutDirection.Rtl) -dragAmount else dragAmount
                  val canSkipPrevious = playerConnection.player.previousMediaItemIndex != -1
                  val canSkipNext = playerConnection.player.nextMediaItemIndex != -1
                  val tryingToSwipeRight = adjustedDragAmount > 0
                  val tryingToSwipeLeft = adjustedDragAmount < 0
                  val allowLeft = tryingToSwipeLeft && canSkipNext
                  val allowRight = tryingToSwipeRight && canSkipPrevious

                  val canReturnToCenter =
                    (tryingToSwipeRight && !canSkipPrevious && offsetXAnimatable.value < 0) ||
                      (tryingToSwipeLeft && !canSkipNext && offsetXAnimatable.value > 0)

                  if (allowLeft || allowRight || canReturnToCenter) {
                    totalDragDistance += kotlin.math.abs(adjustedDragAmount)
                    coroutineScope.launch {
                      offsetXAnimatable.snapTo(offsetXAnimatable.value + adjustedDragAmount)
                    }
                  }
                },
                onDragEnd = {
                  val dragDuration = System.currentTimeMillis() - dragStartTime
                  val velocity = if (dragDuration > 0) totalDragDistance / dragDuration else 0f
                  val currentOffset = offsetXAnimatable.value
                  val minDistanceThreshold = 50f
                  val velocityThreshold = (swipeSensitivity * -8.25f) + 8.5f

                  val shouldChangeSong =
                    (kotlin.math.abs(currentOffset) > minDistanceThreshold &&
                      velocity > velocityThreshold) ||
                      (kotlin.math.abs(currentOffset) > autoSwipeThreshold)

                  if (shouldChangeSong) {
                    if (currentOffset > 0 && canSkipPrevious) {
                      playerConnection.player.seekToPreviousMediaItem()
                    } else if (currentOffset <= 0 && canSkipNext) {
                      playerConnection.player.seekToNext()
                    }
                  }
                  coroutineScope.launch { offsetXAnimatable.animateTo(0f, animationSpec) }
                }
              )
            }
          } else baseModifier
        }
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(MiniPlayerHeight)
          .offset { IntOffset(offsetXAnimatable.value.roundToInt(), 0) }
          .shadow(
            elevation = if (isDark) 18.dp else 10.dp,
            shape = dockShape,
            clip = false,
            ambientColor = if (isDark) Color(0x9E000000) else Color(0x1F1C160C),
            spotColor = if (isDark) Color(0x88000000) else Color(0x1F1C160C),
          )
          .clip(dockShape)
          .background(dockBg, dockShape)
          .border(width = 1.dp, brush = dockRimBrush, shape = dockShape)
    ) {
      // Restrained single left-side ambient artwork glow (<= 16% alpha) — NO saturated multi-blob wash
      if (ny2027) {
        Box(
          modifier = Modifier
            .matchParentSize()
            .drawBehind {
              val glowAlpha = if (isDark) 0.16f else 0.08f
              drawRect(
                brush = Brush.radialGradient(
                  colors = listOf(leftGlowColor.copy(alpha = glowAlpha), Color.Transparent),
                  center = Offset(size.width * 0.09f, size.height * 0.50f),
                  radius = size.width * 0.34f,
                )
              )
              if (isDark) {
                drawRect(
                  brush = Brush.radialGradient(
                    colors = listOf(NewYear2027Tokens.Champagne.copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(size.width * 0.50f, -size.height * 0.18f),
                    radius = size.width * 0.42f,
                  )
                )
              }
            }
        )
      } else {
        MiniPlayerBackgroundLayer(
          style = miniPlayerBackground,
          mediaMetadata = mediaMetadata,
          gradientColors = gradientColors
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxSize().padding(start = 11.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
      ) {
        // Rounded-square 44dp artwork (12dp radius, NO cramped overlay pill on thumbnail)
        val thumbShape = RoundedCornerShape(12.dp)
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(44.dp)
            .clip(thumbShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, thumbShape)
        ) {
          mediaMetadata?.let { metadata ->
            AsyncImage(
              model = ImageRequest.Builder(LocalContext.current).data(metadata.thumbnailUrl).build(),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Single-line bold title + single-line artist with compact inline codec / "Mixing" badge pill
        NewMiniPlayerSongInfo(
          mediaMetadata = mediaMetadata,
          onSurfaceColor = onSurfaceColor,
          errorColor = errorColor,
          codecLabel = codecLabel,
          isDark = isDark,
          ny2027 = ny2027,
          modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(6.dp))

        if (isCasting) {
          Icon(
            painter = painterResource(R.drawable.cast_connected),
            contentDescription = "Casting to ${castDeviceName ?: "device"}",
            tint = if (ny2027 && isDark) NewYear2027Tokens.Champagne else primaryColor,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
        }

        MiniPlayerControls(
          playerConnection = playerConnection,
          playbackState = playbackState,
          isCasting = isCasting,
          castHandler = castHandler,
          listenTogetherManager = listenTogetherManager,
          canSkipPrevious = canSkipPrevious,
          canSkipNext = canSkipNext,
          onSurfaceColor = onSurfaceColor,
          primaryColor = primaryColor,
          onPrimaryColor = onPrimaryColor,
          showPrevious = isTabletLandscape,
        )

        if (isTabletLandscape) {
          Spacer(modifier = Modifier.width(8.dp))
          Box(
            modifier = Modifier
              .width(1.dp)
              .height(22.dp)
              .background(
                if (isDark) NewYear2027Tokens.Starlight.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.outlineVariant
              )
          )
          Spacer(modifier = Modifier.width(4.dp))
          IconButton(
            onClick = { showAudioDeviceBottomSheet = true },
            modifier = Modifier.size(32.dp)
          ) {
            Icon(
              painter = painterResource(
                if (isBluetoothConnected) R.drawable.bluetooth else R.drawable.volume_up
              ),
              contentDescription = "Audio output",
              tint = onSurfaceColor.copy(alpha = 0.8f),
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // Sleek 2.5dp champagne-gold gradient playback progress bar clipped along bottom edge
      Box(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .padding(horizontal = 10.dp)
          .height(2.5.dp)
          .clip(CircleShape)
          .drawWithContent {
            val trackColor = when {
              ny2027 && isDark -> NewYear2027Tokens.Champagne.copy(alpha = 0.14f)
              !isDark -> Color(0x1A1C160C)
              else -> Color(0x1AFFFFFF)
            }
            drawRect(color = trackColor)
            val frac = progressState.progress.coerceIn(0f, 1f)
            if (frac > 0.002f) {
              val w = (size.width * frac).coerceAtLeast(size.height)
              if (ny2027 && isDark) {
                drawRect(
                  brush = NewYear2027Tokens.ProgressGoldBrush,
                  size = Size(w, size.height),
                )
              } else {
                drawRect(
                  color = progressPrimaryColor,
                  size = Size(w, size.height),
                )
              }
            }
          }
      )
    }
  }

  if (showAudioDeviceBottomSheet) {
    AudioDeviceBottomSheet(onDismiss = { showAudioDeviceBottomSheet = false })
  }
}

@Composable
private fun NewMiniPlayerThumbnail(
  progressState: ProgressState,
  mediaMetadata: MediaMetadata?,
  primaryColor: Color,
  outlineColor: Color,
) {
  val trackColor = outlineColor.copy(alpha = 0.2f)
  val strokeWidth = 3.dp

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(48.dp).drawWithContent {
        drawContent()

        val progress = progressState.progress
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        val startAngle = -90f
        val sweepAngle = 360f * progress
        val diameter = size.minDimension
        val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)

        drawArc(
          color = trackColor,
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = topLeft,
          size = Size(diameter, diameter),
          style = stroke
        )

        drawArc(
          color = primaryColor,
          startAngle = startAngle,
          sweepAngle = sweepAngle,
          useCenter = false,
          topLeft = topLeft,
          size = Size(diameter, diameter),
          style = stroke
        )
      }
  ) {
    val thumbShape = RoundedCornerShape(TuneifyTokens.RadiusMedium)
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.size(40.dp).clip(thumbShape)
    ) {
      mediaMetadata?.let { metadata ->
        AsyncImage(
          model = ImageRequest.Builder(LocalContext.current).data(metadata.thumbnailUrl).build(),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize().clip(thumbShape)
        )
      }
    }
  }
}

@Composable
private fun NewMiniPlayerSongInfo(
  mediaMetadata: MediaMetadata?,
  onSurfaceColor: Color,
  errorColor: Color,
  codecLabel: String? = null,
  isDark: Boolean = true,
  ny2027: Boolean = true,
  modifier: Modifier = Modifier
) {
  val error by
    LocalPlayerConnection.current?.error?.collectAsState() ?: remember { mutableStateOf(null) }

  Column(modifier = modifier, verticalArrangement = Arrangement.Center) {
    mediaMetadata?.let { metadata ->
      Text(
        text = metadata.title,
        color = onSurfaceColor,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
          Modifier.basicMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp),
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (metadata.explicit) MIcon.Explicit()
        if (metadata.artists.any { it.name.isNotBlank() }) {
          Text(
            text = metadata.artists.joinToString { it.name },
            color = if (ny2027 && isDark) NewYear2027Tokens.SandGrey else onSurfaceColor.copy(alpha = 0.72f),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .weight(1f, fill = false)
              .basicMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp),
          )
        }
        if (!codecLabel.isNullOrBlank()) {
          val badgeColor = if (ny2027 && isDark) NewYear2027Tokens.Champagne else MaterialTheme.colorScheme.primary
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(badgeColor.copy(alpha = 0.14f))
              .padding(horizontal = 5.dp, vertical = 1.dp),
          ) {
            Text(
              text = codecLabel,
              color = badgeColor,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }

      AnimatedVisibility(visible = error != null, enter = fadeIn(), exit = fadeOut()) {
        Text(
          text = stringResource(R.string.error_playing),
          color = errorColor,
          fontSize = 10.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun LegacyMiniPlayer(progressState: ProgressState, modifier: Modifier = Modifier) {
  val playerConnection = LocalPlayerConnection.current ?: return
  val pureBlackMini by rememberPreference(PureBlackMiniPlayerKey, defaultValue = false)
  val isSystemInDarkTheme = isSystemInDarkTheme()
  val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
  val useDarkTheme =
    remember(darkTheme, isSystemInDarkTheme) {
      if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
    }

  val miniPlayerBackground by
    rememberEnumPreference(
      MiniPlayerBackgroundStyleKey,
      defaultValue = PlayerBackgroundStyle.BLUR
    )

  val pureBlackGlobalPref by
    rememberPreference(echo.music.iad1tya.constants.PureBlackKey, defaultValue = false)
  val globalPureBlack = pureBlackGlobalPref && useDarkTheme
  val isFollowTheme = miniPlayerBackground == PlayerBackgroundStyle.DEFAULT
  val pureBlack = if (isFollowTheme) globalPureBlack else pureBlackMini
  val glassConfig = LocalGlassEffectConfig.current
  val useGlass =
    (miniPlayerBackground == PlayerBackgroundStyle.LIQUID_GLASS ||
      glassConfig.isEnabledFor(GlassComponent.MINI_PLAYER)) && isGlassSupported()
  val bgTint =
    if (useGlass) Color.Transparent
    else if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh

  val playbackState by playerConnection.playbackState.collectAsState()
  val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
  val canSkipNext by playerConnection.canSkipNext.collectAsState()
  val canSkipPrevious by playerConnection.canSkipPrevious.collectAsState()

  val castHandler =
    remember(playerConnection) {
      try {
        playerConnection.service.castConnectionHandler
      } catch (e: Exception) {
        null
      }
    }
  val isCasting by castHandler?.isCasting?.collectAsState() ?: remember { mutableStateOf(false) }

  val swipeSensitivity by rememberPreference(SwipeSensitivityKey, 0.73f)
  val swipeThumbnailPref by rememberPreference(SwipeThumbnailKey, true)

  val listenTogetherManager = LocalListenTogetherManager.current
  val isListenTogetherGuest = listenTogetherManager?.let { it.isGuestPlaybackRestricted } ?: false
  val swipeThumbnail = swipeThumbnailPref && !isListenTogetherGuest

  val layoutDirection = LocalLayoutDirection.current
  val coroutineScope = rememberCoroutineScope()

  val configuration = LocalConfiguration.current
  val isTabletLandscape =
    remember(configuration.screenWidthDp, configuration.orientation) {
      configuration.screenWidthDp >= 600 &&
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

  val offsetXAnimatable = remember { Animatable(0f) }
  var dragStartTime by remember { mutableLongStateOf(0L) }
  var totalDragDistance by remember { mutableFloatStateOf(0f) }

  val animationSpec = remember {
    spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)
  }

  val autoSwipeThreshold =
    remember(swipeSensitivity) {
      (600 / (1f + kotlin.math.exp(-(-11.44748 * swipeSensitivity + 9.04945)))).roundToInt()
    }

  val primaryColor = MaterialTheme.colorScheme.onSurface
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max = 340.dp)
        .height(MiniPlayerHeight)
        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
        .clip(TuneifyTokens.ShapeSheet)
        .background(
          if (pureBlack && isSystemInDarkTheme()) Color.Black
          else MaterialTheme.colorScheme.surfaceContainerHigh
        )
        .let { baseModifier ->
          if (swipeThumbnail) {
            baseModifier.pointerInput(Unit) {
              detectHorizontalDragGestures(
                onDragStart = {
                  dragStartTime = System.currentTimeMillis()
                  totalDragDistance = 0f
                },
                onDragCancel = {
                  coroutineScope.launch { offsetXAnimatable.animateTo(0f, animationSpec) }
                },
                onHorizontalDrag = { _, dragAmount ->
                  val adjustedDragAmount =
                    if (layoutDirection == LayoutDirection.Rtl) -dragAmount else dragAmount
                  val canSkipPrevious = playerConnection.player.previousMediaItemIndex != -1
                  val canSkipNext = playerConnection.player.nextMediaItemIndex != -1
                  val tryingToSwipeRight = adjustedDragAmount > 0
                  val tryingToSwipeLeft = adjustedDragAmount < 0
                  val allowLeft = tryingToSwipeLeft && canSkipNext
                  val allowRight = tryingToSwipeRight && canSkipPrevious

                  val canReturnToCenter =
                    (tryingToSwipeRight && !canSkipPrevious && offsetXAnimatable.value < 0) ||
                      (tryingToSwipeLeft && !canSkipNext && offsetXAnimatable.value > 0)

                  if (allowLeft || allowRight || canReturnToCenter) {
                    totalDragDistance += kotlin.math.abs(adjustedDragAmount)
                    coroutineScope.launch {
                      offsetXAnimatable.snapTo(offsetXAnimatable.value + adjustedDragAmount)
                    }
                  }
                },
                onDragEnd = {
                  val dragDuration = System.currentTimeMillis() - dragStartTime
                  val velocity = if (dragDuration > 0) totalDragDistance / dragDuration else 0f
                  val currentOffset = offsetXAnimatable.value
                  val minDistanceThreshold = 50f
                  val velocityThreshold = (swipeSensitivity * -8.25f) + 8.5f

                  val shouldChangeSong =
                    (kotlin.math.abs(currentOffset) > minDistanceThreshold &&
                      velocity > velocityThreshold) ||
                      (kotlin.math.abs(currentOffset) > autoSwipeThreshold)

                  if (shouldChangeSong) {
                    if (currentOffset > 0 && canSkipPrevious) {
                      playerConnection.player.seekToPreviousMediaItem()
                    } else if (currentOffset <= 0 && canSkipNext) {
                      playerConnection.player.seekToNext()
                    }
                  }
                  coroutineScope.launch { offsetXAnimatable.animateTo(0f, animationSpec) }
                }
              )
            }
          } else baseModifier
        }
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth().height(2.dp).align(Alignment.BottomCenter).drawWithContent {
          val progress = progressState.progress
          drawRect(trackColor)
          drawRect(primaryColor, size = Size(size.width * progress, size.height))
        }
    )

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier =
        Modifier.fillMaxSize()
          .offset { IntOffset(offsetXAnimatable.value.roundToInt(), 0) }
          .padding(end = 12.dp),
    ) {
      Box(Modifier.weight(1f)) {
        mediaMetadata?.let {
          LegacyMiniMediaInfo(
            mediaMetadata = it,
            pureBlack = pureBlack,
            modifier = Modifier.padding(horizontal = 6.dp),
          )
        }
      }

      LegacyPlayPauseButton(
        playbackState = playbackState,
        isCasting = isCasting,
        castHandler = castHandler,
        playerConnection = playerConnection,
        listenTogetherManager = listenTogetherManager
      )

      IconButton(
        enabled = canSkipNext && !isListenTogetherGuest,
        onClick = if (isListenTogetherGuest) ({}) else ({ playerConnection.seekToNext() }),
      ) {
        Icon(painter = painterResource(R.drawable.skip_next), contentDescription = null)
      }
    }

    if (offsetXAnimatable.value.absoluteValue > 50f) {
      Box(
        modifier =
          Modifier.align(
              if (offsetXAnimatable.value > 0) Alignment.CenterStart else Alignment.CenterEnd
            )
            .padding(horizontal = 16.dp)
      ) {
        Icon(
          painter =
            painterResource(
              if (offsetXAnimatable.value > 0) R.drawable.skip_previous else R.drawable.skip_next
            ),
          contentDescription = null,
          tint =
            primaryColor.copy(
              alpha = (offsetXAnimatable.value.absoluteValue / autoSwipeThreshold).coerceIn(0f, 1f)
            ),
          modifier = Modifier.size(24.dp)
        )
      }
    }
  }
}

@Composable
private fun LegacyPlayPauseButton(
  playbackState: Int,
  isCasting: Boolean,
  castHandler: CastConnectionHandler?,
  playerConnection: PlayerConnection,
  listenTogetherManager: ListenTogetherManager?,
  tint: Color = androidx.compose.material3.LocalContentColor.current
) {
  val isPlaying by playerConnection.isPlaying.collectAsState()
  val castIsPlaying by
    castHandler?.castIsPlaying?.collectAsState() ?: remember { mutableStateOf(false) }
  val effectiveIsPlaying = if (isCasting) castIsPlaying else isPlaying
  val isListenTogetherGuest = listenTogetherManager?.let { it.isGuestPlaybackRestricted } ?: false
  val isMuted by playerConnection.isMuted.collectAsState()

  IconButton(
    onClick = {
      if (isListenTogetherGuest) {
        playerConnection.toggleMute()
        return@IconButton
      }
      if (isCasting) {
        if (castIsPlaying) castHandler?.pause() else castHandler?.play()
      } else if (playbackState == Player.STATE_ENDED) {
        playerConnection.player.seekTo(0, 0)
        playerConnection.player.playWhenReady = true
      } else {
        playerConnection.togglePlayPause()
      }
    },
  ) {
    Icon(
      painter =
        painterResource(
          when {
            isListenTogetherGuest -> if (isMuted) R.drawable.volume_off else R.drawable.volume_up
            playbackState == Player.STATE_ENDED -> R.drawable.replay
            effectiveIsPlaying -> R.drawable.pause
            else -> R.drawable.play
          }
        ),
      contentDescription = null,
      tint = tint,
    )
  }
}

@Composable
private fun LegacyMiniMediaInfo(
  mediaMetadata: MediaMetadata,
  pureBlack: Boolean,
  modifier: Modifier = Modifier,
) {
  val error by
    LocalPlayerConnection.current?.error?.collectAsState() ?: remember { mutableStateOf(null) }
  val cropAlbumArt by rememberPreference(CropAlbumArtKey, false)

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    Box(
      modifier = Modifier.padding(6.dp).size(48.dp).clip(RoundedCornerShape(ThumbnailCornerRadius))
    ) {
      Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant))

      AsyncImage(
        model = ImageRequest.Builder(LocalContext.current).data(mediaMetadata.thumbnailUrl).build(),
        contentDescription = null,
        contentScale = if (cropAlbumArt) ContentScale.Crop else ContentScale.Fit,
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(ThumbnailCornerRadius)),
      )

      androidx.compose.animation.AnimatedVisibility(
        visible = error != null,
        enter = fadeIn(),
        exit = fadeOut()
      ) {
        Box(
          Modifier.fillMaxSize()
            .background(
              color = if (pureBlack) Color.Black else Color.Black.copy(alpha = 0.6f),
              shape = RoundedCornerShape(ThumbnailCornerRadius),
            ),
        ) {
          Icon(
            painter = painterResource(R.drawable.info),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.align(Alignment.Center),
          )
        }
      }
    }

    Column(
      modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
    ) {
      Text(
        text = mediaMetadata.title,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.basicMarquee(),
      )

      if (mediaMetadata.artists.any { it.name.isNotBlank() }) {
        Text(
          text = mediaMetadata.artists.joinToString { it.name },
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun FavoriteButton(
  songId: String,
  onSurfaceColor: Color,
  errorColor: Color,
  outlineColor: Color
) {
  val database = LocalDatabase.current
  val playerConnection = LocalPlayerConnection.current ?: return
  val librarySong by database.song(songId).collectAsState(initial = null)
  val isLiked = librarySong?.song?.liked == true

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(40.dp)
        .clip(CircleShape)
        .background(
          color = if (isLiked) errorColor.copy(alpha = 0.14f) else Color.Transparent,
          shape = CircleShape
        )
        .clickable { playerConnection.service.toggleLike() }
  ) {
    HeartBurstIcon(
      isLiked = isLiked,
      iconSize = 20.dp,
      unlikedColor = onSurfaceColor.copy(alpha = 0.7f)
    )
  }
}

@Composable
private fun MiniPlayerColorExtractor(
  mediaMetadata: MediaMetadata?,
  miniPlayerBackground: PlayerBackgroundStyle,
  onGradientColorsChange: (List<Color>) -> Unit
) {
  val context = LocalContext.current
  val fallbackColor = MaterialTheme.colorScheme.surfaceContainer.toArgb()

  LaunchedEffect(mediaMetadata?.id, miniPlayerBackground) {
    if (
      miniPlayerBackground == PlayerBackgroundStyle.GRADIENT ||
        miniPlayerBackground == PlayerBackgroundStyle.GLOW_ANIMATED
    ) {
      val currentMetadata = mediaMetadata
      if (currentMetadata?.thumbnailUrl != null) {
        withContext(Dispatchers.IO) {
          val request =
            ImageRequest.Builder(context)
              .data(currentMetadata.thumbnailUrl)
              .size(100, 100)
              .allowHardware(false)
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
                if (miniPlayerBackground == PlayerBackgroundStyle.GLOW_ANIMATED) {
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
              withContext(Dispatchers.Main) { onGradientColorsChange(extractedColors) }
            }
          }
        }
      }
    } else {
      onGradientColorsChange(emptyList())
    }
  }
}

@Composable
private fun MiniPlayerBackgroundLayer(
  style: PlayerBackgroundStyle,
  mediaMetadata: MediaMetadata?,
  gradientColors: List<Color>
) {
  val context = LocalContext.current

  when (style) {
    PlayerBackgroundStyle.BLUR -> {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        AsyncImage(
          model =
            ImageRequest.Builder(context)
              .data(mediaMetadata?.thumbnailUrl)
              .size(128, 128)
              .allowHardware(false)
              .build(),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize().blur(30.dp)
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
      }
    }
    PlayerBackgroundStyle.GRADIENT -> {
      if (gradientColors.isNotEmpty()) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(Brush.verticalGradient(gradientColors))
              .background(Color.Black.copy(alpha = 0.2f))
        )
      }
    }
    PlayerBackgroundStyle.GLOW_ANIMATED -> {
      if (gradientColors.isNotEmpty()) {
        val infiniteTransition = rememberInfiniteTransition(label = "GlowAnimation")
        val progress =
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

        val colors = gradientColors
        Box(
          modifier =
            Modifier.fillMaxSize().drawBehind {
              val p = progress.value
              val width = size.width
              val height = size.height

              fun rotatedColorAt(index: Int): Color {
                val size = colors.size
                val idx = index.toFloat() + p * size
                val a = kotlin.math.floor(idx).toInt() % size
                val b = (a + 1) % size
                val frac = idx - kotlin.math.floor(idx)
                return lerp(colors[a], colors[b], frac)
              }

              fun oscillate(min: Float, max: Float, phase: Float): Float {
                val v = kotlin.math.sin(2f * kotlin.math.PI.toFloat() * (p + phase))
                return min + (max - min) * ((v + 1f) * 0.5f)
              }

              val c1 = rotatedColorAt(0)
              val c2 = rotatedColorAt(1)

              val o1x = oscillate(0.0f, 1.0f, 0.0f)
              val o1y = oscillate(0.0f, 0.5f, 0.1f)
              val o2x = oscillate(1.0f, 0.0f, 0.2f)
              val o2y = oscillate(0.5f, 1.0f, 0.3f)

              val b1 =
                Brush.radialGradient(
                  colors = listOf(c1.copy(alpha = 0.8f), Color.Transparent),
                  center = Offset(width * o1x, height * o1y),
                  radius = width * 1.2f
                )
              val b2 =
                Brush.radialGradient(
                  colors = listOf(c2.copy(alpha = 0.7f), Color.Transparent),
                  center = Offset(width * o2x, height * o2y),
                  radius = width * 1.0f
                )

              drawRect(Color(0xFF050505))
              drawRect(b1)
              drawRect(b2)
            }
        )
      }
    }
    PlayerBackgroundStyle.LIVE_MESH -> {
      val infiniteTransition = rememberInfiniteTransition(label = "liveMesh")
      val rotation =
        infiniteTransition.animateFloat(
          initialValue = 0f,
          targetValue = 360f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(60000, easing = LinearEasing),
              repeatMode = RepeatMode.Restart
            ),
          label = "rotation"
        )

      Box(
        modifier =
          Modifier.fillMaxSize().graphicsLayer {
            scaleX = 1.5f
            scaleY = 1.5f
          }
      ) {
        val matrix = remember { ColorMatrix().apply { setToSaturation(1.6f) } }
        AsyncImage(
          model =
            ImageRequest.Builder(context)
              .data(mediaMetadata?.thumbnailUrl)
              .size(128, 128)
              .allowHardware(false)
              .build(),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          colorFilter = ColorFilter.colorMatrix(matrix),
          modifier = Modifier.fillMaxSize().blur(40.dp).graphicsLayer { rotationZ = rotation.value }
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
      }
    }
    PlayerBackgroundStyle.LIQUID_GLASS -> {
      if (gradientColors.isNotEmpty()) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(Brush.verticalGradient(gradientColors))
              .background(Color.Black.copy(alpha = 0.2f))
        )
      }
    }
    else -> {}
  }
}

@Composable
private fun MiniPlayerControls(
  playerConnection: PlayerConnection,
  playbackState: Int,
  isCasting: Boolean,
  castHandler: CastConnectionHandler?,
  listenTogetherManager: ListenTogetherManager?,
  canSkipPrevious: Boolean,
  canSkipNext: Boolean,
  onSurfaceColor: Color,
  primaryColor: Color,
  onPrimaryColor: Color,
  showPrevious: Boolean = true,
) {
  val isListenTogetherGuest = listenTogetherManager?.let { it.isGuestPlaybackRestricted } ?: false
  val isPlaying by playerConnection.isPlaying.collectAsState()
  val castIsPlaying by
    castHandler?.castIsPlaying?.collectAsState() ?: remember { mutableStateOf(false) }
  val effectiveIsPlaying = if (isCasting) castIsPlaying else isPlaying
  val isMuted by playerConnection.isMuted.collectAsState()
  val wavyPlayPause by echo.music.iad1tya.utils.rememberPreference(echo.music.iad1tya.constants.WavyPlayPauseKey, defaultValue = true)
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    if (showPrevious) {
      IconButton(
        enabled = canSkipPrevious && !isListenTogetherGuest,
        onClick =
          if (isListenTogetherGuest) ({})
          else ({ playerConnection.player.seekToPreviousMediaItem() }),
        modifier = Modifier.size(32.dp)
      ) {
        Icon(
          painter = painterResource(R.drawable.skip_previous),
          contentDescription = null,
          tint = onSurfaceColor,
          modifier = Modifier.size(20.dp)
        )
      }
    }

    val cookieIndent by
      androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (effectiveIsPlaying) 0.08f else 0f,
        animationSpec =
          androidx.compose.animation.core.tween(
            durationMillis = 300,
            easing = androidx.compose.animation.core.LinearEasing
          ),
        label = "cookieIndent",
      )

    val infiniteTransition =
      androidx.compose.animation.core.rememberInfiniteTransition(label = "rotation")
    val rotation by
      infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
          androidx.compose.animation.core.infiniteRepeatable(
            animation =
              androidx.compose.animation.core.tween(
                8000,
                easing = androidx.compose.animation.core.LinearEasing
              ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
          ),
        label = "rotation"
      )

    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(42.dp).clip(CircleShape).clickable {
          if (isListenTogetherGuest) {
            playerConnection.toggleMute()
            return@clickable
          }
          if (isCasting) {
            if (castIsPlaying) castHandler?.pause() else castHandler?.play()
          } else if (playbackState == Player.STATE_ENDED) {
            playerConnection.player.seekTo(0, 0)
            playerConnection.player.playWhenReady = true
          } else {
            playerConnection.togglePlayPause()
          }
        }
    ) {
      Box(
        modifier =
          Modifier.matchParentSize()
            .graphicsLayer {
              rotationZ = rotation
              clip = true
              shape = if (wavyPlayPause) PolygonCookieShape(sides = 10, indent = cookieIndent) else androidx.compose.foundation.shape.CircleShape
            }
            .background(primaryColor)
      )

      Icon(
        painter =
          painterResource(
            when {
              isListenTogetherGuest -> if (isMuted) R.drawable.volume_off else R.drawable.volume_up
              playbackState == Player.STATE_ENDED -> R.drawable.replay
              effectiveIsPlaying -> R.drawable.pause
              else -> R.drawable.play
            }
          ),
        contentDescription = null,
        tint = onPrimaryColor,
        modifier = Modifier.size(20.dp)
      )
    }

    IconButton(
      enabled = canSkipNext && !isListenTogetherGuest,
      onClick = if (isListenTogetherGuest) ({}) else ({ playerConnection.player.seekToNext() }),
      modifier = Modifier.size(32.dp)
    ) {
      Icon(
        painter = painterResource(R.drawable.skip_next),
        contentDescription = null,
        tint = onSurfaceColor,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}
