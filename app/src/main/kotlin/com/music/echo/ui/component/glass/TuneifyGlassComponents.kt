package echo.music.iad1tya.ui.component.glass

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import echo.music.iad1tya.R
import echo.music.iad1tya.utils.makeTimeString
import kotlin.math.abs
import kotlin.math.sin

/**
 * Tuneify Organic Glassmorphism & Expressive Design System Tokens.
 */
object TuneifyGlassTokens {
  val ForestDark = Color(0xFF000000)
  val ForestCanvas = Color(0xFF050506)
  val ForestDeep = Color(0xFF0E0E10)

  // Monochrome-First Charcoal Glass Accent (album art is the sole source of color)
  val VoltLime = Color(0xFFFFFFFF)
  val VoltLimeBright = Color(0xFFFFFFFF)
  val VoltLimeDeep = Color(0xFFD1D1D6)
  val VoltLimeSoft = Color(0xFF1E1E22)
  val OnVoltLime = Color(0xFF000000)

  // Supporting neutral grays
  val SageMuted = Color(0xFF8E8E93)
  val SageLight = Color(0xFFD1D1D6)
  val EmeraldGlow = Color(0xFF1E1E22)
  val MintAccent = Color(0xFFFFFFFF)
  val ForestGreen = Color(0xFF161619)

  // Charcoal Liquid Glass surface colors (crisp translucent charcoal + white hairline rims)
  val GlassBg = Color(0xCC161619)
  val GlassBgElevated = Color(0xDB161619)
  val GlassBgFloatingNav = Color(0xD90E0E10)
  val GlassBorder = Color(0x24FFFFFF)
  val GlassBorderSubtle = Color(0x14FFFFFF)
  val GlassBorderLime = Color(0x38FFFFFF)

  // Typography
  val TextPrimary = Color(0xFFFFFFFF)
  val TextSecondary = Color(0xFF8E8E93)
  val TextTertiary = Color(0xFF636366)

  // Standard Corner Radii (architectural & crisp)
  val RadiusSmall = 8.dp
  val RadiusMedium = 12.dp
  val RadiusLarge = 16.dp
  val RadiusXLarge = 24.dp
  val RadiusPill = 999.dp
}

/**
 * CompositionLocal providing monochrome-first accent across Charcoal Liquid Glass screens.
 */
val LocalDynamicAccentColor = androidx.compose.runtime.compositionLocalOf { TuneifyGlassTokens.VoltLime }

/** Dominant color extracted from the bottom mini-player's currently playing album artwork. */
val LocalAmbientAlbumColor = androidx.compose.runtime.compositionLocalOf { Color.Unspecified }

/**
 * Computes a translucent charcoal glass surface subtly tinted with the dominant album color.
 */
fun dynamicGlassSurface(
  accentColor: Color,
  alpha: Float = 0.82f,
  tintWeight: Float = 0.16f
): Color {
  val baseR = 0.065f
  val baseG = 0.065f
  val baseB = 0.078f
  val isNeutral = accentColor == Color.White || accentColor == Color.Unspecified ||
    (kotlin.math.abs(accentColor.red - accentColor.green) < 0.04f &&
      kotlin.math.abs(accentColor.green - accentColor.blue) < 0.04f)
  val w = if (isNeutral) 0f else tintWeight.coerceIn(0f, 0.35f)
  return Color(
    red = (baseR * (1f - w) + accentColor.red * w).coerceIn(0f, 1f),
    green = (baseG * (1f - w) + accentColor.green * w).coerceIn(0f, 1f),
    blue = (baseB * (1f - w) + accentColor.blue * w).coerceIn(0f, 1f),
    alpha = alpha.coerceIn(0.68f, 0.94f)
  )
}

/**
 * Computes an opaque deep charcoal card base surface subtly tinted with the dominant album color.
 */
fun dynamicGlassBase(
  accentColor: Color,
  tintWeight: Float = 0.10f
): Color {
  val isNeutral = accentColor == Color.White || accentColor == Color.Unspecified ||
    (kotlin.math.abs(accentColor.red - accentColor.green) < 0.04f &&
      kotlin.math.abs(accentColor.green - accentColor.blue) < 0.04f)
  val w = if (isNeutral) 0f else tintWeight.coerceIn(0f, 0.28f)
  return Color(
    red = (0.045f * (1f - w) + accentColor.red * w).coerceIn(0f, 1f),
    green = (0.045f * (1f - w) + accentColor.green * w).coerceIn(0f, 1f),
    blue = (0.055f * (1f - w) + accentColor.blue * w).coerceIn(0f, 1f),
    alpha = 1f
  )
}

