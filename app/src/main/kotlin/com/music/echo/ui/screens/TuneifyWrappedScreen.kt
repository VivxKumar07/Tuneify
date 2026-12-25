package echo.music.iad1tya.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.music.innertube.models.WatchEndpoint
import echo.music.iad1tya.LocalDatabase
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.models.toMediaMetadata
import echo.music.iad1tya.playback.queues.YouTubeQueue
import echo.music.iad1tya.ui.component.glass.DynamicArtworkBackground
import echo.music.iad1tya.ui.component.glass.GlassPill
import echo.music.iad1tya.ui.component.glass.LocalDynamicAccentColor
import echo.music.iad1tya.ui.component.glass.TuneifyWaveformLogo
import echo.music.iad1tya.ui.component.glass.dynamicGlassBase
import echo.music.iad1tya.ui.component.glass.dynamicGlassSurface
import kotlinx.coroutines.launch

@Composable
fun TuneifyWrappedScreen(navController: NavController) {
  val database = LocalDatabase.current
  val playerConnection = LocalPlayerConnection.current
  val accentColor = LocalDynamicAccentColor.current
  val events by database.events().collectAsState(initial = emptyList())
  val scope = rememberCoroutineScope()

  val yearEvents = remember(events) {
    val filtered = events.filter { it.event.timestamp.year == 2026 }
    filtered.ifEmpty { events }
  }

  val totalMinutes = remember(yearEvents) {
    (yearEvents.sumOf { it.event.playTime } / 60000L).coerceAtLeast(0L)
  }
  val totalHours = totalMinutes / 60L
  val uniqueSongsCount = remember(yearEvents) { yearEvents.map { it.song.id }.distinct().size }
  val topSongs = remember(yearEvents) {
    yearEvents
      .groupBy { it.song.id }
      .map { (_, list) -> list.first().song to list.size }
      .sortedByDescending { it.second }
      .take(5)
  }
  val topArtists = remember(yearEvents) {
    yearEvents
      .flatMap { event -> event.song.artists.map { artist -> artist to event.event.playTime } }
      .groupBy { it.first.id }
      .map { (_, list) -> list.first().first to list.sumOf { it.second } }
      .sortedByDescending { it.second }
      .take(5)
  }
  val peakVibe = remember(yearEvents) {
    if (yearEvents.isEmpty()) "Fresh Listener"
    else {
      val avgHour = yearEvents.map { it.event.timestamp.hour }.average()
      when {
        avgHour < 6.0 || avgHour >= 22.0 -> "Night Owl"
        avgHour < 12.0 -> "Morning Sun"
        avgHour < 18.0 -> "Afternoon Flow"
        else -> "Evening Vibes"
      }
    }
  }

  val pagerState = rememberPagerState(pageCount = { 5 })
  val isNeutral = accentColor == Color.White || accentColor == Color.Unspecified ||
    (kotlin.math.abs(accentColor.red - accentColor.green) < 0.04f &&
      kotlin.math.abs(accentColor.green - accentColor.blue) < 0.04f)
  val wrapAccent = if (isNeutral) Color(0xFF8B73FF) else accentColor

  DynamicArtworkBackground(accentColor = wrapAccent) {
    Box(modifier = Modifier.fillMaxSize()) {
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
      ) { page ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 92.dp),
          contentAlignment = Alignment.Center
        ) {
          when (page) {
            0 -> {
              // Slide 1: Editorial Hero Card
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(28.dp))
                  .background(
                    Brush.verticalGradient(
                      listOf(
                        wrapAccent.copy(alpha = 0.28f),
                        Color(0xCC121218),
                        Color(0xEE0B0B0F)
                      )
                    )
                  )
                  .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(28.dp))
                  .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Box(
                  modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(wrapAccent.copy(alpha = 0.22f))
                    .border(1.dp, wrapAccent.copy(alpha = 0.45f), RoundedCornerShape(24.dp)),
                  contentAlignment = Alignment.Center
                ) {
                  androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.tunei_wrap2026_0),
                    contentDescription = "2026 Wrapped",
                    modifier = Modifier.size(74.dp),
                    contentScale = ContentScale.Fit
                  )
                }
                Spacer(Modifier.height(20.dp))
                Box(
                  modifier = Modifier
                    .clip(CircleShape)
                    .background(wrapAccent.copy(alpha = 0.24f))
                    .border(0.75.dp, wrapAccent.copy(alpha = 0.50f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                  Text(
                    text = "2026 WRAP-UP",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                  )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                  text = "Your Year\nwith Tuneify",
                  color = Color.White,
                  fontSize = 36.sp,
                  fontWeight = FontWeight.ExtraBold,
                  lineHeight = 42.sp,
                  textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                  text = "${totalMinutes} minutes streamed across ${uniqueSongsCount} unique tracks.",
                  color = Color.White.copy(alpha = 0.78f),
                  fontSize = 15.sp,
                  lineHeight = 22.sp,
                  textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Column(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(16.dp))
                      .background(Color(0x18FFFFFF))
                      .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Text(
                      text = "${totalHours}h ${totalMinutes % 60}m",
                      color = Color.White,
                      fontSize = 18.sp,
                      fontWeight = FontWeight.Bold
                    )
                    Text(text = "Listened", color = Color(0xFF9E9EA8), fontSize = 11.sp)
                  }
                  Column(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(16.dp))
                      .background(Color(0x18FFFFFF))
                      .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Text(
                      text = "$uniqueSongsCount",
                      color = Color.White,
                      fontSize = 18.sp,
                      fontWeight = FontWeight.Bold
                    )
                    Text(text = "Tracks", color = Color(0xFF9E9EA8), fontSize = 11.sp)
                  }
                }
                Spacer(Modifier.height(22.dp))
                Text(
                  text = "Swipe to explore your story →",
                  color = wrapAccent,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
            1 -> {
              // Slide 2: #1 Top Song
              val top = topSongs.firstOrNull()
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "YOUR #1 TRACK OF 2026",
                  color = accentColor,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(22.dp))
                if (top != null) {
                  val (song, count) = top
                  AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .size(230.dp)
                      .clip(RoundedCornerShape(28.dp))
                      .background(dynamicGlassBase(accentColor))
                      .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                  )
                  Spacer(Modifier.height(22.dp))
                  Text(
                    text = song.title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                  )
                  Spacer(Modifier.height(6.dp))
                  Text(
                    text = song.artists.joinToString { it.name },
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 16.sp
                  )
                  Spacer(Modifier.height(14.dp))
                  GlassPill(
                    text = "Played $count times",
                    selected = false,
                    onClick = {
                      playerConnection?.playQueue(YouTubeQueue.radio(song.toMediaMetadata()))
                    },
                    accentColor = accentColor
                  )
                } else {
                  Text(
                    text = "Play a few songs to unlock your #1 track!",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                  )
                }
              }
            }
            2 -> {
              // Slide 3: Top 5 Songs
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "TOP 5 SONGS",
                  color = accentColor,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  topSongs.forEachIndexed { index, (song, count) ->
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(dynamicGlassSurface(accentColor, alpha = 0.24f))
                        .border(0.75.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                        .clickable {
                          playerConnection?.playQueue(YouTubeQueue.radio(song.toMediaMetadata()))
                        }
                        .padding(12.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Text(
                        text = "#${index + 1}",
                        color = accentColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.width(32.dp)
                      )
                      AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .size(46.dp)
                          .clip(RoundedCornerShape(10.dp))
                      )
                      Spacer(Modifier.width(12.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = song.title,
                          color = Color.White,
                          fontSize = 15.sp,
                          fontWeight = FontWeight.SemiBold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                        Text(
                          text = "${song.artists.joinToString { it.name }} • $count plays",
                          color = Color.White.copy(alpha = 0.7f),
                          fontSize = 12.sp,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                      }
                    }
                  }
                }
              }
            }
            3 -> {
              // Slide 4: Top Artists
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "TOP ARTISTS",
                  color = accentColor,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(18.dp))
                if (topArtists.isEmpty()) {
                  Text(
                    text = "Listen to more artists to see your 2026 top creators.",
                    color = Color.White.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                  )
                } else {
                  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topArtists.forEachIndexed { index, (artist, ms) ->
                      Row(
                        modifier = Modifier
                          .fillMaxWidth()
                          .clip(RoundedCornerShape(16.dp))
                          .background(dynamicGlassSurface(accentColor, alpha = 0.24f))
                          .border(0.75.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                          .clickable { navController.navigate("artist/${artist.id}") }
                          .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Text(
                          text = "#${index + 1}",
                          color = accentColor,
                          fontSize = 16.sp,
                          fontWeight = FontWeight.ExtraBold,
                          modifier = Modifier.width(32.dp)
                        )
                        AsyncImage(
                          model = artist.thumbnailUrl,
                          contentDescription = artist.name,
                          contentScale = ContentScale.Crop,
                          modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = artist.name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                          )
                          Text(
                            text = "${(ms / 60000L).coerceAtLeast(1L)} mins listened",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
            4 -> {
              // Slide 5: Summary & Vibe
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(28.dp))
                  .background(
                    Brush.verticalGradient(
                      listOf(
                        dynamicGlassSurface(accentColor, alpha = 0.36f, tintWeight = 0.25f),
                        dynamicGlassSurface(accentColor, alpha = 0.18f, tintWeight = 0.15f)
                      )
                    )
                  )
                  .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
                  .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "2026 LISTENING PERSONA",
                  color = accentColor,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                  text = peakVibe,
                  color = Color.White,
                  fontSize = 30.sp,
                  fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(18.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "${totalHours}h ${totalMinutes % 60}m",
                      color = Color.White,
                      fontSize = 20.sp,
                      fontWeight = FontWeight.Bold
                    )
                    Text(text = "Total Time", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                  }
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "$uniqueSongsCount",
                      color = Color.White,
                      fontSize = 20.sp,
                      fontWeight = FontWeight.Bold
                    )
                    Text(text = "Tracks", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                  }
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "${topArtists.size}+",
                      color = Color.White,
                      fontSize = 20.sp,
                      fontWeight = FontWeight.Bold
                    )
                    Text(text = "Artists", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                  }
                }
                Spacer(Modifier.height(24.dp))
                Button(
                  onClick = {
                    val topSong = topSongs.firstOrNull()?.first
                    if (topSong != null) {
                      playerConnection?.playQueue(
                        YouTubeQueue(endpoint = WatchEndpoint(videoId = topSong.id), preloadItem = topSong.toMediaMetadata())
                      )
                    }
                    navController.navigateUp()
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color(0xFF070A08)),
                  shape = CircleShape,
                  modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                  Text(text = "Play My 2026 Mix", fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }

      // Top Progress Bars + Close button
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          repeat(5) { idx ->
            val progress by animateFloatAsState(
              targetValue = if (idx <= pagerState.currentPage) 1f else 0f,
              animationSpec = tween(250),
              label = "wrapBar_$idx"
            )
            Box(
              modifier = Modifier
                .weight(1f)
                .height(3.dp)
                .clip(CircleShape)
                .background(Color(0x33FFFFFF))
                .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(progress)
                  .height(3.dp)
                  .background(accentColor)
              )
            }
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          IconButton(
            onClick = { navController.navigateUp() },
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(Color(0x44000000))
          ) {
            Icon(
              painter = painterResource(R.drawable.close),
              contentDescription = "Close",
              tint = Color.White
            )
          }
        }
      }
    }
  }
}
