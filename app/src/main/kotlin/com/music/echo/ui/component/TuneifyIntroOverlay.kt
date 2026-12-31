package echo.music.iad1tya.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.theme.AlataFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val INTRO_ENTER_END = 0.62f
private const val INTRO_SWAP_AT = 1.10f
private const val INTRO_SWAP_DUR = 0.72f
private const val INTRO_HOLD_END = 2.85f
private const val INTRO_TOTAL = 3.45f
private const val INTRO_TOTAL_MS = 3450

private fun clamp01(x: Float): Float = x.coerceIn(0f, 1f)

private fun easeOutQuint(t: Float): Float {
  val u = 1f - clamp01(t)
  return 1f - u * u * u * u * u
}

private fun easeInCubic(t: Float): Float {
  val x = clamp01(t)
  return x * x * x
}

private fun easeInOutCubic(t: Float): Float {
  val x = clamp01(t)
  return if (x < 0.5f) {
    4f * x * x * x
  } else {
    val u = -2f * x + 2f
    1f - (u * u * u) / 2f
  }
}

private fun easeOutBack(t: Float): Float {
  val x = clamp01(t)
  val c1 = 1.55f
  val c3 = c1 + 1f
  val u = x - 1f
  return 1f + c3 * u * u * u + c1 * u * u
}

private data class IntroSpark(
  val vx: Float,
  val vy: Float,
  val radiusDp: Float,
  val silver: Boolean,
)

private val IntroSparks: List<IntroSpark> = List(26) { i ->
  val ang = i * (2.0 * PI / 26.0)
  val spd = 95f + (i % 5) * 38f
  IntroSpark(
    vx = (cos(ang) * spd).toFloat(),
    vy = (sin(ang) * spd).toFloat() - 48f,
    radiusDp = 2.0f + (i % 3) * 1.25f,
    silver = i % 2 == 0,
  )
}

/**
 * Silky 60fps GPU-friendly New Year 2026 → 2027 foil balloon splash overlay.
 *
 * - Keeps "202" rock-solid in place with a continuous gentle vertical float.
 * - Animates ONLY the trailing digit: silver "6" anticipates, lifts/rotates/scales/fades out
 *   while releasing silver + gold spark particles, and gold "7" springs into the exact same slot.
 * - Displays the original Tuneify 5-bar waveform logo + lowercase "tuneify" wordmark in Alata,
 *   subtle "— HAPPY NEW YEAR —" caption, and "TAP TO SKIP".
 * - Uses only GPU graphicsLayer transforms (translation/rotation/scale/alpha) and simple circles
 *   on Canvas — no expensive per-frame Oklab/blur shaders.
 */