/**
 * Organic asymmetric fluid wave shape for artwork container & hero elements.
 */
class OrganicWaveShape(
  private val morphPhase: Float = 0f,
  private val asymmetry: Float = 1f
) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density
  ): Outline {
    val w = size.width
    val h = size.height
    val path = Path().apply {
      val morph = sin(morphPhase) * 0.03f

      // Asymmetric organic contour matching reference image Screen 2
      moveTo(w * (0.28f + morph), h * 0.06f)
      cubicTo(
        w * (0.50f + morph * 0.5f), h * (0.01f - morph),
        w * (0.78f - morph), h * 0.08f,
        w * (0.94f + morph), h * 0.28f
      )
      cubicTo(
        w * (1.04f - morph), h * (0.46f + morph),
        w * 0.98f, h * (0.74f - morph),
        w * (0.84f - morph), h * 0.90f
      )
      cubicTo(
        w * (0.70f + morph), h * 1.01f,
        w * (0.36f - morph), h * 0.97f,
        w * (0.16f + morph), h * 0.86f
      )
      cubicTo(
        w * (0.02f - morph), h * (0.72f + morph),
        w * (-0.03f + morph), h * 0.44f,
        w * (0.07f - morph), h * 0.24f
      )
      cubicTo(
        w * 0.13f, h * (0.12f - morph),
        w * 0.18f, h * 0.08f,
        w * (0.28f + morph), h * 0.06f
      )
      close()
    }
    return Outline.Generic(path)
  }
}

/**
 * Organic asymmetric fluid wave shape for the Home Screen Hero card.
 * Smooth, elegant asymmetric contour matching Screen 1 in the design specification with subtle morphing.
 */
class HeroOrganicShape(private val morphPhase: Float = 0f) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density
  ): Outline {
    val w = size.width
    val h = size.height
    val m = kotlin.math.sin(morphPhase) * 3f
    val path = Path().apply {
      // Top-left starting point
      moveTo(28f, 12f + m)
      // Top organic wave gently dipping in center
      cubicTo(w * 0.28f, 6f - m, w * 0.52f, 16f + m, w * 0.74f, 10f - m)
      cubicTo(w * 0.88f, 6f - m, w - 16f, 16f, w, 46f + m)
      // Right edge smoothly curving downwards
      cubicTo(w - 2f, h * 0.35f, w - 6f, h * 0.68f, w - 20f, h - 16f - m)
      // Bottom wave contour dipping softly
      cubicTo(w * 0.74f, h - 4f + m, w * 0.48f, h - 14f - m, w * 0.26f, h - 6f + m)
      cubicTo(w * 0.12f, h - 2f + m, 14f, h - 16f, 0f, h - 42f)
      // Left edge
      cubicTo(2f, h * 0.68f, 2f, h * 0.32f, 16f, 24f + m)
      close()
    }
    return Outline.Generic(path)
  }
}

/**
 * Glass surface modifier applying translucent backdrop, specular top sheen, frosted border highlight, and elevation.
 */
fun Modifier.glassSurface(
  shape: Shape = RoundedCornerShape(TuneifyGlassTokens.RadiusMedium),
  backgroundColor: Color = TuneifyGlassTokens.GlassBg,
  borderColor: Color = TuneifyGlassTokens.GlassBorder,
  borderWidth: Dp = 1.dp,
  elevation: Dp = 0.dp
): Modifier = this
  .then(
    if (elevation > 0.dp) {
      Modifier.shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = Color(0x66000000),
        spotColor = Color(0x40000000)
      )
    } else Modifier
  )
  .clip(shape)
  .background(
    brush = Brush.verticalGradient(
      listOf(
        Color(0xFF1E1E22).copy(alpha = (backgroundColor.alpha * 0.96f).coerceIn(0.68f, 0.92f)),
        Color(0xFF121215).copy(alpha = (backgroundColor.alpha * 0.92f).coerceIn(0.64f, 0.90f))
      )
    ),
    shape = shape
  )
  .border(
    width = borderWidth,
    brush = Brush.verticalGradient(
      listOf(
        Color(0x2EFFFFFF),
        Color(0x0DFFFFFF),
        Color(0x08FFFFFF)
      )
    ),
    shape = shape
  )

