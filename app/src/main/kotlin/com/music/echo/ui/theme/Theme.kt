package echo.music.iad1tya.ui.theme

import android.graphics.Bitmap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.palette.graphics.Palette
import echo.music.iad1tya.constants.AppFont
import echo.music.iad1tya.constants.SelectedFontKey
import echo.music.iad1tya.utils.rememberPreference
import com.materialkolor.score.Score

/**
 * The one accent the app is allowed to be built around. If the user picks a different accent color
 * in settings we honour it for `primary` only — surfaces, borders and text stay on the fixed
 * deep-forest palette, which is what keeps screens from turning into wallpaper soup.
 */
val DefaultThemeColor = TuneifyTokens.Lime

/** Fixed surface palette. These never change with the user's accent choice. */
private fun tuneifyLightScheme(): ColorScheme =
  lightColorScheme(
    primary = Color(0xFF09090B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E8EC),
    onPrimaryContainer = Color(0xFF09090B),
    inversePrimary = Color.White,
    secondary = TuneifyTokens.LightTextSecondary,
    onSecondary = Color.White,
    secondaryContainer = TuneifyTokens.LightElevated,
    onSecondaryContainer = TuneifyTokens.LightTextPrimary,
    tertiary = Color(0xFF3F3F46),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4E4E7),
    onTertiaryContainer = Color(0xFF09090B),
    background = TuneifyTokens.LightBackground,
    onBackground = TuneifyTokens.LightTextPrimary,
    surface = TuneifyTokens.LightSurface,
    onSurface = TuneifyTokens.LightTextPrimary,
    surfaceVariant = TuneifyTokens.LightElevated,
    onSurfaceVariant = TuneifyTokens.LightTextSecondary,
    surfaceTint = Color(0xFF09090B),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE4E4E7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F7F8),
    surfaceContainer = Color(0xFFF0F0F2),
    surfaceContainerHigh = TuneifyTokens.LightElevated,
    surfaceContainerHighest = Color(0xFFDCDCE2),
    outline = Color(0xFFC7C7CC),
    outlineVariant = TuneifyTokens.Light.BorderSubtle,
    inverseSurface = Color(0xFF161619),
    inverseOnSurface = Color(0xFFFFFFFF),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF450A0A),
    scrim = Color.Black,
  )

private fun tuneifyDarkScheme(pureBlack: Boolean): ColorScheme {
  val bg = if (pureBlack) Color.Black else TuneifyTokens.DarkBackground
  val surface = if (pureBlack) Color(0xFF050506) else TuneifyTokens.DarkSurface
  return darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF1E1E22),
    onPrimaryContainer = Color.White,
    inversePrimary = Color.Black,
    secondary = TuneifyTokens.DarkTextSecondary,
    onSecondary = Color.Black,
    secondaryContainer = TuneifyTokens.Dark.Elevated,
    onSecondaryContainer = TuneifyTokens.DarkTextPrimary,
    tertiary = Color(0xFFD1D1D6),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF1E1E22),
    onTertiaryContainer = Color.White,
    background = bg,
    onBackground = TuneifyTokens.DarkTextPrimary,
    surface = surface,
    onSurface = TuneifyTokens.DarkTextPrimary,
    surfaceVariant = TuneifyTokens.Dark.SurfaceHigh,
    onSurfaceVariant = TuneifyTokens.DarkTextSecondary,
    surfaceTint = Color.White,
    surfaceBright = Color(0xFF2E2E34),
    surfaceDim = bg,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E10),
    surfaceContainer = surface,
    surfaceContainerHigh = TuneifyTokens.Dark.Elevated,
    surfaceContainerHighest = TuneifyTokens.Dark.SurfaceHigh,
    outline = TuneifyTokens.Dark.Border,
    outlineVariant = TuneifyTokens.Dark.BorderSubtle,
    inverseSurface = Color.White,
    inverseOnSurface = Color.Black,
    error = Color(0xFFFF5449),
    onError = Color.Black,
    errorContainer = Color(0xFF3A1210),
    onErrorContainer = Color(0xFFFFD6D3),
    scrim = Color.Black,
  )
}


