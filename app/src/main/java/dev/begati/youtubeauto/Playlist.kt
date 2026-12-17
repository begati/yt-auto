package dev.begati.youtubeauto

import org.json.JSONObject

// The car's playlist view (spec playlist-view, issue #23): the videos of the list the car's video plays in, read from
// YouTube's own playlist panel in the page (JS_PLAYLIST), which follows the list as it moves on.

internal data class PlaylistVideo(val id: String, val title: String, val channel: String)

/** A list as the page holds it: its id, its title if any, its videos in order and the one playing (selected). */
internal data class PlaylistPanel(val listId: String, val title: String?, val videos: List<PlaylistVideo>, val playing: String?)

// The list id of a page's URL (list=...), if it is a valid one.
private fun listFromUrl(url: String) =
    Regex("""[?&]list=([^&#]*)""").find(url)?.groupValues?.get(1)?.takeIf { PLAYLIST_ID.matches(it) }

/** Settings show "Vídeos da playlist" on a video inside a list (PLV-01, PLV-02). */
internal fun playlistRowShown(url: String) = videoIdFromUrl(url) != null && listFromUrl(url) != null

/**
 * YouTube's playlistPanelRenderer (the JSON JS_PLAYLIST returns), or null when the page gave no list or no videos
 * (PLV-09): the screen then shows the error row. The playing video is the panel's selected one, or [pageVideo] (the
 * car page's video) when the panel marks none and lists it: a long list's loaded part may leave the mark out.
 */
internal fun parsePlaylistPanel(json: String?, pageVideo: String? = null): PlaylistPanel? {
    val o = runCatching { JSONObject(json ?: return null) }.getOrNull() ?: return null
    val listId = o.optString("playlistId").takeIf { PLAYLIST_ID.matches(it) } ?: return null
    val items = o.optJSONArray("contents") ?: return null
    var playing: String? = null
    val videos = (0 until items.length()).mapNotNull { i ->
        val r = items.optJSONObject(i)?.optJSONObject("playlistPanelVideoRenderer") ?: return@mapNotNull null
        val id = r.optString("videoId").takeIf(::isVideoId) ?: return@mapNotNull null
        if (r.optBoolean("selected")) playing = id
        PlaylistVideo(id, ytText(r.opt("title")).orEmpty(), ytText(r.opt("shortBylineText")).orEmpty())
    }
    if (videos.isEmpty()) return null
    val title = o.opt("title").let { it as? String ?: ytText(it) }
    return PlaylistPanel(listId, title, videos, playing ?: pageVideo?.takeIf { id -> videos.any { it.id == id } })
}

/** The list screen's title: the playlist's ("Mix - ..."), or [fallback] when the page gives none (PLV-04). */
internal fun playlistTitle(p: PlaylistPanel, fallback: String) = p.title?.takeIf { it.isNotBlank() } ?: fallback

/** The rows the car can hold: the whole list, or from the playing video on when it is longer than [limit] (PLV-10). */
internal fun playlistWindow(videos: List<PlaylistVideo>, playing: String?, limit: Int): List<PlaylistVideo> {
    if (videos.isEmpty()) return videos
    val from = videos.indexOfFirst { it.id == playing }
    val ordered = if (from > 0) videos.subList(from, videos.size) + videos.subList(0, from) else videos
    return if (ordered.size <= limit) ordered else ordered.take(limit)
}
/** A pick: the video's page in the same list, or null for the video playing now, which only closes (PLV-06, PLV-07). */
internal fun playlistPick(videoId: String, playingId: String?, listId: String) =
    if (videoId == playingId) null else watchUrl("$videoId@$listId")