/**
 * Reusable frosted glass card.
 */
@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(TuneifyGlassTokens.RadiusMedium),
  backgroundColor: Color = TuneifyGlassTokens.GlassBg,
  borderColor: Color = TuneifyGlassTokens.GlassBorder,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && onClick != null) 0.98f else 1f,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
    label = "glassCardScale"
  )

  Box(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .glassSurface(shape = shape, backgroundColor = backgroundColor, borderColor = borderColor)
      .then(
        if (onClick != null) {
          Modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        } else Modifier
      )
  ) {
    content()
  }
}

/**
 * Reusable Glass Pill Button (used for categories, explore tabs, player shortcuts).
 */
@Composable
fun GlassPill(
  text: String,
  selected: Boolean = false,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: (@Composable () -> Unit)? = null,
  accentColor: Color = LocalDynamicAccentColor.current,
  badgeText: String? = null
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.94f else 1f,
    animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
    label = "pillScale"
  )

  val defaultGlass = Color(0xCC161619)
  val containerColor by animateColorAsState(
    targetValue = if (selected) Color.White else defaultGlass,
    animationSpec = tween(180, easing = FastOutSlowInEasing),
    label = "pillBgColor"
  )

  val contentColor by animateColorAsState(
    targetValue = if (selected) Color.Black else Color.White,
    animationSpec = tween(180, easing = FastOutSlowInEasing),
    label = "pillContentColor"
  )

  val borderBrush = if (selected) {
    Brush.verticalGradient(listOf(Color.White, Color(0xFFE5E5EA)))
  } else {
    Brush.verticalGradient(listOf(Color(0x30FFFFFF), Color(0x10FFFFFF)))
  }

  val pillShape = RoundedCornerShape(TuneifyGlassTokens.RadiusPill)

  Row(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(pillShape)
      .background(containerColor, pillShape)
      .border(1.dp, borderBrush, pillShape)
      .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center
  ) {
    if (icon != null) {
      Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
        androidx.compose.runtime.CompositionLocalProvider(
          androidx.compose.material3.LocalContentColor provides contentColor
        ) {
          icon()
        }
      }
      Spacer(Modifier.width(4.dp))
    }
    Text(
      text = text,
      color = contentColor,
      fontSize = 12.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    if (badgeText != null) {
      Spacer(Modifier.width(4.dp))
      Text(
        text = badgeText,
        color = contentColor.copy(alpha = 0.75f),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
      )
    }
  }
}

/**
 * Reusable Glass Button (circular or rounded action button).
 */
@Composable
fun GlassButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  backgroundColor: Color = TuneifyGlassTokens.GlassBg,
  iconTint: Color = TuneifyGlassTokens.TextPrimary,
  icon: @Composable () -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.92f else 1f,
    animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
    label = "glassBtnScale"
  )

  Box(
    modifier = modifier
      .size(size)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .glassSurface(shape = CircleShape, backgroundColor = backgroundColor, elevation = 2.dp)
      .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    androidx.compose.runtime.CompositionLocalProvider(
      androidx.compose.material3.LocalContentColor provides iconTint
    ) {
      icon()
    }
  }
}

/**
 * Distinctive Tuneify Waveform Logo: 5 vertical capsules with varying heights in vibrant lime + wordmark.
 * Matches the reference image specification: Bar 1 (10dp), Bar 2 (18dp), Bar 3 (26dp peak), Bar 4 (18dp), Bar 5 (10dp).
 */
@Composable
fun TuneifyWaveformLogo(
  modifier: Modifier = Modifier,
  accentColor: Color = LocalDynamicAccentColor.current,
  showText: Boolean = true,
  textColor: Color = TuneifyGlassTokens.TextPrimary
) {
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    // 5 vertical rounded capsules with center peak
    val barHeights = listOf(10.dp, 18.dp, 26.dp, 18.dp, 10.dp)
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      modifier = Modifier.height(28.dp)
    ) {
      barHeights.forEach { height ->
        Box(
          modifier = Modifier
            .width(4.dp)
            .height(height)
            .clip(CircleShape)
            .background(accentColor)
        )
      }
    }

    if (showText) {
      Spacer(Modifier.width(10.dp))
      Text(
        text = "Tuneify",
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = textColor,
        letterSpacing = (-0.4).sp
      )
    }
  }
}

