package echo.music.iad1tya.ui.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.media3.common.Player
import androidx.datastore.preferences.core.booleanPreferencesKey
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.utils.rememberPreference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

val ShowTuneiCompanionKey = booleanPreferencesKey("showTuneiCompanion")

enum class TuneiMood {
  SLEEPING,
  WAKING_UP,
  LISTENING,
  CURIOUS,
  PLAYFUL,
}

@Stable
class TuneiAnchorState {
  var miniPlayerRect by mutableStateOf<Rect?>(null)
  var playerRect by mutableStateOf<Rect?>(null)
  var isLyricsMode by mutableStateOf(false)
  var moodOverride by mutableStateOf(TuneiMood.LISTENING)
  var moodOverrideStartMs by mutableLongStateOf(0L)
  var moodOverrideUntilMs by mutableLongStateOf(0L)

  fun triggerMood(mood: TuneiMood, durationMs: Long) {
    val now = System.currentTimeMillis()
    moodOverride = mood
    moodOverrideStartMs = now
    moodOverrideUntilMs = now + durationMs
  }
}

val LocalTuneiAnchorState = compositionLocalOf<TuneiAnchorState?> { null }

fun Modifier.reportTuneiMiniPlayerBounds(): Modifier = composed {
  val anchor = LocalTuneiAnchorState.current
  if (anchor == null) this
  else onGloballyPositioned { coords ->
    if (coords.isAttached) {
      anchor.miniPlayerRect = coords.boundsInRoot()
    }
  }
}

fun Modifier.reportTuneiPlayerBounds(): Modifier = composed {
  val anchor = LocalTuneiAnchorState.current
  if (anchor == null) this
  else onGloballyPositioned { coords ->
    if (coords.isAttached) {
      anchor.playerRect = coords.boundsInRoot()
    }
  }
}

private class TuneiSpriteSet(
  val sit: List<ImageBitmap>,
  val blink: ImageBitmap,
  val happy: ImageBitmap,
  val sing: ImageBitmap,
  val curious: ImageBitmap,
  val drowsy: ImageBitmap,
  val dj: List<ImageBitmap>,
  val sleep: List<ImageBitmap>,
  val walkR: List<ImageBitmap>,
  val walkL: List<ImageBitmap>,
  val nyan: List<ImageBitmap>,
  val groom: List<ImageBitmap>,
  val stretch: List<ImageBitmap>,
  val mic: List<ImageBitmap>,
  val guitar: List<ImageBitmap>,
  val vibe: List<ImageBitmap>,
  val wave: List<ImageBitmap>,
)

@Composable
private fun rememberTuneiSprites(): TuneiSpriteSet {
  val res = LocalContext.current.resources
  return remember(res) {
    fun load(id: Int) = ImageBitmap.imageResource(res, id)
    TuneiSpriteSet(
      sit = listOf(
        load(R.drawable.tunei_px_sit_0),
        load(R.drawable.tunei_px_sit_1),
        load(R.drawable.tunei_px_sit_2),
        load(R.drawable.tunei_px_sit_3),
      ),
      blink = load(R.drawable.tunei_px_blink),
      happy = load(R.drawable.tunei_px_happy),
      sing = load(R.drawable.tunei_px_sing),
      curious = load(R.drawable.tunei_px_curious),
      drowsy = load(R.drawable.tunei_px_drowsy),
      dj = listOf(
        load(R.drawable.tunei_px_dj_0),
        load(R.drawable.tunei_px_dj_1),
        load(R.drawable.tunei_px_dj_2),
        load(R.drawable.tunei_px_dj_3),
      ),
      sleep = listOf(
        load(R.drawable.tunei_px_sleep_0),
        load(R.drawable.tunei_px_sleep_1),
        load(R.drawable.tunei_px_sleep_2),
      ),
      walkR = listOf(
        load(R.drawable.tunei_px_walk_r0),
        load(R.drawable.tunei_px_walk_r1),
        load(R.drawable.tunei_px_walk_r2),
        load(R.drawable.tunei_px_walk_r3),
      ),
      walkL = listOf(
        load(R.drawable.tunei_px_walk_l0),
        load(R.drawable.tunei_px_walk_l1),
        load(R.drawable.tunei_px_walk_l2),
        load(R.drawable.tunei_px_walk_l3),
      ),
      nyan = listOf(
        load(R.drawable.tunei_px_nyan_0),
        load(R.drawable.tunei_px_nyan_1),
      ),
      groom = listOf(
        load(R.drawable.tunei_px_groom_0),
        load(R.drawable.tunei_px_groom_1),
      ),
      stretch = listOf(
        load(R.drawable.tunei_px_stretch_0),
        load(R.drawable.tunei_px_stretch_1),
      ),
      mic = listOf(
        load(R.drawable.tunei_px_mic_0),
        load(R.drawable.tunei_px_mic_1),
      ),
      guitar = listOf(
        load(R.drawable.tunei_px_guitar_0),
        load(R.drawable.tunei_px_guitar_1),
      ),
      vibe = listOf(
        load(R.drawable.tunei_px_vibe_0),
        load(R.drawable.tunei_px_vibe_1),
      ),
      wave = listOf(
        load(R.drawable.tunei_px_wave_0),
        load(R.drawable.tunei_px_wave_1),
      ),
    )
  }
}

