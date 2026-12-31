package echo.music.iad1tya.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.music.innertube.YouTube
import com.music.innertube.YouTube.SearchFilter.Companion.FILTER_SONG
import com.music.innertube.models.SongItem
import echo.music.iad1tya.LocalPlayerAwareWindowInsets
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.extensions.toMediaItem
import echo.music.iad1tya.playback.queues.ListQueue
import echo.music.iad1tya.ui.component.GoldCtaButton
import echo.music.iad1tya.ui.component.IconButton
import echo.music.iad1tya.ui.component.NewYear2027FoilBadge
import echo.music.iad1tya.ui.component.NewYear2027Tokens
import echo.music.iad1tya.ui.component.glass.DynamicArtworkBackground
import echo.music.iad1tya.ui.utils.backToMain
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

private data class Ny2027ShelfSpec(
  val title: String,
  val subtitle: String,
  val query: String,
)

private data class Ny2027Shelf(
  val title: String,
  val subtitle: String,
  val items: List<SongItem>,
)

private val Ny2027CuratedShelves = listOf(
  Ny2027ShelfSpec("New Year's Eve Party Anthems", "Upbeat global hits to ring in 2027.", "new year party hits songs"),
  Ny2027ShelfSpec("Bollywood NYE Party Hits", "High-energy dance tracks for the midnight countdown.", "bollywood party dance songs hits"),
  Ny2027ShelfSpec("Punjabi Club & Celebration", "Crowd-favorite bangers to keep the energy high.", "punjabi party hits songs"),
  Ny2027ShelfSpec("Midnight Dance & EDM", "Club-ready beats for entering 2027.", "best dance edm party songs"),
  Ny2027ShelfSpec("Late Night Chill Vibes", "Smooth after-party songs for quiet midnight moments.", "chill midnight vibes songs"),
)

private val BlockedKeywords = listOf(
  "podcast", "news", "episode", "interview", "full show", "talk show",
  "audio book", "audiobook", "bulletin", "headline", "ep.", "ep ",
)

