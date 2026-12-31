package echo.music.iad1tya.ui.component

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import echo.music.iad1tya.MainActivity
import echo.music.iad1tya.R
import kotlin.math.PI
import kotlin.math.sin

/**
 * Shared Flixora-inspired Espresso-Obsidian & Champagne-Gold tokens matching
 * Tuneify Desktop v1.3.1 "New Year 2027".
 */
object NewYear2027Tokens {
  val Champagne = Color(0xFFF5C542)
  val WarmGold = Color(0xFFE3A62B)
  val LightGold = Color(0xFFFFE687)
  val Starlight = Color(0xFFFFF3C8)
  val Ivory = Color(0xFFFAF6EE)
  val SandGrey = Color(0xFFA39988)
  val OnGold = Color(0xFF1A1204)
  val GoldBorder = Color(0x73FFF8DC) // #FFF8DC @ 45% alpha

  // Dark Espresso-Obsidian surfaces
  val DarkSurface = Color(0xFF090806)
  val DarkSurfaceDim = Color(0xFF050403)
  val DarkSurfaceContainerLowest = Color(0xFF060504)
  val DarkSurfaceContainerLow = Color(0xFF100D09)
  val DarkSurfaceContainer = Color(0xFF15120C)
  val DarkSurfaceContainerHigh = Color(0xFF1E1A11)
  val DarkSurfaceContainerHighest = Color(0xFF272116)
  val DarkSurfaceBright = Color(0xFF322B1D)
  val DarkPrimaryContainer = Color(0xFF2A2210)
  val DarkOnPrimaryContainer = Color(0xFFFFE89E)
  val DarkSecondary = Color(0xFFC9A86A)
  val DarkTertiary = Color(0xFFFFE3A3)
  val DarkOutline = Color(0xFF2E261A)
  val DarkOutlineVariant = Color(0xFF201A11)
  val DarkCardGlass = Color(0xFF14110B)
  val DarkNavGlass = Color(0xFF120F0A)
  val DarkIndigoGlow = Color(0xFF261D0D)
  val StarburstIvory = Color(0xFFFFF2CF)

  // Light Warm-Paper surfaces
  val LightSurface = Color(0xFFFFFDF9)
  val LightSurfaceContainerLow = Color(0xFFF7F3EA)
  val LightSurfaceContainer = Color(0xFFEFE9DC)
  val LightSurfaceContainerHigh = Color(0xFFE6DEC9)
  val LightPrimary = Color(0xFF9E7100)
  val LightPrimaryContainer = Color(0xFFF6E4B0)
  val LightOnPrimaryContainer = Color(0xFF2B1E00)
  val LightOnSurface = Color(0xFF1C160C)
  val LightOnSurfaceVariant = Color(0xFF6E6350)
  val LightOutline = Color(0xFFCFC4AC)
  val LightOutlineVariant = Color(0xFFE6DEC9)

  // 135deg linear gradient #FFE687 → #F5C542 → #E3A62B
  val GoldCtaBrush = Brush.linearGradient(
    colors = listOf(LightGold, Champagne, WarmGold),
    start = Offset.Zero,
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
  )

  val ProgressGoldBrush = Brush.horizontalGradient(
    colors = listOf(WarmGold, LightGold),
  )

  fun darkRimBrush(topAlpha: Float = 0.34f, midAlpha: Float = 0.08f, bottomAlpha: Float = 0.22f) =
    Brush.verticalGradient(
      colors = listOf(
        Champagne.copy(alpha = topAlpha),
        Starlight.copy(alpha = midAlpha),
        WarmGold.copy(alpha = bottomAlpha),
      )
    )

  fun lightRimBrush() =
    Brush.verticalGradient(
      colors = listOf(
        Color.White.copy(alpha = 0.96f),
        LightPrimary.copy(alpha = 0.16f),
      )
    )
}

/** Whether the New Year 2027 espresso-gold theme & subtle effects are enabled. */
val LocalNewYear2027Effects = compositionLocalOf { true }

/** Whether the startup splash intro is currently visible (used to pause background specks). */
val LocalIntroActive = compositionLocalOf { false }

/** Actions for reopening the New Year 2027 wish modal or replaying the intro & wish. */
data class NewYear2027Actions(
  val openWish: () -> Unit = {},
  val replayIntroAndWish: () -> Unit = {},
)

val LocalNewYear2027Actions = compositionLocalOf { NewYear2027Actions() }

private const val NY2027_CHANNEL_ID = "tuneify_new_year_2027"
private const val NY2027_NOTIFICATION_ID = 202701

/** Returns true when system Reduce Motion or Battery Saver is active. */
fun isMotionReduced(context: Context): Boolean {
  return try {
    val animScale = Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.ANIMATOR_DURATION_SCALE,
      1f
    )
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    animScale == 0f || powerManager?.isPowerSaveMode == true
  } catch (_: Exception) {
    false
  }
}