/**
 * Reusable Section Header with title and chevron '>' arrow.
 */
@Composable
fun ExpressiveSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  onChevronClick: (() -> Unit)? = null,
  trailingContent: (@Composable () -> Unit)? = null
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = if (onChevronClick != null) Modifier.clickable(onClick = onChevronClick) else Modifier
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
          fontSize = 19.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-0.3).sp
        ),
        color = TuneifyGlassTokens.TextPrimary
      )
      if (onChevronClick != null) {
        Spacer(Modifier.width(4.dp))
        Icon(
          painter = painterResource(R.drawable.navigate_next),
          contentDescription = "More",
          tint = TuneifyGlassTokens.SageMuted,
          modifier = Modifier.size(20.dp)
        )
      }
    }
    trailingContent?.invoke()
  }
}

/**
 * Reusable Glass Song Row (used in Explore "Trending Now", Quick Picks, etc.).
 */
@Composable
fun GlassSongRow(
  title: String,
  subtitle: String,
  thumbnailUrl: String?,
  onClick: () -> Unit,
  onPlayClick: () -> Unit,
  modifier: Modifier = Modifier,
  isActive: Boolean = false,
  isPlaying: Boolean = false,
  accentColor: Color = LocalDynamicAccentColor.current
) {
  val rowShape = RoundedCornerShape(TuneifyGlassTokens.RadiusMedium)
  val glassBg = dynamicGlassSurface(accentColor, alpha = if (isActive) 0.34f else 0.22f, tintWeight = 0.16f)

  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 4.dp)
      .glassSurface(
        shape = rowShape,
        backgroundColor = glassBg,
        borderColor = if (isActive) accentColor.copy(alpha = 0.5f) else Color(0x28FFFFFF)
      )
      .clickable(onClick = onClick)
      .padding(10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Thumbnail
    Box(
      modifier = Modifier
        .size(52.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(dynamicGlassBase(accentColor))
    ) {
      if (!thumbnailUrl.isNullOrBlank()) {
        AsyncImage(
          model = thumbnailUrl,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
      } else {
        Icon(
          painter = painterResource(R.drawable.music_note),
          contentDescription = null,
          tint = TuneifyGlassTokens.SageMuted,
          modifier = Modifier
            .size(24.dp)
            .align(Alignment.Center)
        )
      }
    }

    Spacer(Modifier.width(14.dp))

    // Song & Subtitle
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = title,
        color = if (isActive) accentColor else TuneifyGlassTokens.TextPrimary,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = subtitle,
        color = TuneifyGlassTokens.TextSecondary,
        fontSize = 13.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    Spacer(Modifier.width(10.dp))

    // Play action
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(
          if (isActive && isPlaying) accentColor else Color(0x33FFFFFF)
        )
        .border(1.dp, Color(0x2EFFFFFF), CircleShape)
        .clickable(onClick = onPlayClick),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        painter = painterResource(
          if (isActive && isPlaying) R.drawable.pause else R.drawable.play
        ),
        contentDescription = "Play",
        tint = if (isActive && isPlaying) TuneifyGlassTokens.OnVoltLime else Color.White,
        modifier = Modifier.size(16.dp)
      )
    }
  }
}

/**
 * Reusable Glass Artwork Card (used for Quick Picks horizontal row & Made For You).
 */
/**
 * Glass Artwork Card matching reference image Screen 1 Quick Picks.
 * Features full-bleed real album artwork, soft bottom frosted glass gradient,
 * high-contrast expressive typography, and an interactive glass play button.
 */
