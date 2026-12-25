package echo.music.iad1tya.ui.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import echo.music.iad1tya.ui.component.glass.TuneifyGlassTokens
import echo.music.iad1tya.ui.theme.TuneifyTokens
import echo.music.iad1tya.ui.utils.scrollToOnHighlight

@Composable
fun Material3SettingsGroup(
  title: String? = null,
  compact: Boolean = false,
  scrollState: ScrollState? = null,
  items: List<Material3SettingsItem>
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    title?.let {
      Text(
        text = it.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = androidx.compose.ui.unit.TextUnit(0.8f, androidx.compose.ui.unit.TextUnitType.Sp),
        color = Color(0xFF8A8A93),
        modifier =
          Modifier.padding(
            bottom = if (compact) 6.dp else 8.dp,
            top = if (compact) 10.dp else 18.dp,
            start = 12.dp
          )
      )
    }

    val groupShape = RoundedCornerShape(22.dp)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(groupShape)
        .background(Color(0xE8101014), groupShape)
        .border(
          width = 0.8.dp,
          brush = Brush.verticalGradient(
            listOf(
              Color(0x22FFFFFF),
              Color(0x0BFFFFFF)
            )
          ),
          shape = groupShape
        )
        .animateContentSize()
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
          Material3SettingsItemRow(item = item, compact = compact, scrollState = scrollState)

          if (index != items.lastIndex) {
            HorizontalDivider(
              thickness = 0.6.dp,
              color = Color(0x12FFFFFF),
              modifier = Modifier.padding(
                start = if (item.icon != null || item.customIcon != null) {
                  if (compact) 60.dp else 68.dp
                } else 16.dp,
                end = 16.dp
              )
            )
          }
        }
      }
    }
  }
}

@Composable
private fun Material3SettingsItemRow(
  item: Material3SettingsItem,
  compact: Boolean = false,
  scrollState: ScrollState? = null
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(
          enabled = item.enabled && item.onClick != null,
          onClick = { item.onClick?.invoke() }
        )
        .then(
          if (scrollState != null) Modifier.scrollToOnHighlight(scrollState, item.isHighlighted)
          else Modifier
        )
        .padding(
          horizontal = if (compact) 14.dp else 20.dp,
          vertical = if (compact) 10.dp else 16.dp
        ),
    verticalAlignment = Alignment.CenterVertically
  ) {
    if (item.customIcon != null) {
      Box(
        modifier =
          Modifier.size(if (compact) 36.dp else 38.dp)
            .clip(item.iconShape ?: RoundedCornerShape(10.dp))
            .background(Color(0xFF1E1E22))
            .border(1.dp, Color(0x18FFFFFF), item.iconShape ?: RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
      ) {
        ProvideTextStyle(MaterialTheme.typography.titleMedium.copy(color = Color.White)) {
          item.customIcon.invoke()
        }
      }
      Spacer(modifier = Modifier.width(if (compact) 14.dp else 14.dp))
    } else item.icon?.let { icon ->
      val iconShape = item.iconShape ?: RoundedCornerShape(12.dp)
      // Unified charcoal chip styling matching the Tuneify charcoal theme across all settings rows.
      val chipBg = Color(0xFF1C1C20)
      val chipBorder = Color(0x26FFFFFF)
      val iconTint = if (!item.tintIcon) Color.Unspecified else Color.White
      Box(
        modifier =
          Modifier.size(if (compact) 36.dp else 40.dp)
            .clip(iconShape)
            .background(chipBg)
            .border(0.8.dp, chipBorder, iconShape),
        contentAlignment = Alignment.Center
      ) {
        if (item.showBadge) {
          BadgedBox(badge = { Badge(containerColor = Color(0xFFFF3358)) }) {
            Icon(
              painter = icon,
              contentDescription = null,
              tint = iconTint,
              modifier = Modifier.size(19.dp)
            )
          }
        } else {
          Icon(
            painter = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(19.dp)
          )
        }
      }

      Spacer(modifier = Modifier.width(if (compact) 14.dp else 14.dp))
    }

    Column(modifier = Modifier.weight(1f)) {
      ProvideTextStyle(
        MaterialTheme.typography.titleMedium.copy(
          color =
            if (!item.enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            else MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold
        )
      ) {
        item.title()
      }

      item.description?.let { desc ->
        Spacer(modifier = Modifier.height(2.dp))
        ProvideTextStyle(
          MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        ) {
          desc()
        }
      }
    }

    if (item.trailingContent != null) {
      Spacer(modifier = Modifier.width(8.dp))
      item.trailingContent.invoke()
    } else if (item.onClick != null) {
      Icon(
        painter = painterResource(echo.music.iad1tya.R.drawable.navigate_next),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

data class Material3SettingsItem(
  val icon: Painter? = null,
  val customIcon: (@Composable () -> Unit)? = null,
  val title: @Composable () -> Unit,
  val description: (@Composable () -> Unit)? = null,
  val trailingContent: (@Composable () -> Unit)? = null,
  val showBadge: Boolean = false,
  val isHighlighted: Boolean = false,
  val tintIcon: Boolean = true,
  val iconShape: Shape? = null,
  val enabled: Boolean = true,
  val iconBackgroundColor: Color? = null,
  val onClick: (() -> Unit)? = null
)
