package echo.music.iad1tya.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

private const val INTRO_WAVE_END = 0.72f
private const val INTRO_MORPH_END = 1.48f
private const val INTRO_TOTAL = 2.12f

private fun easeOutCubic(t: Float): Float {
  val u = 1f - t.coerceIn(0f, 1f)
  return 1f - u * u * u
}

private fun easeInOutCubic(t: Float): Float {
  val x = t.coerceIn(0f, 1f)
  return if (x < 0.5f) 4f * x * x * x else {
    val u = -2f * x + 2f
    1f - (u * u * u) / 2f
  }
}

/**
 * Minimalistic GPU-accelerated opening intro overlay:
 * 1. Flowing music wave lines + 5 pulsing waveform capsules
 * 2. Smooth morph/converge into the crisp "tuneify" wordmark
 * 3. Gentle dissolve fade revealing the live Home screen underneath
 */
@Composable
fun TuneifyIntroOverlay(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier
) {
  var elapsed by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(Unit) {
    val startNanos = withFrameNanos { it }
    while (true) {
      val nowNanos = withFrameNanos { it }
      elapsed = (nowNanos - startNanos) / 1_000_000_000f
      if (elapsed >= INTRO_TOTAL) {
        onFinished()
        break
      }
    }
  }

  val dissolveT = ((elapsed - INTRO_MORPH_END) / (INTRO_TOTAL - INTRO_MORPH_END)).coerceIn(0f, 1f)
  val overlayAlpha = 1f - easeInOutCubic(dissolveT)
  val overlayScale = 1f + 0.035f * easeOutCubic(dissolveT)

  val waveEnter = easeOutCubic(elapsed / 0.30f)
  val morphT = easeInOutCubic((elapsed - INTRO_WAVE_END) / (INTRO_MORPH_END - INTRO_WAVE_END))
  val waveAlpha = waveEnter * (1f - ((morphT - 0.10f) / 0.68f).coerceIn(0f, 1f))

  val textT = easeOutCubic((elapsed - (INTRO_WAVE_END + 0.14f)) / 0.56f)
  val textAlpha = (textT * 1.15f).coerceIn(0f, 1f)
  val textTracking = (10f * (1f - textT) - 0.8f * textT).sp
  val textOffsetY = (14f * (1f - textT))
  val textScale = 0.92f + 0.08f * textT
  val glowAlpha = waveEnter * 0.24f * (1f - dissolveT * 0.85f)

  Box(
    modifier = modifier
      .fillMaxSize()
      .graphicsLayer { alpha = overlayAlpha }
      .background(Color(0xFF050506))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onFinished
      ),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f

      if (glowAlpha > 0.005f) {
        val r = size.minDimension * 0.42f
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFFDC143C).copy(alpha = glowAlpha * 0.58f),
              Color.White.copy(alpha = glowAlpha * 0.16f),
              Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = r
          )
        )
      }

      if (waveAlpha > 0.005f) {
        val span = 240.dp.toPx() * (1f - 0.36f * morphT)
        val startX = cx - span / 2f
        val steps = 64
        for (line in 0 until 3) {
          val phase = elapsed * 5.2f + line * 1.15f
          val ampBase = (24 - line * 6).dp.toPx()
          val amp = ampBase * waveEnter * (1f - morphT)
          val lineAlpha = waveAlpha * (0.95f - line * 0.26f)
          val col = if (line == 1) Color(0xFFFF3358).copy(alpha = lineAlpha * 0.85f)
                    else Color.White.copy(alpha = lineAlpha)
          val path = Path()
          for (i in 0..steps) {
            val u = i.toFloat() / steps
            val envRaw = sin(u * PI).toFloat()
            val env = envRaw * envRaw
            val freq = 3.2f + line * 0.6f
            val yOff = sin(u * PI.toFloat() * freq - phase) * amp * env
            val x = startX + u * span
            val y = cy + yOff
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
          }
          drawPath(
            path = path,
            color = col,
            style = Stroke(width = (2.4f - line * 0.45f).dp.toPx(), cap = StrokeCap.Round)
          )
        }

        val barWeights = floatArrayOf(0.38f, 0.70f, 1.0f, 0.70f, 0.38f)
        val barSpacing = (13.dp.toPx() + 28.dp.toPx() * morphT)
        val barW = 4.6.dp.toPx() * (1f - 0.35f * morphT)
        for (i in 0 until 5) {
          val bx = cx + (i - 2) * barSpacing - barW / 2f
          val osc = (0.76f + 0.24f * sin(elapsed * 7.5f + i * 0.85f))
          val bh = (46.dp.toPx() * barWeights[i] * osc * waveEnter * (1f - 0.88f * morphT)).coerceAtLeast(2.dp.toPx())
          val by = cy - bh / 2f
          val barCol = if (i == 2) Color(0xFFFF3358).copy(alpha = waveAlpha) else Color.White.copy(alpha = waveAlpha)
          drawRoundRect(
            color = barCol,
            topLeft = Offset(bx, by),
            size = Size(barW, bh),
            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
          )
        }
      }
    }

    if (textAlpha > 0.005f) {
      Text(
        text = "tuneify",
        color = Color.White,
        fontSize = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = textTracking,
        modifier = Modifier.graphicsLayer {
          alpha = textAlpha
          translationY = textOffsetY.dp.toPx()
          scaleX = textScale * overlayScale
          scaleY = textScale * overlayScale
        }
      )
    }
  }
}