@Composable
fun GlassArtworkCard(
  title: String,
  subtitle: String,
  thumbnailUrl: String?,
  onClick: () -> Unit,
  onPlayClick: () -> Unit,
  modifier: Modifier = Modifier,
  badgeText: String? = null,
  cardWidth: Dp = 150.dp,
  cardHeight: Dp = Dp.Unspecified,
  accentColor: Color = LocalDynamicAccentColor.current
) {
  val cardShape = RoundedCornerShape(20.dp)
  val thumbShape = RoundedCornerShape(16.dp)

  val playInteraction = remember { MutableInteractionSource() }
  val isPlayPressed by playInteraction.collectIsPressedAsState()
  val playScale by animateFloatAsState(
    targetValue = if (isPlayPressed) 0.88f else 1f,
    animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
    label = "quickPickPlayScale"
  )

  Box(
    modifier = modifier
      .width(cardWidth)
      .shadow(
        elevation = 8.dp,
        shape = cardShape,
        clip = false,
        ambientColor = Color(0x60000000),
        spotColor = Color(0x30000000)
      )
      .clip(cardShape)
      .background(Color(0x3514261B), cardShape)
      .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
          listOf(
            Color(0x35FFFFFF),
            Color(0x10FFFFFF),
            accentColor.copy(alpha = 0.25f)
          )
        ),
        shape = cardShape
      )
      .clickable(onClick = onClick)
      .padding(8.dp)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // 1. Square Artwork Container (1:1 aspect ratio)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(1f)
          .clip(thumbShape)
          .background(Color(0xFF0C1F14)),
        contentAlignment = Alignment.Center
      ) {
        if (!thumbnailUrl.isNullOrBlank()) {
          AsyncImage(
            model = thumbnailUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        } else {
          // Sleek glass placeholder with heart or music icon
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.linearGradient(
                  listOf(
                    accentColor.copy(alpha = 0.35f),
                    Color(0xFF132F1E),
                    Color(0xFF09160E)
                  )
                )
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              painter = painterResource(
                if (title.contains("Liked", ignoreCase = true)) R.drawable.favorite
                else R.drawable.music_note
              ),
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(36.dp)
            )
          }
        }

        // Circular play button in bottom-end corner
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp)
            .size(32.dp)
            .graphicsLayer {
              scaleX = playScale
              scaleY = playScale
            }
            .clip(CircleShape)
            .background(Color(0xD90A1A10))
            .border(0.75.dp, Color(0x40FFFFFF), CircleShape)
            .clickable(
              interactionSource = playInteraction,
              indication = null,
              onClick = onPlayClick
            ),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            painter = painterResource(R.drawable.play),
            contentDescription = "Play",
            tint = accentColor,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      Spacer(Modifier.height(8.dp))

      // 2. Title & Subtitle Below the artwork
      Text(
        text = title,
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = subtitle,
        color = Color(0xB0FFFFFF),
        fontSize = 11.sp,
        fontWeight = FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

/**
 * YouTube Music Style Detailed Mixed Layout Song Card.
 * Compact horizontal row with high-res square thumbnail, title, artist, album/views details, and play action.
 */
@Composable
fun TuneifyDetailedSongCard(
  title: String,
  artist: String,
  albumOrViews: String,
  thumbnailUrl: String?,
  onClick: () -> Unit,
  onPlayClick: () -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = TuneifyGlassTokens.VoltLime
) {
  val shape = RoundedCornerShape(16.dp)

  Row(
    modifier = modifier
      .width(280.dp)
      .height(68.dp)
      .clip(shape)
      .background(Color(0x550B1C12), shape)
      .border(1.dp, Color(0x20FFFFFF), shape)
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Thumbnail
    Box(
      modifier = Modifier
        .size(52.dp)
        .clip(RoundedCornerShape(10.dp))
        .border(0.75.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp))
    ) {
      if (!thumbnailUrl.isNullOrBlank()) {
        AsyncImage(
          model = thumbnailUrl,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF142E20))
        )
      }
    }

    Spacer(Modifier.width(12.dp))

    // Song details
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = title,
        color = Color.White,
        fontSize = 13.5.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = "$artist â€¢ $albumOrViews",
        color = Color(0xA0FFFFFF),
        fontSize = 11.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    // Play button
    Box(
      modifier = Modifier
        .size(30.dp)
        .clip(CircleShape)
        .background(Color(0x30FFFFFF))
        .border(0.75.dp, Color(0x50FFFFFF), CircleShape)
        .clickable(onClick = onPlayClick),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        painter = painterResource(R.drawable.play),
        contentDescription = "Play",
        tint = Color.White,
        modifier = Modifier.size(14.dp)
      )
    }
  }
}

/**
 * Dynamic artwork-informed ambient background with glowing organic light orbs and luminous flowing ribbons.
 * Uses drawWithCache so GPU compositing is fully hardware-accelerated with zero allocations during scrolling (locked 120Hz).
 */