/** Re-tones only the accent trio so a user-chosen seed never disturbs the surface palette. */
private fun ColorScheme.withAccent(accent: Color, isDark: Boolean): ColorScheme {
  if (accent == DefaultThemeColor) return this
  val container =
    if (isDark) lerp(background, accent, 0.30f) else lerp(Color.White, accent, 0.22f)
  val onContainer =
    if (isDark) accent else lerp(accent, Color.Black, 0.45f)
  return copy(
    primary = accent,
    onPrimary = TuneifyTokens.onAccent(accent),
    primaryContainer = container,
    onPrimaryContainer = onContainer,
    surfaceTint = accent,
    inversePrimary = lerp(accent, Color.Black, 0.3f),
  )
}

@Composable
fun echomusicTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  pureBlack: Boolean = false,
  themeColor: Color = DefaultThemeColor,
  content: @Composable () -> Unit,
) {
  val selectedFontValue by rememberPreference(SelectedFontKey, AppFont.SYSTEM.value)
  val customFontPathValue by rememberPreference(echo.music.iad1tya.constants.CustomFontPathKey, "")

  // The brand face is Outfit by default — a geometric sans in the Bauhaus lineage. Picking a
  // different font in settings overrides both display and body so the user's choice still wins.
  val selectedFont =
    remember(selectedFontValue, customFontPathValue) {
      when (AppFont.fromValue(selectedFontValue)) {
        AppFont.SYSTEM -> null
        AppFont.GOOGLE_SANS -> GoogleSansFontFamily
        AppFont.SANS_FLEX -> SansFlexFontFamily
        AppFont.OUTFIT -> OutfitFontFamily
        AppFont.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
        AppFont.CUSTOM -> {
          try {
            if (customFontPathValue.isNotEmpty() && java.io.File(customFontPathValue).exists()) {
              val typeface = android.graphics.Typeface.createFromFile(customFontPathValue)
              FontFamily(androidx.compose.ui.text.font.Typeface(typeface))
            } else {
              null
            }
          } catch (e: Exception) {
            null
          }
        }
      }
    }

  val brandFont = selectedFont ?: AlataFontFamily
  val plainFont = selectedFont ?: InstrumentSansFontFamily

  val colorScheme =
    remember(darkTheme, pureBlack, themeColor) {
      if (darkTheme) {
        tuneifyDarkScheme(pureBlack).withAccent(themeColor, isDark = true)
      } else {
        tuneifyLightScheme().withAccent(themeColor, isDark = false)
      }
    }

  val tuneifyColors = if (darkTheme) DarkTuneifyColorScheme else LightTuneifyColorScheme

  CompositionLocalProvider(LocalTuneifyColors provides tuneifyColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = getTypography(brandFont, plainFont),
      shapes =
        MaterialTheme.shapes.copy(
          extraSmall = RoundedCornerShape(TuneifyTokens.RadiusSmall),
          small = RoundedCornerShape(TuneifyTokens.RadiusSmall),
          medium = RoundedCornerShape(TuneifyTokens.RadiusMedium),
          large = RoundedCornerShape(TuneifyTokens.RadiusSheet),
          extraLarge = RoundedCornerShape(TuneifyTokens.RadiusXLarge),
        ),
      content = content,
    )
  }
}

fun Bitmap.extractThemeColor(): Color {
  val colorsToPopulation =
    Palette.from(this).maximumColorCount(8).generate().swatches.associate {
      it.rgb to it.population
    }
  val rankedColors = Score.score(colorsToPopulation)
  return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
  val extractedColors =
    Palette.from(this).maximumColorCount(64).generate().swatches.associate {
      it.rgb to it.population
    }

  val orderedColors =
    Score.score(extractedColors, 2, 0xff4285f4.toInt(), true).sortedByDescending {
      Color(it).luminance()
    }

  return if (orderedColors.size >= 2) listOf(Color(orderedColors[0]), Color(orderedColors[1]))
  else listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

fun ColorScheme.pureBlack(apply: Boolean) =
  if (apply) copy(surface = Color.Black, background = Color.Black) else this

val ColorSaver =
  object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)

    override fun SaverScope.save(value: Color): Int = value.toArgb()
  }
