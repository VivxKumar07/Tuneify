package echo.music.iad1tya.utils

import com.music.innertube.models.AlbumItem
import com.music.innertube.models.ArtistItem
import com.music.innertube.models.PlaylistItem
import com.music.innertube.models.SongItem
import com.music.innertube.models.YTItem
import echo.music.iad1tya.db.entities.Album
import echo.music.iad1tya.db.entities.Song
import java.util.Locale

/**
 * Filters out low-quality/cringe content from premium home surfaces.
 */
object PremiumContentFilter {
    private val blockedTokens = listOf(
        "sheru bhai",
        "sheru",
        "bhojpuri",
        "bhakti bhojpuri",
        "pawan singh",
        "khesari",
        "khesari lal",
        "arvind akela",
        "dinesh lal",
        "nirahua",
        "amrapali",
        "rajasthani dj",
        "haryanvi dj",
        "dj remix bhojpuri",
        "stage show bhojpuri",
        "lokgeet",
        "dehati",
        "chhath geet",
    )

    private fun normalize(text: String?): String =
        text.orEmpty().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ").trim()

    private fun containsBlockedToken(vararg parts: String?): Boolean {
        val haystack = parts.map(::normalize).filter { it.isNotBlank() }.joinToString(" | ")
        if (haystack.isBlank()) return false
        return blockedTokens.any { token -> haystack.contains(token) }
    }

    fun isBlockedSong(title: String?, artists: List<String?> = emptyList()): Boolean {
        return containsBlockedToken(title, artists.joinToString(" "))
    }

    fun isBlocked(item: YTItem?): Boolean {
        if (item == null) return false
        return when (item) {
            is SongItem -> isBlockedSong(item.title, item.artists.map { it.name })
            is AlbumItem -> isBlockedSong(item.title, item.artists?.map { it.name }.orEmpty())
            is PlaylistItem -> isBlockedSong(item.title, listOf(item.author?.name))
            is ArtistItem -> isBlockedSong(item.title, emptyList())
            else -> isBlockedSong(item.title, emptyList())
        }
    }

    fun isBlocked(song: Song?): Boolean {
        if (song == null) return false
        return isBlockedSong(song.song.title, song.artists.map { it.name })
    }

    fun isBlocked(album: Album?): Boolean {
        if (album == null) return false
        return isBlockedSong(album.album.title, album.artists.map { it.name })
    }
}

fun <T : YTItem> List<T>.filterPremiumHomeContent(): List<T> = filterNot { PremiumContentFilter.isBlocked(it) }
fun List<Song>.filterPremiumSongs(): List<Song> = filterNot { PremiumContentFilter.isBlocked(it) }
fun List<Album>.filterPremiumAlbums(): List<Album> = filterNot { PremiumContentFilter.isBlocked(it) }