@Composable
fun TuneifyIntroOverlay(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val reduceMotion = remember(context) { isMotionReduced(context) }
  val progress = remember { Animatable(0f) }

  LaunchedEffect(reduceMotion) {
    if (reduceMotion) {
      onFinished()
      return@LaunchedEffect
    }
    // Let the first two cold-start frames settle so the animation begins smoothly without jank.
    withFrameNanos { }
    withFrameNanos { }
    progress.animateTo(
      targetValue = INTRO_TOTAL,
      animationSpec = tween(durationMillis = INTRO_TOTAL_MS, easing = LinearEasing),
    )
    onFinished()
  }

  if (reduceMotion) return

  val interactionSource = remember { MutableInteractionSource() }

  // Proportional dimensions matching the composed ny2027_foil.png (737×320), scaled for mobile
  val stageH = 112.dp
  val w202 = 191.dp
  val hDigit = 102.dp
  val w6 = 67.dp
  val w7 = 66.dp
  val digitGap = 2.dp

  val champagne = NewYear2027Tokens.Champagne
  val starlight = NewYear2027Tokens.Starlight
  val indigoGlow = NewYear2027Tokens.DarkIndigoGlow
  val silverSparkColor = Color(0xFFE1E8F4)

  Box(
    modifier = modifier
      .fillMaxSize()
      .graphicsLayer {
        val elapsed = progress.value
        val dissolveT = easeInOutCubic(clamp01((elapsed - INTRO_HOLD_END) / (INTRO_TOTAL - INTRO_HOLD_END)))
        alpha = 1f - dissolveT
        compositingStrategy = CompositingStrategy.Offscreen
      }
      .background(NewYear2027Tokens.DarkSurface)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onFinished,
      ),
    contentAlignment = Alignment.Center,
  ) {
    // Fast non-Oklab radial backdrop bloom + targeted 4th-digit shimmer + 6 → 7 foil sparks
    Canvas(modifier = Modifier.fillMaxSize()) {
      val elapsed = progress.value
      val enterT = easeOutQuint(clamp01(elapsed / INTRO_ENTER_END))
      val dissolveT = easeInOutCubic(clamp01((elapsed - INTRO_HOLD_END) / (INTRO_TOTAL - INTRO_HOLD_END)))
      val overlayAlpha = 1f - dissolveT
      val swapT = clamp01((elapsed - INTRO_SWAP_AT) / INTRO_SWAP_DUR)

      val cx = size.width / 2f
      val cy = size.height / 2f

      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(
            champagne.copy(alpha = 0.16f * enterT.coerceAtLeast(0.4f) * overlayAlpha),
            indigoGlow.copy(alpha = 0.22f * overlayAlpha),
            Color.Transparent,
          ),
          center = Offset(cx, cy * 0.88f),
          radius = size.minDimension * 0.65f,
        )
      )

      // Origin centered over the 4th digit slot ("6" → "7")
      val totalW = (w202 + digitGap + w6).toPx()
      val digitOffsetX = (totalW / 2f) - (w6.toPx() * 0.48f)
      val originX = cx + digitOffsetX
      val originY = cy - 30.dp.toPx()

      // Subtle warm golden bloom pulse behind the 4th digit as "7" locks in
      if (swapT > 0.08f) {
        val u = clamp01((swapT - 0.08f) / 0.85f)
        val popBloom = sin(u * PI).toFloat() * 0.44f
        if (popBloom > 0.01f) {
          val rPx = 92.dp.toPx()
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                starlight.copy(alpha = popBloom * overlayAlpha),
                champagne.copy(alpha = popBloom * 0.55f * overlayAlpha),
                Color.Transparent,
              ),
              center = Offset(originX, originY),
              radius = rPx,
            ),
            radius = rPx,
            center = Offset(originX, originY),
          )
        }
      }

      // Delicate silver & gold foil dust radiating gently off "6" as it transitions into "7"
      if (elapsed > INTRO_SWAP_AT && elapsed < INTRO_SWAP_AT + 1.35f) {
        val pt = elapsed - INTRO_SWAP_AT
        val fadeRaw = 1f - clamp01(pt / 1.35f)
        val fade = fadeRaw * fadeRaw * overlayAlpha
        for (sp in IntroSparks) {
          val px = originX + sp.vx * pt * density * 0.62f
          val py = originY + (sp.vy * pt + 150f * pt * pt) * density * 0.62f
          val col = if (sp.silver) {
            silverSparkColor.copy(alpha = 0.85f * fade)
          } else {
            champagne.copy(alpha = 0.88f * fade)
          }
          drawCircle(
            color = col,
            radius = sp.radiusDp.dp.toPx(),
            center = Offset(px, py),
          )
        }
      }
    }

    // Center Stage: Balloon Row + Original Clean Tuneify Brand Lockup
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(22.dp),
      modifier = Modifier.graphicsLayer {
        val elapsed = progress.value
        val enterT = easeOutQuint(clamp01(elapsed / INTRO_ENTER_END))
        val dissolveT = easeInOutCubic(clamp01((elapsed - INTRO_HOLD_END) / (INTRO_TOTAL - INTRO_HOLD_END)))
        val stageScale = (0.92f + 0.08f * enterT) * (1f + 0.03f * dissolveT)
        scaleX = stageScale
        scaleY = stageScale
      },
    ) {
      // Balloon row: "202" stays rock-solid; slot 4 seamlessly swaps "6" → "7"
      Row(
        modifier = Modifier
          .height(stageH)
          .graphicsLayer {
            val elapsed = progress.value
            translationY = (sin(elapsed * 2.4f) * 3.8f).dp.toPx()
          },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(digitGap),
      ) {
        Image(
          painter = painterResource(R.drawable.ny_202),
          contentDescription = "202",
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .size(width = w202, height = stageH)
            .graphicsLayer {
              val elapsed = progress.value
              val enterT = easeOutQuint(clamp01(elapsed / INTRO_ENTER_END))
              alpha = enterT
            },
        )

        // Overlapping 4th digit slot so silver "6" and gold "7" occupy the EXACT same slot
        Box(
          modifier = Modifier.size(width = w6, height = stageH),
          contentAlignment = Alignment.Center,
        ) {
          // Silver "6": steady -> brief anticipation -> lifts/rotates/scales/fades out
          Image(
            painter = painterResource(R.drawable.ny_6),
            contentDescription = "6",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .size(width = w6, height = hDigit)
              .graphicsLayer {
                val elapsed = progress.value
                val enterT = easeOutQuint(clamp01(elapsed / INTRO_ENTER_END))
                val swapT = clamp01((elapsed - INTRO_SWAP_AT) / INTRO_SWAP_DUR)
                val outT = easeInCubic(clamp01(swapT / 0.62f))
                val antT = if (elapsed >= INTRO_SWAP_AT) 1f else clamp01((elapsed - (INTRO_SWAP_AT - 0.18f)) / 0.18f)

                alpha = (enterT * (1f - outT)).coerceIn(0f, 1f)
                val s = (0.90f + 0.10f * enterT) * (1f + 0.07f * antT * (1f - outT) - 0.24f * outT)
                scaleX = s
                scaleY = s
                translationY = (-outT * 44f - antT * 4f * (1f - outT)).dp.toPx()
                rotationZ = outT * 28f + antT * 4f * (1f - outT)
              },
          )

          // Gold "7": overlaps right behind "6" lifting away, springs smoothly into place
          Image(
            painter = painterResource(R.drawable.ny_7),
            contentDescription = "7",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .size(width = w7, height = hDigit)
              .graphicsLayer {
                val elapsed = progress.value
                val swapT = clamp01((elapsed - INTRO_SWAP_AT) / INTRO_SWAP_DUR)
                val inRaw = clamp01((swapT - 0.16f) / 0.84f)
                val inEase = easeOutBack(inRaw)
                val inAlpha = easeOutQuint(clamp01(inRaw * 1.45f))

                alpha = inAlpha.coerceIn(0f, 1f)
                val s = 0.56f + 0.44f * inEase
                scaleX = s
                scaleY = s
                translationY = ((1f - inEase) * 48f).dp.toPx()
                rotationZ = (1f - easeOutQuint(inRaw)) * -20f
              },
          )
        }
      }

      // ORIGINAL Tuneify waveform logo + lowercase "tuneify" wordmark in Alata (clean, untouched)
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.graphicsLayer {
          val elapsed = progress.value
          val brandT = easeOutQuint(clamp01((elapsed - 0.35f) / 0.72f))
          alpha = brandT
          translationY = ((1f - brandT) * 14f).dp.toPx()
        },
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_tuneify_logo),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp),
          )
          Text(
            text = "tuneify",
            fontFamily = AlataFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 34.sp,
            letterSpacing = (-0.4).sp,
            color = Color.White,
          )
        }

        // Subtle "— HAPPY NEW YEAR —" caption once "7" clicks into place
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.graphicsLayer {
            val elapsed = progress.value
            alpha = easeOutQuint(clamp01((elapsed - (INTRO_SWAP_AT + 0.34f)) / 0.55f))
          },
        ) {
          Box(
            modifier = Modifier
              .width(22.dp)
              .height(1.dp)
              .background(champagne.copy(alpha = 0.5f))
          )
          Text(
            text = "HAPPY NEW YEAR",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.2.sp,
            color = champagne.copy(alpha = 0.90f),
          )
          Box(
            modifier = Modifier
              .width(22.dp)
              .height(1.dp)
              .background(champagne.copy(alpha = 0.5f))
          )
        }
      }
    }

    // Bottom hint
    Text(
      text = "TAP TO SKIP",
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      letterSpacing = 2.6.sp,
      color = Color.White.copy(alpha = 0.36f),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 36.dp),
    )
  }
}