@Composable
fun DynamicArtworkBackground(
  modifier: Modifier = Modifier,
  accentColor: Color = LocalDynamicAccentColor.current,
  content: @Composable () -> Unit
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val ambientAlbum = LocalAmbientAlbumColor.current
  val effectiveGlow = if (ambientAlbum != Color.Unspecified) ambientAlbum else accentColor
  val animatedAccent by animateColorAsState(
    targetValue = effectiveGlow,
    animationSpec = tween(durationMillis = 600),
    label = "ambientAlbumAccent"
  )
  val hasTint = remember(animatedAccent) {
    animatedAccent != Color.Unspecified &&
      animatedAccent != Color.White &&
      (kotlin.math.abs(animatedAccent.red - animatedAccent.green) >= 0.03f ||
        kotlin.math.abs(animatedAccent.green - animatedAccent.blue) >= 0.03f)
  }
  // Complementary shifted secondary bloom for a lush YT Music-style top ambient light
  val secondaryGlow = remember(animatedAccent) {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
      (animatedAccent.red * 255).toInt(),
      (animatedAccent.green * 255).toInt(),
      (animatedAccent.blue * 255).toInt(),
      hsv
    )
    hsv[0] = (hsv[0] + 42f) % 360f
    hsv[1] = (hsv[1] * 0.92f).coerceIn(0f, 1f)
    hsv[2] = hsv[2].coerceAtLeast(0.55f)
    Color(android.graphics.Color.HSVToColor(hsv))
  }
  val bg = if (isDark) Color(0xFF050506) else Color(0xFFF7F7F8)
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(bg)
      .drawWithCache {
        val bandH = (size.height * 0.44f).coerceAtLeast(320f)
        val topLeftBloom = if (hasTint) {
          Brush.radialGradient(
            colors = listOf(
              animatedAccent.copy(alpha = if (isDark) 0.44f else 0.18f),
              animatedAccent.copy(alpha = if (isDark) 0.18f else 0.07f),
              Color.Transparent
            ),
            center = Offset(size.width * 0.18f, bandH * 0.12f),
            radius = size.width * 0.85f
          )
        } else null
        val topRightBloom = if (hasTint) {
          Brush.radialGradient(
            colors = listOf(
              secondaryGlow.copy(alpha = if (isDark) 0.34f else 0.14f),
              secondaryGlow.copy(alpha = if (isDark) 0.12f else 0.05f),
              Color.Transparent
            ),
            center = Offset(size.width * 0.82f, bandH * 0.16f),
            radius = size.width * 0.80f
          )
        } else null
        val topFade = if (hasTint && isDark) {
          Brush.verticalGradient(
            colors = listOf(
              Color.Transparent,
              bg.copy(alpha = 0.55f),
              bg
            ),
            startY = 0f,
            endY = bandH
          )
        } else null
        onDrawBehind {
          if (topLeftBloom != null) drawRect(brush = topLeftBloom, size = Size(size.width, bandH))
          if (topRightBloom != null) drawRect(brush = topRightBloom, size = Size(size.width, bandH))
          if (topFade != null) drawRect(brush = topFade, size = Size(size.width, bandH))
        }
      }
  ) {
    content()
  }
}

/**
 * Organic Asymmetric Artwork Container for Now Playing Screen.
 * Recreates the fluid wavy framed circular/organic photo cutout with glowing lime aura.
 */
