package echo.music.iad1tya.ui.screens.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import echo.music.iad1tya.ui.component.glass.DynamicArtworkBackground
import echo.music.iad1tya.ui.component.glass.LocalDynamicAccentColor
import echo.music.iad1tya.ui.component.glass.TuneifyGlassTokens
import echo.music.iad1tya.ui.component.glass.dynamicGlassBase
import echo.music.iad1tya.ui.component.glass.dynamicGlassSurface
import echo.music.iad1tya.ui.theme.TuneifyTokens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Alignment
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.music.innertube.YouTube.SearchFilter.Companion.FILTER_ALBUM
import com.music.innertube.YouTube.SearchFilter.Companion.FILTER_ARTIST
import com.music.innertube.YouTube.SearchFilter.Companion.FILTER_COMMUNITY_PLAYLIST
import com.music.innertube.YouTube.SearchFilter.Companion.FILTER_FEATURED_PLAYLIST
import com.music.innertube.YouTube.SearchFilter.Companion.FILTER_SONG
import com.music.innertube.YouTube.SearchFilter.Companion.FILTER_VIDEO
import com.music.innertube.models.AlbumItem
import com.music.innertube.models.ArtistItem
import com.music.innertube.models.PlaylistItem
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import com.music.innertube.models.YTItem
import echo.music.iad1tya.LocalDatabase
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.MiniPlayerBottomSpacing
import echo.music.iad1tya.constants.MiniPlayerHeight
import echo.music.iad1tya.constants.NavigationBarHeight
import echo.music.iad1tya.constants.PauseSearchHistoryKey
import echo.music.iad1tya.db.entities.SearchHistory
import echo.music.iad1tya.models.toMediaMetadata
import echo.music.iad1tya.playback.queues.YouTubeQueue
import echo.music.iad1tya.ui.component.ChipsRow
import echo.music.iad1tya.ui.component.EmptyPlaceholder
import echo.music.iad1tya.ui.component.LocalMenuState
import echo.music.iad1tya.ui.component.NavigationTitle
import echo.music.iad1tya.ui.component.YouTubeListItem
import echo.music.iad1tya.ui.component.shimmer.ListItemPlaceHolder
import echo.music.iad1tya.ui.component.shimmer.ShimmerHost
import echo.music.iad1tya.ui.menu.YouTubeAlbumMenu
import echo.music.iad1tya.ui.menu.YouTubeArtistMenu
import echo.music.iad1tya.ui.menu.YouTubePlaylistMenu
import echo.music.iad1tya.ui.menu.YouTubeSongMenu
import echo.music.iad1tya.utils.listItemShape
import echo.music.iad1tya.utils.rememberPreference
import echo.music.iad1tya.viewmodels.OnlineSearchViewModel
import java.net.URLDecoder
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnlineSearchResult(
  navController: NavController,
  viewModel: OnlineSearchViewModel = hiltViewModel(),
  pureBlack: Boolean = false
) {
  val database = LocalDatabase.current
  val menuState = LocalMenuState.current
  val playerConnection = LocalPlayerConnection.current ?: return
  val haptic = LocalHapticFeedback.current
  val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()
  val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

  val coroutineScope = rememberCoroutineScope()
  val lazyListState = rememberLazyListState()
  val focusManager = LocalFocusManager.current
  val focusRequester = remember { FocusRequester() }

  var isSearchFocused by remember { mutableStateOf(false) }

  val pauseSearchHistory by rememberPreference(PauseSearchHistoryKey, defaultValue = false)

  BackHandler(enabled = isSearchFocused) {
    isSearchFocused = false
    focusManager.clearFocus()
  }

  val encodedQuery = navController.currentBackStackEntry?.arguments?.getString("query") ?: ""
  val decodedQuery =
    remember(encodedQuery) {
      try {
        URLDecoder.decode(encodedQuery, "UTF-8")
      } catch (e: Exception) {
        encodedQuery
      }
    }

  var query by
    rememberSaveable(stateSaver = TextFieldValue.Saver) {
      mutableStateOf(TextFieldValue(decodedQuery, TextRange(decodedQuery.length)))
    }

  val keyboardController = LocalSoftwareKeyboardController.current

  val onSearch: (String) -> Unit = remember {
    { searchQuery ->
      if (searchQuery.isNotEmpty()) {
        isSearchFocused = false
        focusManager.clearFocus()
        keyboardController?.hide()

        navController.navigate("search/${URLEncoder.encode(searchQuery.trim(), "UTF-8")}") {
          popUpTo("search/${URLEncoder.encode(decodedQuery, "UTF-8")}") { inclusive = true }

          if (!pauseSearchHistory) {
            coroutineScope.launch(Dispatchers.IO) {
              database.query { insert(SearchHistory(query = searchQuery)) }
            }
          }
        }
      }
    }
  }

  LaunchedEffect(decodedQuery) {
    query = TextFieldValue(decodedQuery, TextRange(decodedQuery.length))
  }

  val searchFilter by viewModel.filter.collectAsState()
  val searchSummary = viewModel.summaryPage
  val itemsPage by
    remember(searchFilter) {
      derivedStateOf { searchFilter?.value?.let { viewModel.viewStateMap[it] } }
    }

  LaunchedEffect(lazyListState) {
    snapshotFlow { lazyListState.layoutInfo.visibleItemsInfo.any { it.key == "loading" } }
      .collect { shouldLoadMore ->
        if (!shouldLoadMore) return@collect
        viewModel.loadMore()
      }
  }

  val ytItemContent: @Composable LazyItemScope.(YTItem, Int, Int) -> Unit =
    { item: YTItem, index: Int, size: Int ->
      val longClick = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        menuState.show {
          when (item) {
            is SongItem ->
              YouTubeSongMenu(
                song = item,
                navController = navController,
                onDismiss = menuState::dismiss,
              )
            is AlbumItem ->
              YouTubeAlbumMenu(
                albumItem = item,
                navController = navController,
                onDismiss = menuState::dismiss,
              )
            is ArtistItem ->
              YouTubeArtistMenu(
                artist = item,
                onDismiss = menuState::dismiss,
              )
            is PlaylistItem ->
              YouTubePlaylistMenu(
                playlist = item,
                coroutineScope = coroutineScope,
                onDismiss = menuState::dismiss,
              )
          }
        }
      }
      val isItemActive = when (item) {
        is SongItem -> mediaMetadata?.id == item.id
        is AlbumItem -> mediaMetadata?.album?.id == item.id
        else -> false
      }
      val cardShape = RoundedCornerShape(16.dp)

      val cardAccent = LocalDynamicAccentColor.current
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp)
          .shadow(elevation = 6.dp, shape = cardShape, ambientColor = Color(0x60000000), spotColor = Color(0x40000000))
          .clip(cardShape)
          .background(
            if (isItemActive) dynamicGlassSurface(cardAccent, alpha = 0.34f, tintWeight = 0.24f)
            else dynamicGlassSurface(cardAccent, alpha = 0.20f, tintWeight = 0.14f),
            cardShape
          )
          .border(
            width = 1.dp,
            brush = Brush.linearGradient(
              if (isItemActive) listOf(cardAccent.copy(0.65f), Color(0x20FFFFFF))
              else listOf(Color(0x2EFFFFFF), Color(0x10FFFFFF))
            ),
            shape = cardShape
          )
          .combinedClickable(
            onClick = {
              when (item) {
                is SongItem -> {
                  if (item.id == mediaMetadata?.id) {
                    playerConnection.togglePlayPause()
                  } else {
                    playerConnection.playQueue(
                      YouTubeQueue.radio(item.toMediaMetadata())
                    )
                  }
                }
                is AlbumItem -> navController.navigate("album/${item.id}")
                is ArtistItem -> navController.navigate("artist/${item.id}")
                is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
              }
            },
            onLongClick = longClick,
          )
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .animateItem()
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          // Thumbnail
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(dynamicGlassBase(cardAccent))
          ) {
            if (!item.thumbnail.isNullOrBlank()) {
              AsyncImage(
                model = item.thumbnail,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
          }

          Spacer(Modifier.width(14.dp))

          // Title and Subtitle
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.title,
              color = if (isItemActive) LocalDynamicAccentColor.current else Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            val subtitle = when (item) {
              is SongItem -> item.artists.joinToString { it.name }
              is AlbumItem -> item.artists?.joinToString { it.name } ?: "Album"
              is ArtistItem -> "Artist"
              is PlaylistItem -> item.author?.name ?: "Playlist"
              else -> ""
            }
            Text(
              text = subtitle,
              color = TuneifyGlassTokens.TextSecondary,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Spacer(Modifier.width(8.dp))

          // Trailing options button
          IconButton(onClick = longClick) {
            Icon(
              painter = painterResource(R.drawable.more_vert),
              contentDescription = null,
              tint = Color.White.copy(alpha = 0.7f),
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }
    }

  val dynamicAccent = LocalDynamicAccentColor.current

  DynamicArtworkBackground(accentColor = dynamicAccent) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top))
    ) {
      val isDark = isSystemInDarkTheme()
      OutlinedTextField(
        value = query,
        onValueChange = { newQuery -> query = newQuery },
        placeholder = {
          Text(
            text = stringResource(R.string.search_yt_music),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.6f)
          )
        },
        leadingIcon = {
          IconButton(onClick = { navController.navigateUp() }) {
            Icon(
              painter = painterResource(R.drawable.arrow_back),
              contentDescription = stringResource(R.string.dismiss),
              tint = dynamicAccent
            )
          }
        },
        trailingIcon = {
          if (query.text.isNotEmpty()) {
            IconButton(onClick = { query = TextFieldValue("") }) {
              Icon(
                painter = painterResource(R.drawable.close),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f)
              )
            }
          }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch(query.text) }),
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = dynamicGlassSurface(dynamicAccent, alpha = 0.28f),
            unfocusedContainerColor = dynamicGlassSurface(dynamicAccent, alpha = 0.20f),
            focusedBorderColor = dynamicAccent.copy(alpha = 0.8f),
            unfocusedBorderColor = Color(0x2AFFFFFF),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
          ),
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
              if (focusState.isFocused) {
                isSearchFocused = true
              }
            }
      )

    Box(modifier = Modifier.weight(1f)) {
      if (!isSearchFocused) {
        Column(modifier = Modifier.fillMaxWidth()) {
          ChipsRow(
            chips =
              listOf(
                null to stringResource(R.string.filter_all),
                FILTER_SONG to stringResource(R.string.filter_songs),
                FILTER_VIDEO to stringResource(R.string.filter_videos),
                FILTER_ALBUM to stringResource(R.string.filter_albums),
                FILTER_ARTIST to stringResource(R.string.filter_artists),
                FILTER_COMMUNITY_PLAYLIST to stringResource(R.string.filter_community_playlists),
                FILTER_FEATURED_PLAYLIST to stringResource(R.string.filter_featured_playlists),
              ),
            currentValue = searchFilter,
            onValueUpdate = {
              if (viewModel.filter.value != it) {
                viewModel.filter.value = it
              }
              coroutineScope.launch { lazyListState.animateScrollToItem(0) }
            },
            modifier = Modifier.fillMaxWidth()
          )

          val summariesForAll = searchSummary?.summaries.orEmpty()
          val allItemsForAll = remember(summariesForAll) { summariesForAll.flatMap { it.items } }
          val topResultForAll = remember(summariesForAll, allItemsForAll) {
            val topSection = summariesForAll.firstOrNull {
              it.title.contains("Top", ignoreCase = true)
            }?.items?.firstOrNull()
            if (topSection is SongItem) topSection
            else allItemsForAll.firstOrNull { it is SongItem } ?: topSection ?: allItemsForAll.firstOrNull()
          }
          val moreFromYouTubeForAll = remember(summariesForAll, allItemsForAll, topResultForAll) {
            if (topResultForAll == null) emptyList()
            else allItemsForAll.filter { cand ->
              if (cand.id == topResultForAll.id) return@filter false
              val t = cand.title.lowercase()
              val isRemixOrCommunity = t.contains("slowed") || t.contains("reverb") ||
                t.contains("remix") || t.contains("lofi") || t.contains("lo-fi") ||
                t.contains("sped up") || t.contains("8d") || t.contains("mashup") ||
                t.contains("cover") || t.contains("edit") || t.contains("status")
              val isVideo = summariesForAll.any { s ->
                s.title.contains("video", ignoreCase = true) && s.items.any { it.id == cand.id }
              }
              (cand is SongItem && isRemixOrCommunity) || isVideo
            }.distinctBy { it.id }.take(3)
          }
          val hiddenIdsForAll = remember(topResultForAll, moreFromYouTubeForAll) {
            buildSet {
              topResultForAll?.id?.let(::add)
              moreFromYouTubeForAll.forEach { add(it.id) }
            }
          }

          LazyColumn(
            state = lazyListState,
            contentPadding = WindowInsets.systemBars.only(WindowInsetsSides.Bottom).asPaddingValues(),
            modifier = Modifier.fillMaxWidth()
          ) {
            if (searchFilter == null) {
              val summaries = summariesForAll
              val topResult = topResultForAll
              val moreFromYouTube = moreFromYouTubeForAll
              val hiddenIds = hiddenIdsForAll

              if (topResult != null) {
                item(key = "yt_top_result_card_${topResult.id}") {
                  val cardShape = RoundedCornerShape(20.dp)
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 16.dp, vertical = 8.dp)
                      .clip(cardShape)
                      .background(Color(0xFF141417), cardShape)
                      .border(1.dp, Color(0x18FFFFFF), cardShape)
                      .padding(16.dp)
                      .animateItem()
                  ) {
                    // Header row: square art + title/subtitle + overflow menu
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .combinedClickable(
                          onClick = {
                            when (topResult) {
                              is SongItem -> playerConnection.playQueue(
                                YouTubeQueue.radio(topResult.toMediaMetadata())
                              )
                              is AlbumItem -> navController.navigate("album/${topResult.id}")
                              is ArtistItem -> navController.navigate("artist/${topResult.id}")
                              is PlaylistItem -> navController.navigate("online_playlist/${topResult.id}")
                            }
                          },
                          onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuState.show {
                              when (topResult) {
                                is SongItem -> YouTubeSongMenu(song = topResult, navController = navController, onDismiss = menuState::dismiss)
                                is AlbumItem -> YouTubeAlbumMenu(albumItem = topResult, navController = navController, onDismiss = menuState::dismiss)
                                is ArtistItem -> YouTubeArtistMenu(artist = topResult, onDismiss = menuState::dismiss)
                                is PlaylistItem -> YouTubePlaylistMenu(playlist = topResult, coroutineScope = coroutineScope, onDismiss = menuState::dismiss)
                              }
                            }
                          }
                        ),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      AsyncImage(
                        model = topResult.thumbnail,
                        contentDescription = topResult.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .size(64.dp)
                          .clip(RoundedCornerShape(if (topResult is ArtistItem) 32.dp else 10.dp))
                          .background(Color(0xFF222226))
                      )
                      Spacer(Modifier.width(14.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = topResult.title,
                          color = Color.White,
                          fontSize = 18.sp,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        val typeLabel = when (topResult) {
                          is SongItem -> "Song • ${topResult.artists.joinToString { it.name }}"
                          is AlbumItem -> "Album • ${topResult.artists?.joinToString { it.name }.orEmpty()}"
                          is ArtistItem -> "Artist"
                          is PlaylistItem -> "Playlist • ${topResult.author?.name.orEmpty()}"
                        }
                        Text(
                          text = typeLabel,
                          color = Color(0xFFA0A0A8),
                          fontSize = 13.sp,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                      }
                      IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        menuState.show {
                          when (topResult) {
                            is SongItem -> YouTubeSongMenu(song = topResult, navController = navController, onDismiss = menuState::dismiss)
                            is AlbumItem -> YouTubeAlbumMenu(albumItem = topResult, navController = navController, onDismiss = menuState::dismiss)
                            is ArtistItem -> YouTubeArtistMenu(artist = topResult, onDismiss = menuState::dismiss)
                            is PlaylistItem -> YouTubePlaylistMenu(playlist = topResult, coroutineScope = coroutineScope, onDismiss = menuState::dismiss)
                          }
                        }
                      }) {
                        Icon(
                          painter = painterResource(R.drawable.more_vert),
                          contentDescription = null,
                          tint = Color(0xFFA0A0A8),
                          modifier = Modifier.size(20.dp)
                        )
                      }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Side-by-side white Play pill + dark Save/Explore pill (matching YT Music)
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                    ) {
                      Row(
                        modifier = Modifier
                          .weight(1f)
                          .height(42.dp)
                          .clip(RoundedCornerShape(21.dp))
                          .background(Color.White)
                          .combinedClickable(
                            onClick = {
                              when (topResult) {
                                is SongItem -> playerConnection.playQueue(
                                  YouTubeQueue.radio(topResult.toMediaMetadata())
                                )
                                is AlbumItem -> navController.navigate("album/${topResult.id}")
                                is ArtistItem -> navController.navigate("artist/${topResult.id}")
                                is PlaylistItem -> navController.navigate("online_playlist/${topResult.id}")
                              }
                            }
                          ),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Icon(
                          painter = painterResource(R.drawable.play),
                          contentDescription = null,
                          tint = Color.Black,
                          modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Play", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                      }

                      Row(
                        modifier = Modifier
                          .weight(1f)
                          .height(42.dp)
                          .clip(RoundedCornerShape(21.dp))
                          .background(Color(0xFF26262B))
                          .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(21.dp))
                          .combinedClickable(
                            onClick = {
                              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                              menuState.show {
                                when (topResult) {
                                  is SongItem -> YouTubeSongMenu(song = topResult, navController = navController, onDismiss = menuState::dismiss)
                                  is AlbumItem -> YouTubeAlbumMenu(albumItem = topResult, navController = navController, onDismiss = menuState::dismiss)
                                  is ArtistItem -> YouTubeArtistMenu(artist = topResult, onDismiss = menuState::dismiss)
                                  is PlaylistItem -> YouTubePlaylistMenu(playlist = topResult, coroutineScope = coroutineScope, onDismiss = menuState::dismiss)
                                }
                              }
                            }
                          ),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Icon(
                          painter = painterResource(R.drawable.playlist_add),
                          contentDescription = null,
                          tint = Color.White,
                          modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Save", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                      }
                    }

                    // Nested "MORE FROM YOUTUBE" variants section
                    if (moreFromYouTube.isNotEmpty()) {
                      Spacer(Modifier.height(14.dp))
                      Box(
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(0.8.dp)
                          .background(Color(0x1AFFFFFF))
                      )
                      Spacer(Modifier.height(12.dp))
                      Text(
                        text = "MORE FROM YOUTUBE",
                        color = Color(0xFF9A9AA2),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                      )
                      moreFromYouTube.forEach { vid ->
                        val low = vid.title.lowercase()
                        val badge = when {
                          low.contains("remix") || low.contains("slowed") || low.contains("reverb") ||
                            low.contains("lofi") || low.contains("lo-fi") || low.contains("sped up") ||
                            low.contains("8d") || low.contains("mashup") -> "REMIX"
                          low.contains("live") || low.contains("unplugged") -> "LIVE"
                          low.contains("cover") -> "COVER"
                          else -> "VIDEO"
                        }
                        Row(
                          modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .combinedClickable(
                              onClick = {
                                if (vid is SongItem) {
                                  playerConnection.playQueue(
                                    YouTubeQueue.radio(vid.toMediaMetadata())
                                  )
                                }
                              },
                              onLongClick = {
                                if (vid is SongItem) {
                                  menuState.show {
                                    YouTubeSongMenu(song = vid, navController = navController, onDismiss = menuState::dismiss)
                                  }
                                }
                              }
                            )
                            .padding(vertical = 6.dp),
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          AsyncImage(
                            model = vid.thumbnail,
                            contentDescription = vid.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                              .width(72.dp)
                              .height(40.dp)
                              .clip(RoundedCornerShape(6.dp))
                              .background(Color(0xFF222226))
                          )
                          Spacer(Modifier.width(12.dp))
                          Column(modifier = Modifier.weight(1f)) {
                            Text(
                              text = vid.title,
                              color = Color.White,
                              fontSize = 13.5.sp,
                              fontWeight = FontWeight.Medium,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                              Box(
                                modifier = Modifier
                                  .clip(RoundedCornerShape(3.dp))
                                  .background(Color(0xFF2B2B30))
                                  .padding(horizontal = 5.dp, vertical = 1.dp)
                              ) {
                                Text(
                                  text = badge,
                                  color = Color(0xFFD0D0D6),
                                  fontSize = 9.5.sp,
                                  fontWeight = FontWeight.Bold
                                )
                              }
                              Spacer(Modifier.width(6.dp))
                              val meta = (vid as? SongItem)?.artists?.joinToString { it.name }.orEmpty()
                              Text(
                                text = meta,
                                color = Color(0xFF9A9AA2),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                              )
                            }
                          }
                          IconButton(onClick = {
                            if (vid is SongItem) {
                              menuState.show {
                                YouTubeSongMenu(song = vid, navController = navController, onDismiss = menuState::dismiss)
                              }
                            }
                          }) {
                            Icon(
                              painter = painterResource(R.drawable.more_vert),
                              contentDescription = null,
                              tint = Color(0xFF9A9AA2),
                              modifier = Modifier.size(18.dp)
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }

              summaries.forEach { summary ->
                val visibleItems = summary.items.filterNot { it.id in hiddenIds }
                if (visibleItems.isEmpty()) return@forEach
                if (!summary.title.contains("Top", ignoreCase = true)) {
                  item { NavigationTitle(summary.title) }
                }

                itemsIndexed(
                  items = visibleItems,
                  key = { index, item -> "${summary.title}/${item.id}/$index" },
                ) { index, item ->
                  ytItemContent(item, index, visibleItems.size)
                }
              }

              if (searchSummary?.summaries?.isEmpty() == true) {
                item {
                  EmptyPlaceholder(
                    icon = R.drawable.search,
                    text = stringResource(R.string.no_results_found),
                  )
                }
              }
            } else {
              itemsIndexed(
                items = itemsPage?.items.orEmpty().distinctBy { it.id },
                key = { _, it -> "filtered_${it.id}" },
              ) { index, item ->
                ytItemContent(item, index, itemsPage?.items.orEmpty().distinctBy { it.id }.size)
              }

              if (itemsPage?.continuation != null) {
                item(key = "loading") { ShimmerHost { repeat(3) { ListItemPlaceHolder() } } }
              }

              if (itemsPage?.items?.isEmpty() == true) {
                item {
                  EmptyPlaceholder(
                    icon = R.drawable.search,
                    text = stringResource(R.string.no_results_found),
                  )
                }
              }
            }

            if (
              searchFilter == null && searchSummary == null ||
                searchFilter != null && itemsPage == null
            ) {
              item { ShimmerHost { repeat(8) { ListItemPlaceHolder() } } }
            }

            item(key = "bottom_spacer") {
              Spacer(
                modifier =
                  Modifier.height(MiniPlayerHeight + MiniPlayerBottomSpacing + NavigationBarHeight)
              )
            }
          }
        }
      } else {
        OnlineSearchScreen(
          query = query.text,
          onQueryChange = { query = it },
          navController = navController,
          onSearch = onSearch,
          onDismiss = {
            isSearchFocused = false
            focusManager.clearFocus()
          },
          pureBlack = pureBlack
        )
      }
    }
  }
}
}