/** Sends the one-time local OS notification celebrating New Year 2027. */
fun sendNewYear2027Notification(context: Context) {
  try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }

    val notificationManager =
      context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        NY2027_CHANNEL_ID,
        "New Year 2027",
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = "Seasonal Tuneify greeting & updates"
      }
      notificationManager.createNotificationChannel(channel)
    }

    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      NY2027_NOTIFICATION_ID,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val title = "Happy New Year, 2027!"
    val body = "May this new year be very happy for you — filled with laughter, good health, unforgettable music, and brighter moments every single day. — Tuneify"

    val notification = NotificationCompat.Builder(context, NY2027_CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_tuneify_logo)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    NotificationManagerCompat.from(context).notify(NY2027_NOTIFICATION_ID, notification)
  } catch (_: SecurityException) {
    // Permission declined — skip silently.
  } catch (_: Exception) {
    // Notification delivery is best-effort.
  }
}

private data class StarlightDustSpec(
  val x: Float,
  val y: Float,
  val speed: Float,
  val radiusDp: Float,
  val phase: Float,
)

private val StarlightDustParticles = listOf(
  StarlightDustSpec(0.06f, 0.12f, 0.016f, 1.5f, 0.2f),
  StarlightDustSpec(0.15f, 0.48f, 0.012f, 1.2f, 1.3f),
  StarlightDustSpec(0.24f, 0.80f, 0.019f, 1.7f, 2.1f),
  StarlightDustSpec(0.34f, 0.26f, 0.014f, 1.2f, 3.0f),
  StarlightDustSpec(0.44f, 0.64f, 0.017f, 1.4f, 4.2f),
  StarlightDustSpec(0.55f, 0.16f, 0.011f, 1.1f, 0.8f),
  StarlightDustSpec(0.64f, 0.72f, 0.020f, 1.6f, 2.7f),
  StarlightDustSpec(0.73f, 0.34f, 0.015f, 1.3f, 3.6f),
  StarlightDustSpec(0.82f, 0.88f, 0.013f, 1.4f, 1.7f),
  StarlightDustSpec(0.91f, 0.22f, 0.018f, 1.6f, 4.9f),
)

/**
 * Sparse gentle drifting champagne-gold starlight specks.
 * Paused automatically when Reduce Motion / battery saver is on, during splash, or when disabled.
 */
@Composable
fun StarlightDustLayer(
  modifier: Modifier = Modifier,
  isDark: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f,
) {
  val enabled = LocalNewYear2027Effects.current
  val introActive = LocalIntroActive.current
  val context = LocalContext.current
  val reduceMotion = remember(context) { isMotionReduced(context) }

  if (!enabled || introActive || reduceMotion) return

  var timeNanos by remember { mutableLongStateOf(0L) }
  LaunchedEffect(Unit) {
    val startNanos = withFrameNanos { it }
    while (true) {
      withFrameNanos { now ->
        timeNanos = now - startNanos
      }
    }
  }

  val alphaScale = if (isDark) 1.0f else 0.28f

  Canvas(modifier = modifier.fillMaxSize()) {
    val t = timeNanos / 1_000_000_000.0
    for (pt in StarlightDustParticles) {
      val yNorm = (((pt.y + t * pt.speed) % 1.08) - 0.04).toFloat()
      val xDrift = (sin(t * 0.55 + pt.phase) * 0.012).toFloat()
      val cx = (pt.x + xDrift) * size.width
      val cy = yNorm * size.height
      val twinkle = (0.38 + 0.62 * sin(t * 1.5 + pt.phase)).toFloat()
      drawCircle(
        color = NewYear2027Tokens.Starlight.copy(alpha = 0.24f * twinkle * alphaScale),
        radius = pt.radiusDp.dp.toPx(),
        center = Offset(cx, cy),
      )
    }
  }
}

/** Centered transparent PNG 3D champagne-gold foil "2027" balloons. */
@Composable
fun NewYear2027FoilBadge(
  height: Dp,
  modifier: Modifier = Modifier,
) {
  val width = height * 2.30f
  Image(
    painter = painterResource(R.drawable.ny2027_foil),
    contentDescription = "2027",
    contentScale = ContentScale.Fit,
    modifier = modifier.size(width = width, height = height),
  )
}

