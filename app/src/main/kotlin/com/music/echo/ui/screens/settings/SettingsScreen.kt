package echo.music.iad1tya.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import echo.music.iad1tya.constants.NewYear2027EffectsKey
import echo.music.iad1tya.ui.component.LocalNewYear2027Actions
import echo.music.iad1tya.ui.component.NewYear2027Tokens
import echo.music.iad1tya.utils.rememberPreference
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Brush
import echo.music.iad1tya.ui.component.glass.DynamicArtworkBackground
import echo.music.iad1tya.ui.component.glass.TuneifyGlassTokens
import echo.music.iad1tya.LocalPlayerAwareWindowInsets
import echo.music.iad1tya.R
import echo.music.iad1tya.echomusic.updater.getUpdateAvailableState
import echo.music.iad1tya.ui.component.IconButton
import echo.music.iad1tya.ui.component.Material3SettingsGroup
import echo.music.iad1tya.ui.theme.TuneifyTokens
import echo.music.iad1tya.ui.component.Material3SettingsItem
import echo.music.iad1tya.ui.screens.Screens
import echo.music.iad1tya.ui.utils.backToMain

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  navController: NavController,
  scrollBehavior: TopAppBarScrollBehavior,
  highlightKey: String? = null
) {
  val uriHandler = LocalUriHandler.current
  val context = LocalContext.current
  val isAndroid12OrLater = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val isUpdateAvailable =
    getUpdateAvailableState(context) &&
      echo.music.iad1tya.echomusic.updater.getAutoUpdateCheckSetting(context)

  var searchQuery by rememberSaveable { mutableStateOf("") }
  val searchLower = searchQuery.lowercase()
  val (ny2027Effects, onNy2027EffectsChange) = rememberPreference(NewYear2027EffectsKey, defaultValue = true)
  val ny2027Actions = LocalNewYear2027Actions.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

  val accountText = stringResource(R.string.account)
  val appearanceText = stringResource(R.string.appearance)
  val playerText = stringResource(R.string.player_and_audio)
  val listenTogetherText = stringResource(R.string.listen_together)
  val contentText = stringResource(R.string.content)
  val aiLyricsText = stringResource(R.string.ai_lyrics_translation)
  val privacyText = stringResource(R.string.privacy)
  val storageText = stringResource(R.string.storage)
  val backupText = stringResource(R.string.backup_restore)
  val systemUpdateText = stringResource(R.string.system_update)
  val aboutText = stringResource(R.string.about)

  val accountDesc = stringResource(R.string.setting_desc_account)
  val appearanceDesc = stringResource(R.string.setting_desc_appearance)
  val playerDesc = stringResource(R.string.setting_desc_player)
  val listenTogetherDesc = stringResource(R.string.setting_desc_listen_together)
  val contentDesc = stringResource(R.string.setting_desc_content)
  val aiLyricsDesc = stringResource(R.string.setting_desc_ai)
  val privacyDesc = stringResource(R.string.setting_desc_privacy)
  val storageDesc = stringResource(R.string.setting_desc_storage)
  val backupDesc = stringResource(R.string.setting_desc_backup)
  val systemUpdateDesc = stringResource(R.string.setting_desc_update)
  val aboutDesc = stringResource(R.string.setting_desc_about)

  val scrollState = rememberScrollState()

  DynamicArtworkBackground {
    Box(modifier = Modifier.fillMaxSize()) {
      Column(
        Modifier.windowInsetsPadding(
            LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal)
          )
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp)
      ) {
        Spacer(
          Modifier.windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top))
        )
        // Reserve the TopAppBar's height.
        Spacer(Modifier.height(72.dp))
        Text(
          text = stringResource(R.string.settings),
          style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(start = 8.dp, top = 8.dp)
        )
        Text(
          text = stringResource(R.string.settings_tagline),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 16.dp)
        )

        TextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          singleLine = true,
          maxLines = 1,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
          placeholder = {
            Text(
              text = stringResource(R.string.search),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = stringResource(R.string.search),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp)
            )
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(
                  imageVector = Icons.Rounded.Clear,
                  contentDescription = "Clear",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          },
          shape = CircleShape,
          colors =
            TextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
              focusedIndicatorColor = Color.Transparent,
              unfocusedIndicatorColor = Color.Transparent,
              disabledIndicatorColor = Color.Transparent,
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
              cursorColor = MaterialTheme.colorScheme.primary
            ),
          modifier =
            Modifier.fillMaxWidth()
              .padding(bottom = 16.dp)
              .border(
                width = 1.dp,
                color = if (ny2027Effects && isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
              )
        )

    fun matches(vararg keywords: String): Boolean =
      searchLower.isEmpty() || keywords.any { it.lowercase().contains(searchLower) }

    val accountGroup = buildList {
      if (matches(accountText, accountDesc)) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == accountText),
            icon = painterResource(R.drawable.account),
            iconBackgroundColor = TuneifyTokens.Lime,
            title = { Text(accountText) },
            description = { Text(accountDesc) },
            onClick = { navController.navigate("settings/account") }
          )
        )
      }
      if (matches("echo connect", "connect", "sync", "desktop", "pair", "lan sync")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "Echo Connect"),
            icon = painterResource(R.drawable.ic_echo_connect),
            iconBackgroundColor = TuneifyTokens.Sky,
            title = { Text("Connect (LAN Sync)") },
            description = { Text("Pair with Desktop, sync account, playlists & playback") },
            onClick = { navController.navigate("settings/echo_connect") }
          )
        )
      }
      if (matches(listenTogetherText, listenTogetherDesc)) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == listenTogetherText),
            icon = painterResource(R.drawable.group),
            iconBackgroundColor = TuneifyTokens.Coral,
            title = { Text(listenTogetherText) },
            description = { Text(listenTogetherDesc) },
            onClick = { navController.navigate(Screens.ListenTogether.route) }
          )
        )
      }
    }

    val audioGroup = buildList {
      if (matches(playerText, playerDesc, "crossfade", "crossmix", "automix", "quality")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == playerText),
            icon = painterResource(R.drawable.play),
            iconBackgroundColor = TuneifyTokens.Sky,
            title = { Text(playerText) },
            description = { Text(playerDesc) },
            onClick = { navController.navigate("settings/player") }
          )
        )
      }
      if (matches("equalizer", "eq", "autoeq", "parametric")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "Equalizer"),
            icon = painterResource(R.drawable.echoequlizer),
            iconBackgroundColor = TuneifyTokens.Amber,
            title = { Text("Equalizer") },
            description = { Text("Parametric EQ & AutoEQ presets") },
            onClick = { navController.navigate("settings/equalizer") }
          )
        )
      }
      if (matches("audio lab", "signal path", "reverb", "8d", "spatial", "dsp", "music quality")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "Audio Lab"),
            icon = painterResource(R.drawable.ic_audio_lab),
            iconBackgroundColor = TuneifyTokens.Teal,
            title = { Text("Audio Lab & Signal Path") },
            description = { Text("Progenitor studio reverb, Spatial 8D orbit & live DSP chain") },
            onClick = { navController.navigate("settings/audio_lab") }
          )
        )
      }
      if (matches("extensions", "audio sources", "monochrome", "jiosaavn", "flac", "lossless", "addons")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "Extensions"),
            icon = painterResource(R.drawable.extension),
            iconBackgroundColor = TuneifyTokens.Mint,
            title = { Text("Extensions & Audio Sources") },
            description = { Text("Manage audio addons, Monochrome FLAC & JioSaavn") },
            onClick = { navController.navigate("settings/extensions") }
          )
        )
      }
      if (matches("transitions", "crossmix", "crossfade", "automix")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "Transitions"),
            icon = painterResource(R.drawable.ic_mix_beta),
            iconBackgroundColor = TuneifyTokens.Pink,
            title = { Text("Transitions & Crossmix") },
            description = { Text("Crossfade, automix style & transitions") },
            onClick = { navController.navigate("settings/transitions") }
          )
        )
      }
      if (matches("music flow", "flow", "continuous", "autoplay")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "Music Flow"),
            icon = painterResource(R.drawable.swipe_vertical),
            iconBackgroundColor = TuneifyTokens.Coral,
            title = { Text("Music Flow") },
            description = { Text("Continuous feed, autoplay & lyrics") },
            onClick = { navController.navigate("settings/music_flow") }
          )
        )
      }
    }

    val personalizeGroup = buildList {
      if (matches(appearanceText, appearanceDesc, "theme", "liquid glass", "font", "icon")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == appearanceText),
            icon = painterResource(R.drawable.palette),
            iconBackgroundColor = TuneifyTokens.Magenta,
            title = { Text(appearanceText) },
            description = { Text(appearanceDesc) },
            onClick = { navController.navigate("settings/appearance") }
          )
        )
      }
      if (matches(aiLyricsText, aiLyricsDesc)) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == aiLyricsText),
            icon = painterResource(R.drawable.ic_ai_hub),
            tintIcon = false,
            iconBackgroundColor = Color(0xFF1F1629),
            title = { Text(aiLyricsText) },
            description = { Text(aiLyricsDesc) },
            onClick = { navController.navigate("settings/ai") }
          )
        )
      }
    }

    val libraryGroup = buildList {
      if (matches("listening summary", "history", "stats")) {
        add(
          Material3SettingsItem(
            icon = painterResource(echo.music.iad1tya.R.drawable.history),
            iconBackgroundColor = TuneifyTokens.Pink,
            title = { Text(stringResource(echo.music.iad1tya.R.string.listening_summary)) },
            description = {
              Text(stringResource(echo.music.iad1tya.R.string.listening_summary_desc))
            },
            onClick = { navController.navigate("settings/listening_summary") }
          )
        )
      }
      if (matches("podcasts", "shows", "episodes")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.radio),
            iconBackgroundColor = TuneifyTokens.Coral,
            title = { Text("Podcasts") },
            description = { Text("Browse shows, episodes & continue listening") },
            onClick = { navController.navigate("podcasts") }
          )
        )
      }
      if (matches("disliked", "excluded", "hidden")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.thumb_down),
            iconBackgroundColor = TuneifyTokens.Amber,
            title = { Text("Disliked Songs") },
            description = { Text("Manage tracks excluded from recommendations") },
            onClick = { navController.navigate("disliked_songs") }
          )
        )
      }
      if (matches(contentText, contentDesc, "language", "country", "lyrics")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == contentText),
            icon = painterResource(R.drawable.language),
            iconBackgroundColor = TuneifyTokens.Mint,
            title = { Text(contentText) },
            description = { Text(contentDesc) },
            onClick = { navController.navigate("settings/content") }
          )
        )
      }
      if (matches(storageText, storageDesc, "cache", "downloads")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == storageText),
            icon = painterResource(R.drawable.storage),
            iconBackgroundColor = TuneifyTokens.Teal,
            title = { Text(storageText) },
            description = { Text(storageDesc) },
            onClick = { navController.navigate("settings/storage") }
          )
        )
      }
      if (matches(backupText, backupDesc)) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == backupText),
            icon = painterResource(R.drawable.restore),
            iconBackgroundColor = TuneifyTokens.Amber,
            title = { Text(backupText) },
            description = { Text(backupDesc) },
            onClick = { navController.navigate("settings/backup_restore") }
          )
        )
      }
      if (matches(privacyText, privacyDesc)) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == privacyText),
            icon = painterResource(R.drawable.security),
            iconBackgroundColor = TuneifyTokens.Forest,
            title = { Text(privacyText) },
            description = { Text(privacyDesc) },
            onClick = { navController.navigate("settings/privacy") }
          )
        )
      }
      if (matches("jellyfin", "cloud", "server")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.ic_jellyfin),
            iconBackgroundColor = TuneifyTokens.Sky,
            title = { Text("Jellyfin") },
            description = { Text("Connect your Jellyfin media server") },
            onClick = { navController.navigate("settings/cloud/jellyfin/login") }
          )
        )
      }
      if (matches("navidrome", "subsonic", "cloud", "server")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.ic_navidrome),
            iconBackgroundColor = TuneifyTokens.Forest,
            title = { Text("Navidrome / Subsonic") },
            description = { Text("Connect your Navidrome or Subsonic server") },
            onClick = { navController.navigate("settings/cloud/navidrome/login") }
          )
        )
      }
    }

    val systemGroup = buildList {
      if (matches(systemUpdateText, systemUpdateDesc)) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == systemUpdateText),
            icon =
              painterResource(
                if (isUpdateAvailable) R.drawable.ic_launcher_nobg else R.drawable.update
              ),
            iconBackgroundColor = TuneifyTokens.Olive,
            title = { Text(systemUpdateText) },
            description =
              if (isUpdateAvailable) {
                {
                  Text(
                    text = stringResource(R.string.update_available),
                    color = MaterialTheme.colorScheme.error
                  )
                }
              } else {
                { Text(systemUpdateDesc) }
              },
            onClick = { navController.navigate("settings/update") }
          )
        )
      }
      if (matches("troubleshoot", "fix", "stuck", "not playing", "loading", "diagnostics")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "Troubleshoot"),
            icon = painterResource(R.drawable.ic_troubleshoot),
            iconBackgroundColor = TuneifyTokens.Olive,
            title = { Text("Troubleshoot") },
            description = { Text("Fix music stuck loading or not playing") },
            onClick = { navController.navigate("settings/troubleshoot") }
          )
        )
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && matches("supported links", "app linking")) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == "supported links"),
            icon = painterResource(R.drawable.link),
            iconBackgroundColor = TuneifyTokens.Sky,
            title = { Text("Supported Links") },
            description = { Text("App linking settings") },
            onClick = {
              try {
                val intent =
                  Intent(
                    Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                  )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
              } catch (e: Exception) {
                when (e) {
                  is ActivityNotFoundException,
                  is SecurityException -> {
                    Toast.makeText(context, "Cannot open settings", Toast.LENGTH_SHORT).show()
                  }
                  else -> {
                    Toast.makeText(context, "An error occurred", Toast.LENGTH_SHORT).show()
                  }
                }
              }
            }
          )
        )
      }
      if (matches(aboutText, aboutDesc)) {
        add(
          Material3SettingsItem(
            isHighlighted = (highlightKey == aboutText),
            icon = painterResource(R.drawable.info),
            title = { Text(aboutText) },
            description = { Text(aboutDesc) },
            onClick = { navController.navigate("settings/about") }
          )
        )
      }
    }

    val newYear2027Group = buildList {
      if (matches("new year", "2027", "theme", "effects", "champagne", "gold", "celebration", "sparkles")) {
        add(
          Material3SettingsItem(
            icon = rememberVectorPainter(Icons.Rounded.AutoAwesome),
            iconBackgroundColor = NewYear2027Tokens.Champagne,
            title = { Text("New Year 2027 theme & effects") },
            description = { Text("Warm espresso-gold palette, top bloom & gentle starlight dust") },
            trailingContent = {
              Switch(
                checked = ny2027Effects,
                onCheckedChange = { onNy2027EffectsChange(it) }
              )
            },
            onClick = { onNy2027EffectsChange(!ny2027Effects) }
          )
        )
      }
      if (matches("2027 picks", "new year", "party", "curated", "picks")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.music_note),
            iconBackgroundColor = NewYear2027Tokens.DarkPrimaryContainer,
            title = { Text("Open 2027 Picks") },
            description = { Text("Curated song-only party, Bollywood, Punjabi, EDM & chill shelves") },
            onClick = { navController.navigate("new_year_2027_picks") }
          )
        )
      }
      if (matches("replay", "intro", "wish", "splash", "2027", "greeting")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.replay),
            iconBackgroundColor = NewYear2027Tokens.DarkSurfaceContainerHighest,
            title = { Text("Replay Intro & Wish") },
            description = { Text("Watch the 2026 → 2027 balloon splash and wish popup again") },
            onClick = { ny2027Actions.replayIntroAndWish() }
          )
        )
      }
      if (matches("spotify import", "import", "playlist", "spotify")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.playlist_add),
            iconBackgroundColor = TuneifyTokens.Mint,
            title = { Text("Spotify Import") },
            description = { Text("Bring your Spotify playlists straight into Tuneify") },
            onClick = { navController.navigate("settings/spotify_import") }
          )
        )
      }
      if (matches("stats", "listening stats", "history")) {
        add(
          Material3SettingsItem(
            icon = painterResource(R.drawable.history),
            iconBackgroundColor = NewYear2027Tokens.DarkSecondary,
            title = { Text("Listening Stats") },
            description = { Text("Top songs, artists, albums & listening insights") },
            onClick = { navController.navigate("stats") }
          )
        )
      }
    }

    val itemsList = newYear2027Group + accountGroup + audioGroup + personalizeGroup + libraryGroup + systemGroup

    val finalItemsList =
      if (searchQuery.isNotEmpty()) {
        val subSettings = getAllSearchableSettings()

        val matchedSubSettings =
          subSettings
            .filter {
              it.title.lowercase().contains(searchLower) ||
                (it.description?.lowercase()?.contains(searchLower) == true)
            }
            .map { setting ->
              Material3SettingsItem(
                icon = painterResource(R.drawable.search),
                title = { Text(setting.title) },
                description = {
                  if (setting.description != null) {
                    Text("${setting.category} • ${setting.description}")
                  } else {
                    Text(setting.category)
                  }
                },
                onClick = {
                  val encodedTitle = android.net.Uri.encode(setting.title)
                  val finalRoute =
                    if (setting.route.contains("?")) "${setting.route}&highlightKey=$encodedTitle"
                    else "${setting.route}?highlightKey=$encodedTitle"
                  navController.navigate(finalRoute)
                }
              )
            }

        itemsList + matchedSubSettings
      } else {
        itemsList
      }

    if (searchQuery.isNotEmpty() && finalItemsList.isEmpty()) {
      Spacer(modifier = Modifier.height(32.dp))
      Text(
        text = "No settings found for \"$searchQuery\"",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
      )
    } else if (searchQuery.isNotEmpty()) {
      Spacer(modifier = Modifier.height(16.dp))
      Material3SettingsGroup(scrollState = scrollState, items = finalItemsList)
    } else {
      Spacer(modifier = Modifier.height(16.dp))

      if (newYear2027Group.isNotEmpty()) {
        Material3SettingsGroup(
          title = "New Year 2027 & Imports",
          scrollState = scrollState,
          items = newYear2027Group
        )
        Spacer(modifier = Modifier.height(20.dp))
      }
      if (accountGroup.isNotEmpty()) {
        Material3SettingsGroup(
          title = stringResource(R.string.settings_group_account),
          scrollState = scrollState,
          items = accountGroup
        )
        Spacer(modifier = Modifier.height(20.dp))
      }
      if (audioGroup.isNotEmpty()) {
        Material3SettingsGroup(
          title = "Audio & Playback",
          scrollState = scrollState,
          items = audioGroup
        )
        Spacer(modifier = Modifier.height(20.dp))
      }
      if (personalizeGroup.isNotEmpty()) {
        Material3SettingsGroup(
          title = "Personalization & AI",
          scrollState = scrollState,
          items = personalizeGroup
        )
        Spacer(modifier = Modifier.height(20.dp))
      }
      if (libraryGroup.isNotEmpty()) {
        Material3SettingsGroup(
          title = "Library & Data",
          scrollState = scrollState,
          items = libraryGroup
        )
        Spacer(modifier = Modifier.height(20.dp))
      }
      if (systemGroup.isNotEmpty()) {
        Material3SettingsGroup(
          title = "System & About",
          scrollState = scrollState,
          items = systemGroup
        )
      }
    }

    Spacer(modifier = Modifier.height(50.dp))
    Spacer(
      Modifier.windowInsetsPadding(
        LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom)
      )
    )
  }

      TopAppBar(
        title = {
          androidx.compose.animation.AnimatedVisibility(
            visible = scrollState.value > 100,
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut()
          ) {
            Text(
              text = stringResource(R.string.settings),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = navController::navigateUp, onLongClick = navController::backToMain) {
            Icon(
              painterResource(R.drawable.arrow_back),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurface
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.Transparent,
          scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        )
      )
    }
  }
}
