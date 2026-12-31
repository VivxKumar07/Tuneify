package echo.music.iad1tya.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import echo.music.iad1tya.ui.component.glass.TuneifyGlassTokens
import echo.music.iad1tya.ui.component.glass.dynamicGlassBase
import echo.music.iad1tya.ui.component.glass.dynamicGlassSurface
import echo.music.iad1tya.ui.screens.Screens

/**
 * Floating Pill Bottom Navigation Bar matched to Tuneify Desktop v1.3.1:
 * - Dark NY2027: warm #120F0A @ 93% alpha capsule, 1dp vertical gold-to-warm rim,
 *   sliding translucent champagne-gold active pill (#F5C542 @ 18% fill, #F5C542 @ 46% stroke),
 *   gold active icon/label, #A39988 inactive items.
 * - Light NY2027: warm #FFFFFF @ 94% alpha capsule with subtle warm gold rim.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveBottomNavBar(
  navigationItems: List<Screens>,
  currentRoute: String?,
  onItemClick: (Screens, Boolean) -> Unit,
  modifier: Modifier = Modifier,
  onItemDoubleClick: ((Screens) -> Unit)? = null,
  pureBlack: Boolean = false,
  accountImageUrl: String? = null,
  isProfileActive: Boolean = false,
  accentColor: Color = TuneifyGlassTokens.VoltLime,
) {
  val haptic = LocalHapticFeedback.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val ny2027 = LocalNewYear2027Effects.current

  val dynamicAccent by animateColorAsState(
    targetValue = if (ny2027) {
      if (isDark) NewYear2027Tokens.Champagne else NewYear2027Tokens.LightPrimary
    } else accentColor,
    animationSpec = tween(durationMillis = 320),
    label = "navDynamicAccent"
  )

  val navShape = CircleShape

  val containerColor = when {
    ny2027 && isDark -> if (pureBlack) Color(0xF0080705) else NewYear2027Tokens.DarkNavGlass.copy(alpha = 0.93f)
    ny2027 && !isDark -> Color.White.copy(alpha = 0.94f)
    !isDark -> Color.White.copy(alpha = 0.94f)
    pureBlack -> dynamicGlassBase(dynamicAccent, tintWeight = 0.10f).copy(alpha = 0.92f)
    else -> dynamicGlassSurface(dynamicAccent, alpha = 0.90f, tintWeight = 0.18f)
  }

  val rimBrush = when {
    ny2027 && isDark -> NewYear2027Tokens.darkRimBrush(topAlpha = 0.34f, midAlpha = 0.07f, bottomAlpha = 0.24f)
    !isDark -> NewYear2027Tokens.lightRimBrush()
    else -> Brush.verticalGradient(
      listOf(
        Color(0x38FFFFFF),
        Color(0x14FFFFFF),
        dynamicAccent.copy(alpha = 0.30f),
      )
    )
  }

  val activeIndex = navigationItems.indexOfFirst { screen ->
    when (screen) {
      Screens.Home -> currentRoute == Screens.Home.route
      Screens.Explore -> currentRoute == Screens.Explore.route || currentRoute?.startsWith("explore") == true
      Screens.Search -> currentRoute == Screens.Search.route || currentRoute?.startsWith("search") == true
      Screens.Library -> currentRoute == Screens.Library.route || currentRoute?.startsWith("library") == true
      Screens.ListenTogether -> currentRoute == Screens.ListenTogether.route || currentRoute?.startsWith("listen_together") == true
      Screens.Profile -> isProfileActive || currentRoute?.startsWith("settings") == true
      else -> currentRoute == screen.route
    }
  }.let { if (it >= 0) it else 0 }

  val animatedIndex by animateFloatAsState(
    targetValue = activeIndex.toFloat(),
    animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
    label = "navSliderPill"
  )

  Box(
    modifier = modifier
      .padding(horizontal = 16.dp, vertical = 4.dp)
      .height(66.dp)
      .shadow(
        elevation = if (isDark) 20.dp else 12.dp,
        shape = navShape,
        clip = false,
        ambientColor = if (isDark) Color(0x99000000) else Color(0x1C1C160C),
        spotColor = if (isDark) Color(0x88000000) else Color(0x1C1C160C)
      )
      .clip(navShape)
      .background(containerColor, navShape)
      .border(width = 1.dp, brush = rimBrush, shape = navShape)
      .padding(horizontal = 6.dp, vertical = 5.dp),
    contentAlignment = Alignment.CenterStart
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val totalWidth = maxWidth
      val count = navigationItems.size.coerceAtLeast(1)
      val itemWidth = totalWidth / count
      val pillWidth = (itemWidth - 6.dp).coerceAtLeast(52.dp)
      val pillHeight = 54.dp
      val pillShape = CircleShape

      val activePillFill = when {
        ny2027 && isDark -> NewYear2027Tokens.Champagne.copy(alpha = 0.18f)
        !isDark -> dynamicAccent.copy(alpha = 0.14f)
        else -> dynamicAccent.copy(alpha = 0.24f)
      }
      val activePillStroke = when {
        ny2027 && isDark -> NewYear2027Tokens.Champagne.copy(alpha = 0.46f)
        !isDark -> dynamicAccent.copy(alpha = 0.28f)
        else -> Color(0x66FFFFFF)
      }

      // 1. Sliding translucent champagne-gold active pill
      Box(
        modifier = Modifier
          .offset(x = itemWidth * animatedIndex + (itemWidth - pillWidth) / 2f)
          .width(pillWidth)
          .height(pillHeight)
          .align(Alignment.CenterStart)
          .clip(pillShape)
          .background(activePillFill, pillShape)
          .border(width = 1.dp, color = activePillStroke, shape = pillShape)
      ) {
        if (isDark) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(pillHeight / 2)
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color(0x28FFF6DC),
                    Color.Transparent
                  )
                )
              )
          )
        }
      }

      // 2. Navigation items row
      Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        navigationItems.forEachIndexed { index, screen ->
          val isSelected = index == activeIndex

          val activeContentTint = when {
            ny2027 && isDark -> NewYear2027Tokens.Champagne
            ny2027 && !isDark -> NewYear2027Tokens.LightPrimary
            !isDark -> MaterialTheme.colorScheme.onSurface
            else -> Color.White
          }
          val inactiveContentTint = when {
            ny2027 && isDark -> NewYear2027Tokens.SandGrey
            !isDark -> NewYear2027Tokens.LightOnSurfaceVariant
            else -> Color(0xFF9E9EA8)
          }

          val contentTint by animateColorAsState(
            targetValue = if (isSelected) activeContentTint else inactiveContentTint,
            animationSpec = tween(durationMillis = 180),
            label = "navContentTint_$index"
          )

          val itemScale by animateFloatAsState(
            targetValue = if (isSelected) 1.04f else 0.96f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
            label = "navItemScale_$index"
          )

          val interactionSource = remember { MutableInteractionSource() }

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
              }
              .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onItemClick(screen, isSelected)
                },
                onDoubleClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  if (onItemDoubleClick != null) {
                    onItemDoubleClick(screen)
                  } else {
                    onItemClick(screen, isSelected)
                  }
                }
              ),
            contentAlignment = Alignment.Center
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              if (screen == Screens.Profile && !accountImageUrl.isNullOrBlank()) {
                AsyncImage(
                  model = accountImageUrl,
                  contentDescription = stringResource(screen.titleId),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(23.dp)
                    .clip(CircleShape)
                    .border(
                      if (isSelected) 1.5.dp else 1.dp,
                      if (isSelected) activeContentTint else inactiveContentTint.copy(alpha = 0.4f),
                      CircleShape
                    )
                )
              } else {
                Icon(
                  painter = painterResource(if (isSelected) screen.iconIdActive else screen.iconIdInactive),
                  contentDescription = stringResource(screen.titleId),
                  tint = contentTint,
                  modifier = Modifier.size(21.dp)
                )
              }

              Text(
                text = stringResource(screen.titleId),
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentTint,
                maxLines = 1,
                lineHeight = 12.sp,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
              )
            }
          }
        }
      }
    }
  }
}