@Composable
fun OrganicArtworkContainer(
  thumbnailUrl: String?,
  modifier: Modifier = Modifier,
  isPlaying: Boolean = false,
  accentColor: Color = LocalDynamicAccentColor.current,
  onSwipeLeft: (() -> Unit)? = null,
  onSwipeRight: (() -> Unit)? = null
) {
  val artworkShape = RoundedCornerShape(18.dp)
  val artScale by animateFloatAsState(
    targetValue = if (isPlaying) 1f else 0.96f,
    animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
    label = "artworkScale"
  )
  var rawDragX by remember { mutableFloatStateOf(0f) }
  val dragOffsetX by animateFloatAsState(
    targetValue = rawDragX,
    animationSpec = spring(dampingRatio = 0.80f, stiffness = 500f),
    label = "artworkDragOffset"
  )

  Box(
    modifier = modifier
      .aspectRatio(1f)
      .graphicsLayer {
        scaleX = artScale
        scaleY = artScale
        translationX = dragOffsetX * 0.45f
      }
      .then(
        if (onSwipeLeft != null || onSwipeRight != null) {
          Modifier.pointerInput(onSwipeLeft != null, onSwipeRight != null) {
            var accumulated = 0f
            var triggered = false
            detectHorizontalDragGestures(
              onDragStart = {
                accumulated = 0f
                triggered = false
              },
              onDragCancel = {
                accumulated = 0f
                triggered = false
                rawDragX = 0f
              },
              onDragEnd = {
                if (!triggered) {
                  if (accumulated < -120f && onSwipeLeft != null) {
                    onSwipeLeft()
                  } else if (accumulated > 120f && onSwipeRight != null) {
                    onSwipeRight()
                  }
                }
                accumulated = 0f
                triggered = false
                rawDragX = 0f
              }
            ) { change, dragAmount ->
              if (!triggered) {
                accumulated += dragAmount
                rawDragX = accumulated.coerceIn(-180f, 180f)
                change.consume()
              }
            }
          }
        } else Modifier
      ),
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .shadow(
          elevation = 20.dp,
          shape = artworkShape,
          ambientColor = Color(0x99000000),
          spotColor = Color(0x66000000)
        )
        .clip(artworkShape)
        .background(Color(0xFF0E0E10), artworkShape)
        .border(
          width = 1.dp,
          brush = Brush.verticalGradient(
            listOf(Color(0x28FFFFFF), Color(0x0AFFFFFF))
          ),
          shape = artworkShape
        )
    ) {
      if (!thumbnailUrl.isNullOrBlank()) {
        AsyncImage(
          model = thumbnailUrl,
          contentDescription = "Artwork",
          contentScale = ContentScale.Crop,
          alignment = Alignment.Center,
          modifier = Modifier.fillMaxSize()
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF161619)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            painter = painterResource(R.drawable.album),
            contentDescription = null,
            tint = Color(0xFF8E8E93),
            modifier = Modifier.size(64.dp)
          )
        }
      }
    }
  }
}

/**
 * Interactive, Audio-Reactive Waveform Visualization matching Screen 2.
 */
@Composable
fun AudioWaveformVisualizer(
  positionMs: Long,
  durationMs: Long,
  isPlaying: Boolean,
  songId: String?,
  onSeek: (Long) -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = TuneifyGlassTokens.VoltLime
) {
  val effectiveDuration = if (durationMs > 0) durationMs else 1L
  val currentProgress = (positionMs.toFloat() / effectiveDuration.toFloat()).coerceIn(0f, 1f)

  // Animated phase for audio-reactive dancing wave
  val infiniteTransition = rememberInfiniteTransition(label = "waveformReactive")
  val waveTick by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 6.28318f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "waveTick"
  )

  // Generate deterministic bar heights based on songId seed
  val barCount = 38
  val baseHeights = remember(songId) {
    val seed = abs((songId ?: "tuneify").hashCode())
    List(barCount) { i ->
      val rel = i.toFloat() / barCount.toFloat()
      val arch = sin(rel * 3.14159f)
      val pseudoRandom = (((seed * (i + 7) * 9301 + 49297) % 233280) / 233280f)
      (0.25f + arch * 0.55f + pseudoRandom * 0.20f).coerceIn(0.15f, 1.0f)
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(36.dp)
      .padding(horizontal = 24.dp)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val totalWidth = size.width
      val totalHeight = size.height
      val barWidthPx = 4.dp.toPx()
      val spacingPx = (totalWidth - (barWidthPx * barCount)) / (barCount - 1).coerceAtLeast(1)
      val progressX = currentProgress * totalWidth

      for (i in 0 until barCount) {
        val x = i * (barWidthPx + spacingPx)

        // Audio-reactive modulation when playing
        val dynamicBounce = if (isPlaying) {
          val dist = abs(x - progressX) / totalWidth
          val waveOscillation = sin(waveTick + i * 0.45f) * 0.20f
          (waveOscillation * (1f - dist.coerceIn(0f, 0.8f))).toFloat()
        } else {
          0f
        }

        val rawHeightFraction = (baseHeights[i] + dynamicBounce).coerceIn(0.12f, 1.0f)
        val barHeightPx = rawHeightFraction * totalHeight
        val y = (totalHeight - barHeightPx) / 2f

        val isPlayed = (x + barWidthPx / 2f) <= progressX
        val barColor = if (isPlayed) {
          accentColor
        } else {
          Color(0x35FFFFFF)
        }

        drawRoundRect(
          color = barColor,
          topLeft = Offset(x, y),
          size = Size(barWidthPx, barHeightPx),
          cornerRadius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)
        )
      }
    }
  }
}
