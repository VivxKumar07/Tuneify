package com.music.innertube.pages

import com.music.innertube.models.Album
import com.music.innertube.models.Artist
import com.music.innertube.models.BrowseEndpoint
import com.music.innertube.models.PlaylistPanelRenderer
import com.music.innertube.models.PlaylistPanelVideoRenderer
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import com.music.innertube.models.oddElements
import com.music.innertube.models.splitBySeparator
import com.music.innertube.utils.parseTime

data class NextResult(
  val title: String? = null,
  val items: List<SongItem>,
  val currentIndex: Int? = null,
  val lyricsEndpoint: BrowseEndpoint? = null,
  val relatedEndpoint: BrowseEndpoint? = null,
  val continuation: String?,
  val endpoint: WatchEndpoint, // current or continuation next endpoint
)

object NextPage {
  fun fromPlaylistPanelContent(content: PlaylistPanelRenderer.Content): Pair<SongItem, Boolean>? {
    val direct = content.playlistPanelVideoRenderer
    if (direct != null) {
      return fromPlaylistPanelVideoRenderer(direct)?.let { it to direct.selected }
    }
    val wrapper = content.playlistPanelVideoWrapperRenderer ?: return null
    val primary = wrapper.primaryRenderer?.playlistPanelVideoRenderer ?: return null
    val counterpartId =
      wrapper.counterpart
        ?.firstOrNull()
        ?.counterpartRenderer
        ?.playlistPanelVideoRenderer
        ?.videoId
        ?.takeIf { it.isNotBlank() }
    return fromPlaylistPanelVideoRenderer(primary, counterpartVideoId = counterpartId)?.let {
      it to primary.selected
    }
  }

  fun fromPlaylistPanelVideoRenderer(
    renderer: PlaylistPanelVideoRenderer,
    counterpartVideoId: String? = null,
  ): SongItem? {
    val longByLineRuns = renderer.longBylineText?.runs?.splitBySeparator() ?: return null

    // Extract library tokens using the new method that properly handles multiple toggle items
    val libraryTokens =
      PageHelper.extractLibraryTokensFromMenuItems(renderer.menu?.menuRenderer?.items)

    return SongItem(
      id = renderer.videoId ?: return null,
      title = renderer.title?.runs?.firstOrNull()?.text ?: return null,
      artists =
        longByLineRuns.firstOrNull()?.oddElements()?.map {
          Artist(
            name = it.text,
            id = it.navigationEndpoint?.browseEndpoint?.browseId,
          )
        } ?: return null,
      album =
        longByLineRuns
          .getOrNull(1)
          ?.firstOrNull()
          ?.takeIf { it.navigationEndpoint?.browseEndpoint != null }
          ?.let {
            Album(
              name = it.text,
              id = it.navigationEndpoint?.browseEndpoint?.browseId!!,
            )
          },
      duration = renderer.lengthText?.runs?.firstOrNull()?.text?.parseTime() ?: return null,
      musicVideoType = renderer.navigationEndpoint.musicVideoType,
      thumbnail = renderer.thumbnail.thumbnails.lastOrNull()?.url ?: return null,
      explicit =
        renderer.badges?.find {
          it.musicInlineBadgeRenderer?.icon?.iconType == "MUSIC_EXPLICIT_BADGE"
        } != null,
      libraryAddToken = libraryTokens.addToken,
      libraryRemoveToken = libraryTokens.removeToken,
      counterpartVideoId = counterpartVideoId,
    )
  }
}
