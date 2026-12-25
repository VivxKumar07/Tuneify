package echo.music.iad1tya.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.music.innertube.YouTube
import com.music.innertube.models.PlaylistItem
import com.music.innertube.models.SongItem
import com.music.innertube.pages.HomePage
import dagger.hilt.android.lifecycle.HiltViewModel
import echo.music.iad1tya.constants.PlaylistSortType
import echo.music.iad1tya.db.MusicDatabase
import echo.music.iad1tya.utils.EpisodeDates
import echo.music.iad1tya.utils.PodcastShowStore
import echo.music.iad1tya.utils.reportException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PodcastsViewModel
@Inject
constructor(
  database: MusicDatabase,
  podcastShows: PodcastShowStore,
) : ViewModel() {
  private val followed =
    combine(database.playlists(PlaylistSortType.NAME, false), podcastShows.ids) { playlists, ids ->
      playlists.filter { it.playlist.browseId in ids && it.playlist.bookmarkedAt != null }
    }

  val podcasts = followed.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

  val exploreSections = MutableStateFlow<List<HomePage.Section>>(emptyList())
  val isLoading = MutableStateFlow(false)
  val isRefreshing = MutableStateFlow(false)
  val isLoadingMore = MutableStateFlow(false)
  private var continuation: String? = null
  private var hasLoadedAll = false

  fun loadPodcastSections() {
    viewModelScope.launch(Dispatchers.IO) {
      if (exploreSections.value.isNotEmpty()) return@launch
      isLoading.value = true
      try {
        val homeRes = YouTube.home().getOrNull()
        val chip = homeRes?.chips?.firstOrNull { it.title.contains("podcast", ignoreCase = true) }
        val browseId = chip?.endpoint?.browseId ?: "FEmusic_home"
        val params = chip?.endpoint?.params
        val sectionsRes = YouTube.home(browseId = browseId, params = params).getOrNull()
        continuation = sectionsRes?.continuation
        val sections =
          sectionsRes?.sections?.mapNotNull { section ->
            val filtered =
              section.items.filter {
                (it is SongItem && it.isPodcastEpisode) ||
                  (it is PlaylistItem && it.isPodcast) ||
                  (it is PlaylistItem)
              }
            filtered.takeIf { it.isNotEmpty() }?.let { section.copy(items = it) }
          } ?: emptyList()
        exploreSections.value = sections
      } catch (e: Exception) {
        reportException(e)
      } finally {
        isLoading.value = false
      }
    }
  }

  fun loadMorePodcastSections() {
    val cont = continuation ?: return
    if (isLoadingMore.value || hasLoadedAll) return
    viewModelScope.launch(Dispatchers.IO) {
      isLoadingMore.value = true
      try {
        var currentContinuation: String? = cont
        while (currentContinuation != null) {
          val nextHome = YouTube.home(currentContinuation).getOrNull() ?: break
          currentContinuation = nextHome.continuation
          continuation = currentContinuation

          val newSections =
            nextHome.sections.mapNotNull { section ->
              val filtered =
                section.items.filter {
                  (it is SongItem && it.isPodcastEpisode) ||
                    (it is PlaylistItem && it.isPodcast) ||
                    (it is PlaylistItem)
                }
              filtered.takeIf { it.isNotEmpty() }?.let { section.copy(items = it) }
            }

          if (newSections.isNotEmpty()) {
            exploreSections.update { current ->
              val existingTitles = current.map { it.title }.toSet()
              current + newSections.filter { it.title !in existingTitles }
            }
          }
        }
        if (currentContinuation == null) {
          hasLoadedAll = true
        }
      } catch (e: Exception) {
        reportException(e)
      } finally {
        isLoadingMore.value = false
      }
    }
  }

  fun refresh() {
    viewModelScope.launch(Dispatchers.IO) {
      isRefreshing.value = true
      try {
        loadNewEpisodes()
        continuation = null
        hasLoadedAll = false
        val homeRes = YouTube.home().getOrNull()
        val chip = homeRes?.chips?.firstOrNull { it.title.contains("podcast", ignoreCase = true) }
        val browseId = chip?.endpoint?.browseId ?: "FEmusic_home"
        val params = chip?.endpoint?.params
        val sectionsRes = YouTube.home(browseId = browseId, params = params).getOrNull()
        continuation = sectionsRes?.continuation
        val sections =
          sectionsRes?.sections?.mapNotNull { section ->
            val filtered =
              section.items.filter {
                (it is SongItem && it.isPodcastEpisode) ||
                  (it is PlaylistItem && it.isPodcast) ||
                  (it is PlaylistItem)
              }
            filtered.takeIf { it.isNotEmpty() }?.let { section.copy(items = it) }
          } ?: emptyList()
        exploreSections.value = sections
      } catch (e: Exception) {
        reportException(e)
      } finally {
        isRefreshing.value = false
      }
    }
  }

  val newEpisodes = MutableStateFlow<List<SongItem>>(emptyList())
  private var newEpisodesFor: Set<String>? = null
  private var newEpisodesAtMs = 0L

  fun loadNewEpisodes() {
    viewModelScope.launch(Dispatchers.IO) {
      val showIds = followed.first().mapNotNull { it.playlist.browseId }.toSet()
      val now = System.currentTimeMillis()
      if (showIds == newEpisodesFor && now - newEpisodesAtMs < NEW_EPISODES_TTL_MS) return@launch
      val results =
        showIds
          .take(MAX_SHOWS)
          .map { id -> async { YouTube.playlist(id).getOrNull()?.songs?.take(PER_SHOW) } }
          .awaitAll()
      if (showIds.isNotEmpty() && results.all { it == null } && showIds == newEpisodesFor) {
        return@launch
      }
      newEpisodes.value =
        results
          .filterNotNull()
          .flatten()
          .sortedByDescending { EpisodeDates.parse(it.publishedText, now) ?: 0L }
          .take(MAX_EPISODES)
      if (results.none { it == null }) {
        newEpisodesFor = showIds
        newEpisodesAtMs = now
      }
    }
  }

  private companion object {
    const val MAX_SHOWS = 20
    const val PER_SHOW = 5
    const val MAX_EPISODES = 20
    const val NEW_EPISODES_TTL_MS = 30 * 60 * 1000L
  }
}