/** Signature Flixora champagne-gold gradient CTA pill button. */
@Composable
fun GoldCtaButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 44.dp,
  fullWidth: Boolean = false,
  horizontalPadding: Dp = 18.dp,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.96f else 1f,
    animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
    label = "goldCtaScale",
  )
  val shape = CircleShape

  Box(
    modifier = modifier
      .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
      .height(height)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .shadow(
        elevation = 10.dp,
        shape = shape,
        clip = false,
        ambientColor = NewYear2027Tokens.Champagne.copy(alpha = 0.28f),
        spotColor = NewYear2027Tokens.Champagne.copy(alpha = 0.30f),
      )
      .clip(shape)
      .background(brush = NewYear2027Tokens.GoldCtaBrush, shape = shape)
      .border(width = 1.dp, color = NewYear2027Tokens.GoldBorder, shape = shape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
      )
      .padding(horizontal = horizontalPadding),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (leadingIcon != null) {
        leadingIcon()
      }
      Text(
        text = text,
        color = NewYear2027Tokens.OnGold,
        fontSize = 13.5.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/** Sleek compact "★ 2027" gold pill button for the top app bar far right. */
@Composable
fun NewYear2027TopPill(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.94f else 1f,
    animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
    label = "nyTopPillScale",
  )

  val bg = if (isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.14f)
           else NewYear2027Tokens.LightPrimaryContainer
  val rim = if (isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.38f)
            else NewYear2027Tokens.LightPrimary.copy(alpha = 0.42f)
  val iconTint = if (isDark) NewYear2027Tokens.Champagne else NewYear2027Tokens.LightPrimary
  val labelTint = if (isDark) NewYear2027Tokens.Starlight else NewYear2027Tokens.LightOnPrimaryContainer

  Box(
    modifier = modifier
      .height(32.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(CircleShape)
      .background(bg, CircleShape)
      .border(1.dp, rim, CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
      )
      .padding(horizontal = 11.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.AutoAwesome,
        contentDescription = "Open New Year 2027 greeting",
        tint = iconTint,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = "2027",
        color = labelTint,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        maxLines = 1,
      )
    }
  }
}

/**
 * Floating espresso-gold New Year 2027 wish modal with spring scale/rise entrance.
 */
@Composable
fun NewYear2027WishDialog(
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val reduceMotion = remember(context) { isMotionReduced(context) }
  val enter = remember { Animatable(if (reduceMotion) 1f else 0f) }

  LaunchedEffect(Unit) {
    if (!reduceMotion) {
      enter.animateTo(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
      )
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xB8060504).copy(alpha = 0.72f * enter.value.coerceIn(0f, 1f)))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        )
        .padding(horizontal = 22.dp),
      contentAlignment = Alignment.Center,
    ) {
      val cardShape = RoundedCornerShape(24.dp)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer {
            val e = enter.value
            alpha = e.coerceIn(0f, 1f)
            val s = 0.90f + 0.10f * e
            scaleX = s
            scaleY = s
            translationY = (1f - e.coerceIn(0f, 1f)) * 18.dp.toPx()
          }
          .shadow(
            elevation = 28.dp,
            shape = cardShape,
            clip = false,
            ambientColor = Color.Black,
            spotColor = Color.Black,
          )
          .clip(cardShape)
          .background(NewYear2027Tokens.DarkCardGlass, cardShape)
          .drawBehind {
            drawRect(
              brush = Brush.radialGradient(
                colors = listOf(
                  NewYear2027Tokens.Champagne.copy(alpha = 0.18f),
                  Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.16f),
                radius = size.width * 0.62f,
              )
            )
          }
          .border(1.dp, NewYear2027Tokens.Champagne.copy(alpha = 0.34f), cardShape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          )
          .padding(PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)),
      ) {
        // Close X button
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .size(32.dp)
            .clip(CircleShape)
            .background(Color(0x14FFFFFF))
            .border(1.dp, Color(0x24FFFFFF), CircleShape)
            .clickable(onClick = onDismiss),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close wish popup",
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(16.dp),
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NewYear2027FoilBadge(height = 84.dp)

          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(NewYear2027Tokens.Champagne.copy(alpha = 0.14f))
              .border(1.dp, NewYear2027Tokens.Champagne.copy(alpha = 0.38f), CircleShape)
              .padding(horizontal = 14.dp, vertical = 4.dp),
          ) {
            Text(
              text = "WISHING YOU JOY",
              color = NewYear2027Tokens.Champagne,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.4.sp,
            )
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Happy New Year,",
              color = Color.White,
              fontSize = 23.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.4).sp,
            )
            Text(
              text = "2027!",
              color = NewYear2027Tokens.Champagne,
              fontSize = 23.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = (-0.4).sp,
            )
          }

          Text(
            text = "May this new year be very happy for you — filled with laughter, good health, unforgettable music, and brighter moments every single day.",
            color = NewYear2027Tokens.Ivory.copy(alpha = 0.78f),
            fontSize = 14.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
          )

          Spacer(Modifier.height(6.dp))

          GoldCtaButton(
            text = "Cheers to 2027 · Start Listening",
            onClick = onDismiss,
            height = 46.dp,
            fullWidth = true,
          )
        }
      }
    }
  }
}