private data class TuneiFrame(
  val sprite: ImageBitmap,
  val patrolNorm: Float, // -1f..1f across host card width
  val isDJ: Boolean = false,
  val isNyan: Boolean = false,
  val showNotes: Boolean = false,
  val showHearts: Boolean = false,
  val showStars: Boolean = false,
  val isSleeping: Boolean = false,
)

@Composable
fun TuneiSharedOverlay(
  sheetState: BottomSheetState,
  modifier: Modifier = Modifier,
) {
  val anchor = LocalTuneiAnchorState.current ?: return
  val playerConnection = LocalPlayerConnection.current ?: return
  val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
  val playbackState by playerConnection.playbackState.collectAsState()
  val playerIsPlaying by playerConnection.isPlaying.collectAsState()

  val showTunei by rememberPreference(ShowTuneiCompanionKey, defaultValue = true)
  if (!showTunei) return

  // Tunei lives on the mini player only (desktop-like companion). Hide in full player.
  if (mediaMetadata == null || sheetState.isDismissed || sheetState.progress > 0.12f) return

  val isPlaying = playerIsPlaying && playbackState != Player.STATE_ENDED && playbackState != Player.STATE_IDLE
  val trackId = mediaMetadata?.id.orEmpty()

  var wasPlaying by remember { mutableStateOf(isPlaying) }
  var lastTrackId by remember { mutableStateOf(trackId) }
  var stateChangedMs by remember { mutableLongStateOf(0L) }

  LaunchedEffect(isPlaying) {
    if (isPlaying && !wasPlaying) {
      stateChangedMs = System.currentTimeMillis()
      anchor.triggerMood(TuneiMood.WAKING_UP, 1600L)
    } else if (!isPlaying && wasPlaying) {
      stateChangedMs = System.currentTimeMillis()
      anchor.moodOverrideUntilMs = 0L
    }
    wasPlaying = isPlaying
  }

  LaunchedEffect(trackId) {
    if (trackId.isNotEmpty() && trackId != lastTrackId) {
      lastTrackId = trackId
      if (isPlaying) {
        anchor.triggerMood(TuneiMood.CURIOUS, 2000L)
      }
    }
  }

  val sprites = rememberTuneiSprites()
  var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      withFrameNanos {
        nowMs = System.currentTimeMillis()
      }
    }
  }

  val mood = when {
    nowMs < anchor.moodOverrideUntilMs -> anchor.moodOverride
    isPlaying -> TuneiMood.LISTENING
    else -> TuneiMood.SLEEPING
  }

  val progress = sheetState.progress.coerceIn(0f, 1f)
  val miniRect = anchor.miniPlayerRect
  val playerRect = anchor.playerRect
  if (miniRect == null && playerRect == null) return

  // Mini-player only companion (desktop-like): anchor to mini player.
  val startRect = miniRect ?: return
  val endRect = miniRect

  val t = nowMs / 1000.0
  val sinceMood = (nowMs - anchor.moodOverrideStartMs) / 1000.0
  val sincePause = (nowMs - stateChangedMs) / 1000.0

  val frame: TuneiFrame = when (mood) {
    TuneiMood.WAKING_UP -> {
      if (sinceMood < 0.85) TuneiFrame(sprites.drowsy, 0f)
      else TuneiFrame(sprites.wave[(sinceMood * 4).toInt() % 2], 0f, showHearts = true, showStars = true)
    }
    TuneiMood.SLEEPING -> {
      if (stateChangedMs > 0L && sincePause < 1.2) {
        TuneiFrame(sprites.drowsy, 0f, isSleeping = true)
      } else {
        var idx = (t * 1.6).toInt() % 3
        if ((t / 10.0).toInt() % 3 != 0 && idx == 2) idx = 0
        TuneiFrame(sprites.sleep[idx], 0f, isSleeping = true)
      }
    }
    TuneiMood.CURIOUS -> {
      val s = if ((sinceMood * 4).toInt() % 2 == 0) sprites.curious else sprites.sit[1]
      TuneiFrame(s, 0f, showStars = true)
    }
    TuneiMood.PLAYFUL -> {
      val s = if ((sinceMood * 4.5).toInt() % 2 == 0) sprites.happy else sprites.sing
      TuneiFrame(s, 0f, showNotes = true, showHearts = true, showStars = true)
    }
    TuneiMood.LISTENING -> {
      if (anchor.isLyricsMode && progress > 0.65f) {
        // When lyrics view is active, Tunei sings into the mic!
        TuneiFrame(sprites.mic[(t * 4.5).toInt() % 2], 0f, showNotes = true, showHearts = true)
      } else {
        val cycle = t % 54.0
        when {
          cycle < 5.0 -> {
            val s = if ((t % 3.4) > 3.22) sprites.blink else sprites.sit[(t * 4.5).toInt() % 4]
            TuneiFrame(s, 0f)
          }
          cycle < 10.5 -> TuneiFrame(sprites.dj[(t * 6.0).toInt() % 4], 0f, isDJ = true, showNotes = true)
          cycle < 15.5 -> TuneiFrame(sprites.mic[(t * 4.5).toInt() % 2], 0f, showNotes = true, showHearts = true)
          cycle < 17.5 -> TuneiFrame(sprites.groom[(t * 3.2).toInt() % 2], 0f)
          cycle < 19.5 -> TuneiFrame(sprites.stretch[if (cycle >= 18.5) 1 else 0], 0f)
          cycle < 21.5 -> {
            val k = ((cycle - 19.5) / 2.0).toFloat()
            TuneiFrame(sprites.walkL[(t * 8.5).toInt() % 4], -k)
          }
          cycle < 25.5 -> {
            val k = ((cycle - 21.5) / 4.0).toFloat()
            TuneiFrame(sprites.walkR[(t * 8.5).toInt() % 4], -1f + 2f * k)
          }
          cycle < 30.0 -> TuneiFrame(sprites.guitar[(t * 5.5).toInt() % 2], 1f, showNotes = true, showStars = true)
          cycle < 34.0 -> {
            val k = ((cycle - 30.0) / 4.0).toFloat()
            TuneiFrame(sprites.walkL[(t * 8.5).toInt() % 4], 1f - 2f * k)
          }
          cycle < 38.0 -> TuneiFrame(sprites.vibe[(t * 5.0).toInt() % 2], -1f, showNotes = true, showHearts = true)
          cycle < 42.0 -> {
            val k = ((cycle - 38.0) / 4.0).toFloat()
            TuneiFrame(sprites.nyan[(t * 6.5).toInt() % 2], -1f + 2f * k, isNyan = true, showStars = true)
          }
          cycle < 44.0 -> {
            val k = ((cycle - 42.0) / 2.0).toFloat()
            TuneiFrame(sprites.walkL[(t * 8.5).toInt() % 4], 1f - k)
          }
          cycle < 48.5 -> TuneiFrame(sprites.mic[(t * 5.0).toInt() % 2], 0f, showNotes = true, showStars = true)
          cycle < 51.5 -> TuneiFrame(sprites.wave[(t * 4.0).toInt() % 2], 0f, showHearts = true)
          else -> {
            val s = if ((t * 4).toInt() % 2 == 0) sprites.sing else sprites.happy
            TuneiFrame(s, 0f, showNotes = true, showHearts = true, showStars = true)
          }
        }
      }
    }
  }

  val smoothPatrolNorm by animateFloatAsState(
    targetValue = frame.patrolNorm,
    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
    label = "tuneiPatrolNorm",
  )

  val density = LocalDensity.current
  val miniSizePx = with(density) { 92.dp.toPx() }
  val playerSizePx = with(density) { 144.dp.toPx() }
  val curSizePx = lerp(miniSizePx, playerSizePx, progress)

  val miniOverlapPx = with(density) { 15.dp.toPx() }
  val playerOverlapPx = with(density) { 22.dp.toPx() }
  val hopPx = sin(progress * PI).toFloat() * with(density) { 28.dp.toPx() }

  val miniPatrolRangePx = (startRect.width * 0.22f).coerceAtLeast(with(density) { 44.dp.toPx() })
  val playerPatrolRangePx = (endRect.width * 0.25f).coerceAtLeast(with(density) { 60.dp.toPx() })
  val patrolOffsetPx = lerp(miniPatrolRangePx, playerPatrolRangePx, progress) * smoothPatrolNorm

  val centerX = lerp(startRect.center.x, endRect.center.x, progress) + patrolOffsetPx
  val bottomY = lerp(startRect.top + miniOverlapPx, endRect.top + playerOverlapPx, progress) - hopPx

  var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
  val localLeft = (centerX - curSizePx / 2f) - overlayOrigin.x
  val localTop = (bottomY - curSizePx) - overlayOrigin.y
  val sizeDp = with(density) { curSizePx.toDp() }
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier = modifier
      .fillMaxSize()
      .onGloballyPositioned { coords ->
        if (coords.isAttached) {
          overlayOrigin = coords.boundsInRoot().topLeft
        }
      }
  ) {
    Box(
      modifier = Modifier
        .offset { IntOffset(localLeft.roundToInt(), localTop.roundToInt()) }
        .size(sizeDp)
        .clickable(
          interactionSource = interactionSource,
          indication = null,
        ) {
          anchor.triggerMood(TuneiMood.PLAYFUL, 2600L)
        }
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val sz = size.minDimension
        val unit = max(sz / 24f, 1.5f)
        val pxSize = sz.roundToInt().coerceAtLeast(1)

        // Soft grounding contact shadow
        drawOval(
          color = Color.Black.copy(alpha = 0.34f),
          topLeft = Offset(sz * 0.22f, sz * 0.90f),
          size = Size(sz * 0.56f, sz * 0.09f),
        )

        // Nyan pixel rainbow trail behind Tunei
        if (frame.isNyan) {
          val bands = listOf(
            Color(0xFFEF4444),
            Color(0xFFF97316),
            Color(0xFFFACC15),
            Color(0xFF22C55E),
            Color(0xFF3B82F6),
            Color(0xFFA855F7),
          )
          val segW = unit * 2.1f
          val baseY = sz * 0.44f
          for (colIdx in 0 until 10) {
            val sx = sz * 0.22f - colIdx * segW
            val fade = 1f - colIdx / 10f
            val wave = (sin(t * 12.0 - colIdx * 0.9) * 1.3).toInt() * unit * 0.6f
            bands.forEachIndexed { bi, col ->
              drawRect(
                color = col.copy(alpha = 0.9f * fade),
                topLeft = Offset(sx, baseY + bi * unit * 0.95f + wave),
                size = Size(segW + 0.5f, unit * 0.95f),
              )
            }
          }
        }

        // FureverDock pixel EQ bars behind DJ Tunei
        if (frame.isDJ) {
          val eqCols = listOf(
            Color(0xFFDC143C),
            Color(0xFFFF5C77),
            Color(0xFFA855F7),
            Color(0xFF3B82F6),
          )
          for (i in 0 until 11) {
            if (i in 4..6) continue
            val hBlocks = 2 + (abs(sin(t * 7.5 + i * 0.9)) * 4.5).toInt()
            val bx = sz * 0.5f - (5 - i) * unit * 1.85f
            for (b in 0 until hBlocks) {
              val by = sz * 0.64f - b * unit * 1.2f
              drawRect(
                color = eqCols[(i + b) % eqCols.size].copy(alpha = 0.85f),
                topLeft = Offset(bx, by),
                size = Size(unit * 1.35f, unit * 0.9f),
              )
            }
          }
        }

        // Crisp nearest-neighbor sprite
        drawImage(
          image = frame.sprite,
          dstSize = IntSize(pxSize, pxSize),
          filterQuality = FilterQuality.None,
        )

        val pUnit = max(sz / 48f, 1.5f)
        if (frame.isSleeping) {
          val blueZ = Color(0xFF38BDF8)
          for (idx in 0 until 2) {
            val phase = ((t * 0.55 + idx * 0.5) % 1.0).toFloat()
            val zx = sz * 0.74f + phase * pUnit * 6f
            val zy = sz * 0.28f - phase * pUnit * 10f
            val zCol = blueZ.copy(alpha = 1f - phase)
            for (px in 0 until 5) {
              drawRect(zCol, Offset(zx + px * pUnit, zy), Size(pUnit, pUnit))
              drawRect(zCol, Offset(zx + (4 - px) * pUnit, zy + px * pUnit), Size(pUnit, pUnit))
              drawRect(zCol, Offset(zx + px * pUnit, zy + 4f * pUnit), Size(pUnit, pUnit))
            }
          }
        } else {
          if (frame.showNotes) {
            val noteCols = listOf(Color(0xFF38BDF8), Color(0xFFFF5C77))
            val pts = listOf(
              2 to 0, 3 to 0, 4 to 0,
              2 to 1, 4 to 1,
              2 to 2, 2 to 3,
              0 to 4, 1 to 4, 2 to 4,
              0 to 5, 1 to 5, 2 to 5,
            )
            for (idx in 0 until 2) {
              val phase = ((t * 0.75 + idx * 0.5) % 1.0).toFloat()
              val nx = sz * (0.12f + idx * 0.70f) + sin(t * 4.0 + idx * 2.0).toFloat() * pUnit * 2f
              val ny = sz * 0.24f - phase * pUnit * 9f
              val nc = noteCols[idx].copy(alpha = 1f - phase)
              for ((px, py) in pts) {
                drawRect(nc, Offset(nx + px * pUnit, ny + py * pUnit), Size(pUnit, pUnit))
              }
            }
          }
          if (frame.showStars) {
            val gold = Color(0xFFFACC15)
            for (idx in 0 until 2) {
              val phase = ((t * 0.9 + idx * 0.5) % 1.0).toFloat()
              val sx = sz * (0.08f + idx * 0.82f)
              val sy = sz * 0.22f - phase * pUnit * 6f
              val sc = gold.copy(alpha = 1f - phase)
              drawRect(sc, Offset(sx, sy - pUnit * 2f), Size(pUnit, pUnit * 5f))
              drawRect(sc, Offset(sx - pUnit * 2f, sy), Size(pUnit * 5f, pUnit))
            }
          }
          if (frame.showHearts) {
            val heartRed = Color(0xFFEF4444)
            val phase = ((t * 0.85) % 1.0).toFloat()
            val hx = sz * 0.76f
            val hy = sz * 0.16f - phase * pUnit * 7f
            val hc = heartRed.copy(alpha = 1f - phase)
            val heartPts = listOf(
              1 to 0, 3 to 0,
              0 to 1, 1 to 1, 2 to 1, 3 to 1, 4 to 1,
              1 to 2, 2 to 2, 3 to 2, 2 to 3,
            )
            for ((px, py) in heartPts) {
              drawRect(hc, Offset(hx + px * pUnit, hy + py * pUnit), Size(pUnit, pUnit))
            }
          }
        }
      }
    }
  }
}
