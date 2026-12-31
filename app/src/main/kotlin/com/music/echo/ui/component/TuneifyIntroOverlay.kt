package echo.music.iad1tya.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
private const val INTRO_TOTAL = 2.08f
private const val INTRO_TOTAL_MS = 2080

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
 * GPU-accelerated opening intro overlay with zero per-frame recomposition or allocations:
 * - Pre-allocated paths, strokes, and cached radial glow brush in drawWithCache
 * - All animation state reads happen strictly in draw/graphicsLayer phases
 * - Smooth dissolve reveal into the Home screen underneath
 */
@Composable
fun TuneifyIntroOverlay(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier
) {
  val progress = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    // Let the first two cold-start frames settle so the animation starts smoothly without jank.
    withFrameNanos { }
    withFrameNanos { }
    progress.animateTo(
      targetValue = INTRO_TOTAL,
      animationSpec = tween(durationMillis = INTRO_TOTAL_MS, easing = LinearEasing)
    )
    onFinished()
  }

  val wavePaths = remember { Array(3) { Path() } }
  val barWeights = remember { floatArrayOf(0.38f, 0.70f, 1.0f, 0.70f, 0.38f) }
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier = modifier
      .fillMaxSize()
      .graphicsLayer {
        val elapsed = progress.value
        val dissolveT = ((elapsed - INTRO_MORPH_END) / (INTRO_TOTAL - INTRO_MORPH_END)).coerceIn(0f, 1f)
        alpha = 1f - easeInOutCubic(dissolveT)
        compositingStrategy = CompositingStrategy.Offscreen
      }
      .background(Color(0xFF050506))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onFinished
      ),
    contentAlignment = Alignment.Center
  ) {
    Spacer(
      modifier = Modifier
        .fillMaxSize()
        .drawWithCache {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val glowRadius = size.minDimension * 0.42f
          val glowBrush = Brush.radialGradient(
            colors = listOf(
              Color(0xFFDC143C).copy(alpha = 0.58f),
              Color.White.copy(alpha = 0.16f),
              Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = glowRadius
          )
          val strokes = Array(3) { line ->
            Stroke(width = (2.4f - line * 0.45f).dp.toPx(), cap = StrokeCap.Round)
          }
          val baseSpan = 240.dp.toPx()
          val baseBarSpacing = 13.dp.toPx()
          val morphBarSpacing = 28.dp.toPx()
          val baseBarW = 4.6.dp.toPx()
          val maxBarH = 46.dp.toPx()
          val minBarH = 2.dp.toPx()
          val ampBases = FloatArray(3) { line -> (24 - line * 6).dp.toPx() }
          val steps = 48
          val crimson = Color(0xFFFF3358)

          onDrawBehind {
            val elapsed = progress.value
            val dissolveT = ((elapsed - INTRO_MORPH_END) / (INTRO_TOTAL - INTRO_MORPH_END)).coerceIn(0f, 1f)
            val waveEnter = easeOutCubic(elapsed / 0.30f)
            val morphT = easeInOutCubic((elapsed - INTRO_WAVE_END) / (INTRO_MORPH_END - INTRO_WAVE_END))
            val waveAlpha = waveEnter * (1f - ((morphT - 0.10f) / 0.68f).coerceIn(0f, 1f))
            val glowAlpha = waveEnter * 0.24f * (1f - dissolveT * 0.85f)

            if (glowAlpha > 0.005f) {
              drawRect(brush = glowBrush, alpha = glowAlpha)
            }

            if (waveAlpha > 0.005f) {
              val span = baseSpan * (1f - 0.36f * morphT)
              val startX = cx - span / 2f
              val ampFactor = waveEnter * (1f - morphT)

              for (line in 0 until 3) {
                val path = wavePaths[line]
                path.rewind()
                val phase = elapsed * 5.2f + line * 1.15f
                val amp = ampBases[line] * ampFactor
                val freq = 3.2f + line * 0.6f
                val lineAlpha = waveAlpha * (0.95f - line * 0.26f)
                val col = if (line == 1) crimson.copy(alpha = lineAlpha * 0.85f)
                          else Color.White.copy(alpha = lineAlpha)

                for (i in 0..steps) {
                  val u = i.toFloat() / steps
                  val envRaw = sin(u * PI).toFloat()
                  val env = envRaw * envRaw
                  val yOff = sin(u * PI.toFloat() * freq - phase) * amp * env
                  val x = startX + u * span
                  val y = cy + yOff
                  if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path = path, color = col, style = strokes[line])
              }

              val barSpacing = baseBarSpacing + morphBarSpacing * morphT
              val barW = baseBarW * (1f - 0.35f * morphT)
              val barCorner = CornerRadius(barW / 2f, barW / 2f)
              val barHeightScale = waveEnter * (1f - 0.88f * morphT)

              for (i in 0 until 5) {
                val bx = cx + (i - 2) * barSpacing - barW / 2f
                val osc = 0.76f + 0.24f * sin(elapsed * 7.5f + i * 0.85f)
                val bh = (maxBarH * barWeights[i] * osc * barHeightScale).coerceAtLeast(minBarH)
                val by = cy - bh / 2f
                val barCol = if (i == 2) crimson.copy(alpha = waveAlpha) else Color.White.copy(alpha = waveAlpha)
                drawRoundRect(
                  color = barCol,
                  topLeft = Offset(bx, by),
                  size = Size(barW, bh),
                  cornerRadius = barCorner
                )
              }
            }
          }
        }
    )

    Text(
      text = "tuneify",
      color = Color.White,
      fontSize = 44.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = (-0.8).sp,
      modifier = Modifier.graphicsLayer {
        val elapsed = progress.value
        val dissolveT = ((elapsed - INTRO_MORPH_END) / (INTRO_TOTAL - INTRO_MORPH_END)).coerceIn(0f, 1f)
        val overlayScale = 1f + 0.035f * easeOutCubic(dissolveT)
        val textT = easeOutCubic((elapsed - (INTRO_WAVE_END + 0.14f)) / 0.56f)
        alpha = (textT * 1.15f).coerceIn(0f, 1f)
        translationY = (14f * (1f - textT)).dp.toPx()
        val s = (0.92f + 0.08f * textT) * overlayScale
        scaleX = s
        scaleY = s
      }
    )
  }
}
