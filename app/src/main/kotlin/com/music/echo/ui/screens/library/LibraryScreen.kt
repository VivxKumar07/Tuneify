package echo.music.iad1tya.ui.screens.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.luminance
import echo.music.iad1tya.ui.component.NewYear2027Tokens
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import echo.music.iad1tya.LocalPlayerAwareWindowInsets
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.ChipSortTypeKey
import echo.music.iad1tya.constants.LibraryFilter
import echo.music.iad1tya.ui.component.ChipsRow
import echo.music.iad1tya.ui.component.DefaultDialog
import echo.music.iad1tya.ui.component.Material3SettingsGroup
import echo.music.iad1tya.ui.component.Material3SettingsItem
import echo.music.iad1tya.ui.component.TextFieldDialog
import echo.music.iad1tya.ui.theme.TuneifyTokens
import echo.music.iad1tya.ui.component.glass.DynamicArtworkBackground
import echo.music.iad1tya.ui.component.glass.LocalDynamicAccentColor
import echo.music.iad1tya.ui.component.glass.TuneifyGlassTokens
import echo.music.iad1tya.utils.onlinePlaylistIdFromUrl
import echo.music.iad1tya.utils.onlinePlaylistRoute
import echo.music.iad1tya.utils.rememberEnumPreference

@Composable
fun LibraryScreen(navController: NavController) {
  var filterType by rememberEnumPreference(ChipSortTypeKey, LibraryFilter.LIBRARY)
  var showFabMenu by remember { mutableStateOf(false) }
  var showImportMenu by remember { mutableStateOf(false) }
  var showYoutubeImportDialog by remember { mutableStateOf(false) }
  var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
  var showCreatePlaylistOptionsDialog by rememberSaveable { mutableStateOf(false) }
  var showTasteGenerationDialog by rememberSaveable { mutableStateOf(false) }
  var showAiPlaylistDialog by rememberSaveable { mutableStateOf(false) }
  val context = LocalContext.current

  BackHandler(enabled = filterType != LibraryFilter.LIBRARY) { filterType = LibraryFilter.LIBRARY }

  val filterContent =
    @Composable {
      Column {
        ChipsRow(
          chips =
            listOf(
              LibraryFilter.PLAYLISTS to stringResource(R.string.filter_playlists),
              LibraryFilter.SONGS to stringResource(R.string.filter_songs),
              LibraryFilter.ALBUMS to stringResource(R.string.filter_albums),
              LibraryFilter.ARTISTS to stringResource(R.string.filter_artists),
              LibraryFilter.LOCAL to stringResource(R.string.filter_local),
            ),
          currentValue = filterType,
          onValueUpdate = {
            filterType =
              if (filterType == it) {
                LibraryFilter.LIBRARY
              } else {
                it
              }
          },
        )
        // Quick action chips matching Desktop v1.3.1 (2027 Picks uses PrimaryContainer + gold rim)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
          val picksShape = RoundedCornerShape(12.dp)
          val picksBg = MaterialTheme.colorScheme.primaryContainer
          val picksRim = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
          val picksIconTint = if (isDark) NewYear2027Tokens.Champagne else MaterialTheme.colorScheme.primary

          Row(
            modifier =
              Modifier.height(36.dp)
                .clip(picksShape)
                .background(picksBg, picksShape)
                .border(1.dp, picksRim, picksShape)
                .clickable { navController.navigate("new_year_2027_picks") }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = picksIconTint,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "2027 Picks",
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }

          listOf(
            Triple("Spotify Import", R.drawable.music_note) { navController.navigate("settings/spotify_import") },
            Triple("Listening Stats", R.drawable.history) { navController.navigate("stats") },
          ).forEach { (label, iconRes, onTap) ->
            Row(
              modifier =
                Modifier.height(36.dp)
                  .clip(picksShape)
                  .background(MaterialTheme.colorScheme.surfaceContainer, picksShape)
                  .border(1.dp, MaterialTheme.colorScheme.outline, picksShape)
                  .clickable(onClick = onTap)
                  .padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

  val currentInsets = LocalPlayerAwareWindowInsets.current
  val density = LocalDensity.current
  val layoutDirection = LocalLayoutDirection.current
  val fabHeightPlusSpacing = 128.dp
  val newInsets =
    remember(currentInsets, density, layoutDirection) {
      object : WindowInsets {
        override fun getLeft(density: Density, layoutDirection: LayoutDirection) =
          currentInsets.getLeft(density, layoutDirection)

        override fun getTop(density: Density) = currentInsets.getTop(density)

        override fun getRight(density: Density, layoutDirection: LayoutDirection) =
          currentInsets.getRight(density, layoutDirection)

        override fun getBottom(density: Density) =
          currentInsets.getBottom(density) + with(density) { fabHeightPlusSpacing.roundToPx() }
      }
    }

  CompositionLocalProvider(LocalPlayerAwareWindowInsets provides newInsets) {
    DynamicArtworkBackground(accentColor = LocalDynamicAccentColor.current) {
      Box(
        modifier = Modifier.fillMaxSize(),
      ) {
        when (filterType) {
          LibraryFilter.LIBRARY -> LibraryMixScreen(navController, filterContent)
          LibraryFilter.PLAYLISTS -> LibraryPlaylistsScreen(navController, filterContent)
          LibraryFilter.SONGS ->
            LibrarySongsScreen(navController, { filterType = LibraryFilter.LIBRARY })
          LibraryFilter.ALBUMS ->
            LibraryAlbumsScreen(navController, { filterType = LibraryFilter.LIBRARY })
          LibraryFilter.ARTISTS ->
            LibraryArtistsScreen(navController, { filterType = LibraryFilter.LIBRARY })
          LibraryFilter.LOCAL ->
            LocalSongScreen(navController, { filterType = LibraryFilter.LIBRARY }, isEmbedded = true)
        }

        val bottomPadding = with(density) { currentInsets.getBottom(density).toDp() }
        Box(modifier = Modifier.fillMaxSize().padding(end = 16.dp, bottom = bottomPadding + 20.dp)) {
          Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            androidx.compose.material3.FloatingActionButton(
              onClick = { showFabMenu = true },
              shape = CircleShape,
              containerColor = TuneifyGlassTokens.VoltLime,
              contentColor = TuneifyGlassTokens.OnVoltLime,
              elevation =
                androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                  defaultElevation = TuneifyTokens.ElevationMedium,
                  pressedElevation = TuneifyTokens.ElevationLow,
                  focusedElevation = TuneifyTokens.ElevationMedium,
                  hoveredElevation = TuneifyTokens.ElevationMedium
                ),
              modifier = Modifier
            ) {
              Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = "Add"
              )
            }
          }
        }
      }
    }
  }

  if (showFabMenu) {
    @kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    androidx.compose.material3.ModalBottomSheet(
      onDismissRequest = { showFabMenu = false },
      sheetState =
        @kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
        androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
      Column(modifier = Modifier.padding(bottom = 24.dp, start = 16.dp, end = 16.dp)) {
        Material3SettingsGroup(
          compact = true,
          items =
            listOf(
              Material3SettingsItem(
                title = { Text(stringResource(R.string.create_playlist)) },
                icon = painterResource(R.drawable.add),
                onClick = {
                  showFabMenu = false
                  showCreatePlaylistOptionsDialog = true
                }
              ),
              Material3SettingsItem(
                title = { Text("Create from Taste") },
                icon = painterResource(R.drawable.tast),
                tintIcon = false,
                iconShape = androidx.compose.foundation.shape.CircleShape,
                onClick = {
                  showFabMenu = false
                  showTasteGenerationDialog = true
                }
              ),
              Material3SettingsItem(
                title = { Text(stringResource(R.string.import_playlist)) },
                icon = painterResource(R.drawable.download),
                onClick = {
                  showFabMenu = false
                  showImportMenu = true
                }
              )
            )
        )
      }
    }
  }

  if (showImportMenu) {
    @kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    androidx.compose.material3.ModalBottomSheet(
      onDismissRequest = { showImportMenu = false },
      sheetState =
        @kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
        androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
      Column(modifier = Modifier.padding(bottom = 24.dp)) {
        androidx.compose.material3.ListItem(
          headlineContent = { Text(stringResource(R.string.import_from_spotify)) },
          modifier =
            Modifier.clickable {
              showImportMenu = false
              navController.navigate("settings/spotify_import")
            }
        )
        androidx.compose.material3.ListItem(
          headlineContent = { Text(stringResource(R.string.import_from_youtube_music)) },
          modifier =
            Modifier.clickable {
              showImportMenu = false
              showYoutubeImportDialog = true
            }
        )
      }
    }
  }

  if (showYoutubeImportDialog) {
    var url by remember { mutableStateOf(TextFieldValue("")) }
    val invalidUrlMessage = stringResource(R.string.invalid_playlist_url)
    echo.music.iad1tya.ui.component.TextFieldDialog(
      icon = { Icon(painter = painterResource(R.drawable.link), contentDescription = null) },
      title = {
        Column {
          Text(text = stringResource(R.string.import_youtube_music_playlist_title))
          Text(
            text = stringResource(R.string.import_youtube_music_playlist_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
          )
        }
      },
      initialTextFieldValue = url,
      autoFocus = true,
      onDismiss = { showYoutubeImportDialog = false },
      onDone = { finalUrl ->
        val route = onlinePlaylistRoute(onlinePlaylistIdFromUrl(finalUrl))
        if (route != null) {
          navController.navigate(route)
        } else {
          android.widget.Toast.makeText(
              context,
              invalidUrlMessage,
              android.widget.Toast.LENGTH_SHORT
            )
            .show()
        }
        showYoutubeImportDialog = false
      }
    )
  }

  if (showCreatePlaylistDialog) {
    echo.music.iad1tya.ui.component.CreatePlaylistDialog(
      onDismiss = { showCreatePlaylistDialog = false },
      initialTextFieldValue = null,
      allowSyncing = true,
      onPlaylistCreated = { playlistId ->
        showCreatePlaylistDialog = false
        navController.navigate("local_playlist/$playlistId")
      }
    )
  }

  if (showCreatePlaylistOptionsDialog) {
    DefaultDialog(
      onDismiss = { showCreatePlaylistOptionsDialog = false },
      title = { Text(stringResource(R.string.create_playlist)) },
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        androidx.compose.material3.Surface(
          shape = TuneifyTokens.ShapeCard,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth()
        ) {
          echo.music.iad1tya.ui.component.PreferenceEntry(
            icon = { Icon(painter = painterResource(R.drawable.add), contentDescription = null) },
            title = { Text(stringResource(R.string.create_playlist_normally)) },
            description = "Standard playlist creation",
            onClick = {
              showCreatePlaylistOptionsDialog = false
              showCreatePlaylistDialog = true
            }
          )
        }

        androidx.compose.material3.Surface(
          shape = TuneifyTokens.ShapeCard,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth()
        ) {
          echo.music.iad1tya.ui.component.PreferenceEntry(
            icon = {
              androidx.compose.foundation.Image(painter = painterResource(R.drawable.ai_pfp), contentDescription = null, modifier = Modifier.size(24.dp).clip(androidx.compose.foundation.shape.CircleShape))
            },
            title = { Text(stringResource(R.string.create_playlist_with_ai)) },
            description = "AI-powered playlist generation",
            onClick = {
              showCreatePlaylistOptionsDialog = false
              showAiPlaylistDialog = true
            }
          )
        }
      }
    }
  }

  if (showAiPlaylistDialog) {
    echo.music.iad1tya.ui.component.CreateAiPlaylistDialog(
      onDismiss = { showAiPlaylistDialog = false },
      onPlaylistCreated = { playlistId ->
        showAiPlaylistDialog = false
        navController.navigate("local_playlist/$playlistId")
      }
    )
  }

  if (showTasteGenerationDialog) {
    echo.music.iad1tya.ui.component.CreateFromTasteDialog(
      onDismiss = { showTasteGenerationDialog = false },
      onPlaylistCreated = { playlistId ->
        showTasteGenerationDialog = false
        navController.navigate("local_playlist/$playlistId")
      }
    )
  }
}