private fun isCleanMusicTrack(song: SongItem): Boolean {
  if (song.id.isBlank() || song.title.isBlank()) return false
  val titleLower = song.title.lowercase()
  val albumLower = song.album?.name?.lowercase().orEmpty()
  val artistLower = song.artists.joinToString(" ") { it.name }.lowercase()
  if (BlockedKeywords.any { kw -> titleLower.contains(kw) || albumLower.contains(kw) }) return false
  if (artistLower.contains("podcast") || artistLower.contains("news")) return false
  // Filter out excessively long mixes/podcasts (> 15 min)
  val duration = song.duration
  if (duration != null && duration > 900) return false
  return true
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewYear2027PicksScreen(navController: NavController) {
  val playerConnection = LocalPlayerConnection.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

  var isLoading by remember { mutableStateOf(true) }
  var errorText by remember { mutableStateOf<String?>(null) }
  var shelves by remember { mutableStateOf<List<Ny2027Shelf>>(emptyList()) }
  var refreshNonce by remember { mutableIntStateOf(0) }

  LaunchedEffect(refreshNonce) {
    isLoading = true
    errorText = null
    try {
      val fetched = coroutineScope {
        Ny2027CuratedShelves.map { spec ->
          async {
            val res = YouTube.search(spec.query, FILTER_SONG).getOrNull()
            val seen = mutableSetOf<String>()
            val songs = res?.items
              ?.filterIsInstance<SongItem>()
              ?.filter { isCleanMusicTrack(it) && seen.add(it.id) }
              ?.take(12)
              .orEmpty()
            Ny2027Shelf(spec.title, spec.subtitle, songs)
          }
        }.awaitAll()
      }.filter { it.items.isNotEmpty() }

      shelves = fetched
      if (fetched.isEmpty()) {
        errorText = "No curated tracks came back. Tap Refresh to try again."
      }
    } catch (_: Exception) {
      errorText = "Could not load 2027 picks right now. Check your connection and try again."
    } finally {
      isLoading = false
    }
  }

  val allTracks = remember(shelves) {
    shelves.flatMap { it.items }.distinctBy { it.id }
  }

  DynamicArtworkBackground {
    Box(modifier = Modifier.fillMaxSize()) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal)),
        contentPadding = PaddingValues(
          top = 96.dp,
          start = 16.dp,
          end = 16.dp,
          bottom = 180.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Hero Celebration Card
        item(key = "ny2027_picks_hero") {
          val heroShape = RoundedCornerShape(22.dp)
          val heroBg = if (isDark) NewYear2027Tokens.DarkCardGlass.copy(alpha = 0.95f)
                       else MaterialTheme.colorScheme.surfaceContainerLow
          val heroRim = if (isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.36f)
                        else MaterialTheme.colorScheme.outline
          val eyebrowColor = if (isDark) NewYear2027Tokens.Champagne else MaterialTheme.colorScheme.primary
          val titleColor = if (isDark) NewYear2027Tokens.Starlight else MaterialTheme.colorScheme.onSurface

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .shadow(
                elevation = if (isDark) 18.dp else 4.dp,
                shape = heroShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.55f),
              )
              .clip(heroShape)
              .background(heroBg, heroShape)
              .drawBehind {
                if (isDark) {
                  drawRect(
                    brush = Brush.radialGradient(
                      colors = listOf(NewYear2027Tokens.Champagne.copy(alpha = 0.18f), Color.Transparent),
                      center = Offset(size.width * 0.16f, size.height * 0.25f),
                      radius = maxOf(size.width * 0.48f, 200f),
                    )
                  )
                  drawRect(
                    brush = Brush.radialGradient(
                      colors = listOf(NewYear2027Tokens.WarmGold.copy(alpha = 0.12f), Color.Transparent),
                      center = Offset(size.width * 0.88f, size.height * 0.60f),
                      radius = maxOf(size.width * 0.38f, 160f),
                    )
                  )
                }
              }
              .border(1.dp, heroRim, heroShape)
              .padding(horizontal = 20.dp, vertical = 20.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                NewYear2027FoilBadge(height = 50.dp)
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Text(
                    text = "CURATED MUSIC • NO PODCASTS",
                    color = eyebrowColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp,
                    maxLines = 1,
                  )
                  Text(
                    text = "New Year 2027 Picks",
                    color = titleColor,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              Text(
                text = "Hand-picked party anthems, Bollywood & Punjabi bangers, midnight EDM, and late-night chill tracks to celebrate 2027.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 19.sp,
              )

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (allTracks.isNotEmpty()) {
                  GoldCtaButton(
                    text = "Play All",
                    height = 40.dp,
                    horizontalPadding = 16.dp,
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = NewYear2027Tokens.OnGold,
                        modifier = Modifier.size(18.dp),
                      )
                    },
                    onClick = {
                      playerConnection?.playQueue(
                        ListQueue(
                          title = "New Year 2027 Picks",
                          items = allTracks.map { it.toMediaItem() },
                        )
                      )
                    },
                  )

                  FilledTonalButton(
                    onClick = {
                      val shuffled = allTracks.shuffled()
                      playerConnection?.playQueue(
                        ListQueue(
                          title = "2027 Party Shuffle",
                          items = shuffled.map { it.toMediaItem() },
                        )
                      )
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                      containerColor = MaterialTheme.colorScheme.primaryContainer,
                      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Shuffle,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Shuffle Party", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
              ) {
                OutlinedButton(
                  onClick = { if (!isLoading) refreshNonce++ },
                  enabled = !isLoading,
                  border = BorderStroke(
                    1.dp,
                    if (isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.28f)
                    else MaterialTheme.colorScheme.outline,
                  ),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                  modifier = Modifier.height(36.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = "Refresh",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }

        if (isLoading && shelves.isEmpty()) {
          item(key = "ny2027_loading") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Text(
                text = "Curating clean New Year 2027 music picks…",
                color = if (isDark) NewYear2027Tokens.Champagne else MaterialTheme.colorScheme.primary,
                fontSize = 13.sp,
              )
            }
          }
        } else if (errorText != null && shelves.isEmpty()) {
          item(key = "ny2027_error") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp, horizontal = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "Couldn't load 2027 Picks",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = errorText.orEmpty(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
              )
              GoldCtaButton(
                text = "Try again",
                height = 40.dp,
                onClick = { refreshNonce++ },
              )
            }
          }
        } else {
          itemsIndexed(shelves, key = { _, sh -> sh.title }) { _, shelf ->
            Ny2027ShelfSection(
              shelf = shelf,
              isDark = isDark,
              onPlayShelf = {
                playerConnection?.playQueue(
                  ListQueue(
                    title = shelf.title,
                    items = shelf.items.map { it.toMediaItem() },
                  )
                )
              },
              onPlaySong = { index ->
                playerConnection?.playQueue(
                  ListQueue(
                    title = shelf.title,
                    items = shelf.items.map { it.toMediaItem() },
                    startIndex = index,
                  )
                )
              },
            )
          }
        }
      }

      TopAppBar(
        title = {
          Text(
            text = "New Year 2027 Picks",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
          )
        },
        navigationIcon = {
          IconButton(onClick = navController::navigateUp, onLongClick = navController::backToMain) {
            Icon(
              painter = painterResource(R.drawable.arrow_back),
              contentDescription = "Back",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.Transparent,
        ),
      )
    }
  }
}

@Composable
private fun Ny2027ShelfSection(
  shelf: Ny2027Shelf,
  isDark: Boolean,
  onPlayShelf: () -> Unit,
  onPlaySong: (Int) -> Unit,
) {
  val titleColor = if (isDark) NewYear2027Tokens.Starlight else MaterialTheme.colorScheme.onSurface
  val cardBg = if (isDark) NewYear2027Tokens.DarkCardGlass.copy(alpha = 0.88f)
               else MaterialTheme.colorScheme.surfaceContainerLow
  val cardRim = if (isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.outlineVariant
  val shelfShape = RoundedCornerShape(18.dp)

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
        Text(
          text = shelf.title,
          color = titleColor,
          fontSize = 17.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = shelf.subtitle,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      FilledTonalButton(
        onClick = onPlayShelf,
        colors = ButtonDefaults.filledTonalButtonColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        modifier = Modifier.height(32.dp),
      ) {
        Text(
          text = "Play shelf",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }

    // Warm #14110B card (18dp radius, 1dp #F5C542 @ 16% alpha border)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(shelfShape)
        .background(cardBg, shelfShape)
        .border(1.dp, cardRim, shelfShape)
        .padding(vertical = 4.dp),
    ) {
      val visibleSongs = shelf.items.take(6)
      visibleSongs.forEachIndexed { idx, song ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlaySong(idx) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "${idx + 1}",
            color = if (isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(18.dp),
          )

          AsyncImage(
            model = song.thumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(46.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.surfaceContainerHigh),
          )

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = song.title,
              color = MaterialTheme.colorScheme.onSurface,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = song.artists.joinToString(", ") { it.name },
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontSize = 12.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Play",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }

        if (idx < visibleSongs.lastIndex) {
          HorizontalDivider(
            color = if (isDark) NewYear2027Tokens.Champagne.copy(alpha = 0.08f)
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            modifier = Modifier.padding(start = 88.dp, end = 12.dp),
          )
        }
      }
    }
  }
}
