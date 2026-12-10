package com.example.data.remote

import android.util.Base64
import com.example.data.model.CategoryItem
import com.example.data.model.EpgProgram
import com.example.data.model.EpisodeItem
import com.example.data.model.LiveChannelItem
import com.example.data.model.MovieDetail
import com.example.data.model.MovieItem
import com.example.data.model.SeasonItem
import com.example.data.model.SeriesDetail
import com.example.data.model.SeriesItem
import org.json.JSONArray
import org.json.JSONObject

object XtreamJsonParser {

    fun parseCategories(raw: String): List<CategoryItem> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val array = JSONArray(trimmed)
        val result = ArrayList<CategoryItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.safeString("category_id")
            val name = obj.safeString("category_name")
            if (id.isNotBlank() && name.isNotBlank()) {
                result.add(CategoryItem(id = id, name = name))
            }
        }
        return result
    }

    fun parseMovies(raw: String, categoryMap: Map<String, String>): List<MovieItem> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val array = JSONArray(trimmed)
        val result = ArrayList<MovieItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val streamId = obj.safeInt("stream_id")
            if (streamId <= 0) continue
            val title = obj.safeString("name").ifBlank { "Película #$streamId" }
            val categoryId = obj.safeString("category_id")
            val ext = obj.safeString("container_extension").ifBlank { "mp4" }
            val rating = obj.safeString("rating")
                .ifBlank { obj.safeString("rating_5based") }
                .takeIf { it != "0" && it != "0.0" } ?: ""
            result.add(
                MovieItem(
                    id = streamId,
                    title = title,
                    posterUrl = obj.safeString("stream_icon"),
                    categoryId = categoryId,
                    categoryName = categoryMap[categoryId] ?: "General",
                    rating = rating,
                    added = obj.safeString("added"),
                    containerExtension = ext,
                    streamUrl = XtreamConfig.buildMovieStreamUrl(streamId, ext)
                )
            )
        }
        return result
    }

    fun parseMovieDetail(raw: String, fallbackMovie: MovieItem?): MovieDetail {
        val root = runCatching { JSONObject(raw.trim()) }.getOrNull() ?: JSONObject()
        val info = root.optJSONObject("info") ?: JSONObject()
        val movieData = root.optJSONObject("movie_data") ?: JSONObject()

        val streamId = movieData.safeInt("stream_id").takeIf { it > 0 } ?: fallbackMovie?.id ?: 0
        val ext = movieData.safeString("container_extension")
            .ifBlank { fallbackMovie?.containerExtension ?: "mp4" }
        val title = movieData.safeString("name")
            .ifBlank { info.safeString("name") }
            .ifBlank { fallbackMovie?.title ?: "Película" }

        val poster = info.safeString("movie_image")
            .ifBlank { info.safeString("cover_big") }
            .ifBlank { fallbackMovie?.posterUrl ?: "" }

        val backdrop = extractBackdrop(info).ifBlank { poster }
        val duration = info.safeString("duration")
            .ifBlank { formatDurationSeconds(info.safeLong("duration_secs")) }
        val rating = info.safeString("rating")
            .ifBlank { fallbackMovie?.rating ?: "" }
            .takeIf { it != "0" && it != "0.0" } ?: ""
        val classification = info.safeString("mpaa_rating")
            .ifBlank { info.safeString("age") }
            .ifBlank { "General" }

        return MovieDetail(
            id = streamId,
            title = title,
            posterUrl = poster,
            backdropUrl = backdrop,
            synopsis = info.safeString("plot")
                .ifBlank { info.safeString("description") }
                .ifBlank { "Sinopsis no disponible para este título." },
            duration = duration.ifBlank { "N/D" },
            rating = rating,
            classification = classification,
            releaseDate = info.safeString("releasedate").ifBlank { info.safeString("release_date") },
            genre = info.safeString("genre").ifBlank { fallbackMovie?.categoryName ?: "Cine" },
            director = info.safeString("director"),
            cast = info.safeString("cast").ifBlank { info.safeString("actors") },
            containerExtension = ext,
            streamUrl = XtreamConfig.buildMovieStreamUrl(streamId, ext)
        )
    }

    fun parseSeries(raw: String, categoryMap: Map<String, String>): List<SeriesItem> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val array = JSONArray(trimmed)
        val result = ArrayList<SeriesItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val seriesId = obj.safeInt("series_id")
            if (seriesId <= 0) continue
            val categoryId = obj.safeString("category_id")
            val rating = obj.safeString("rating")
                .ifBlank { obj.safeString("rating_5based") }
                .takeIf { it != "0" && it != "0.0" } ?: ""
            result.add(
                SeriesItem(
                    id = seriesId,
                    title = obj.safeString("name").ifBlank { "Serie #$seriesId" },
                    posterUrl = obj.safeString("cover"),
                    categoryId = categoryId,
                    categoryName = categoryMap[categoryId] ?: "Series",
                    rating = rating,
                    releaseDate = obj.safeString("releaseDate").ifBlank { obj.safeString("year") },
                    plot = obj.safeString("plot"),
                    genre = obj.safeString("genre").ifBlank { categoryMap[categoryId] ?: "Serie" }
                )
            )
        }
        return result
    }

    fun parseSeriesDetail(raw: String, seriesId: Int, fallback: SeriesItem?): SeriesDetail {
        val root = runCatching { JSONObject(raw.trim()) }.getOrNull() ?: JSONObject()
        val info = root.optJSONObject("info") ?: JSONObject()

        val title = info.safeString("name").ifBlank { fallback?.title ?: "Serie" }
        val poster = info.safeString("cover").ifBlank { fallback?.posterUrl ?: "" }
        val backdrop = extractBackdrop(info).ifBlank { poster }

        val seasonNames = mutableMapOf<Int, String>()
        val seasonsArr = root.optJSONArray("seasons")
        if (seasonsArr != null) {
            for (i in 0 until seasonsArr.length()) {
                val sObj = seasonsArr.optJSONObject(i) ?: continue
                val num = sObj.safeInt("season_number")
                val name = sObj.safeString("name")
                if (num > 0 && name.isNotBlank()) {
                    seasonNames[num] = name
                }
            }
        }

        val seasonsList = mutableListOf<SeasonItem>()
        val episodesObj = root.optJSONObject("episodes")
        if (episodesObj != null) {
            val keys = episodesObj.keys().asSequence().toList()
                .sortedBy { it.toIntOrNull() ?: Int.MAX_VALUE }
            for (key in keys) {
                val epArray = episodesObj.optJSONArray(key) ?: continue
                val seasonNum = key.toIntOrNull() ?: 1
                val episodes = parseEpisodeArray(epArray, seasonNum, poster)
                if (episodes.isNotEmpty()) {
                    seasonsList.add(
                        SeasonItem(
                            seasonNumber = seasonNum,
                            name = seasonNames[seasonNum] ?: "Temporada $seasonNum",
                            episodeCount = episodes.size,
                            episodes = episodes.sortedBy { it.episodeNum }
                        )
                    )
                }
            }
        } else {
            val episodesRootArray = root.optJSONArray("episodes")
            if (episodesRootArray != null) {
                for (sIdx in 0 until episodesRootArray.length()) {
                    val epArray = episodesRootArray.optJSONArray(sIdx) ?: continue
                    val seasonNum = sIdx + 1
                    val episodes = parseEpisodeArray(epArray, seasonNum, poster)
                    if (episodes.isNotEmpty()) {
                        seasonsList.add(
                            SeasonItem(
                                seasonNumber = seasonNum,
                                name = seasonNames[seasonNum] ?: "Temporada $seasonNum",
                                episodeCount = episodes.size,
                                episodes = episodes.sortedBy { it.episodeNum }
                            )
                        )
                    }
                }
            }
        }

        return SeriesDetail(
            id = seriesId,
            title = title,
            posterUrl = poster,
            backdropUrl = backdrop,
            synopsis = info.safeString("plot")
                .ifBlank { fallback?.plot ?: "" }
                .ifBlank { "Sinopsis no disponible." },
            genre = info.safeString("genre").ifBlank { fallback?.genre ?: "Serie" },
            rating = info.safeString("rating").ifBlank { fallback?.rating ?: "" },
            releaseDate = info.safeString("releaseDate").ifBlank { fallback?.releaseDate ?: "" },
            cast = info.safeString("cast"),
            director = info.safeString("director"),
            seasons = seasonsList.sortedBy { it.seasonNumber }
        )
    }

    private fun parseEpisodeArray(
        epArray: JSONArray,
        seasonNum: Int,
        fallbackPoster: String
    ): List<EpisodeItem> {
        val episodes = ArrayList<EpisodeItem>(epArray.length())
        for (i in 0 until epArray.length()) {
            val epObj = epArray.optJSONObject(i) ?: continue
            val epId = epObj.safeString("id")
            if (epId.isBlank()) continue
            val epNum = epObj.safeInt("episode_num").takeIf { it > 0 } ?: (i + 1)
            val epInfo = epObj.optJSONObject("info") ?: JSONObject()
            val ext = epObj.safeString("container_extension").ifBlank { "mp4" }
            val durSecs = epInfo.safeLong("duration_secs")
            val durText = epInfo.safeString("duration")
                .ifBlank { formatDurationSeconds(durSecs) }
            val epPoster = epInfo.safeString("movie_image")
                .ifBlank { epInfo.safeString("cover") }
                .ifBlank { fallbackPoster }
            episodes.add(
                EpisodeItem(
                    id = epId,
                    episodeNum = epNum,
                    seasonNum = epObj.safeInt("season").takeIf { it > 0 } ?: seasonNum,
                    title = epObj.safeString("title").ifBlank { "Episodio $epNum" },
                    synopsis = epInfo.safeString("plot").ifBlank { epInfo.safeString("overview") },
                    duration = durText,
                    durationSeconds = durSecs,
                    posterUrl = epPoster,
                    containerExtension = ext,
                    streamUrl = XtreamConfig.buildEpisodeStreamUrl(epId, ext)
                )
            )
        }
        return episodes
    }

    fun parseLiveChannels(raw: String, categoryMap: Map<String, String>): List<LiveChannelItem> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val array = JSONArray(trimmed)
        val result = ArrayList<LiveChannelItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val streamId = obj.safeInt("stream_id")
            if (streamId <= 0) continue
            val categoryId = obj.safeString("category_id")
            result.add(
                LiveChannelItem(
                    id = streamId,
                    num = obj.safeInt("num").takeIf { it > 0 } ?: (i + 1),
                    name = obj.safeString("name").ifBlank { "Canal $streamId" },
                    logoUrl = obj.safeString("stream_icon"),
                    categoryId = categoryId,
                    categoryName = categoryMap[categoryId] ?: "TV en Vivo",
                    epgChannelId = obj.safeString("epg_channel_id"),
                    streamUrl = XtreamConfig.buildLiveHlsUrl(streamId),
                    fallbackTsUrl = XtreamConfig.buildLiveTsUrl(streamId)
                )
            )
        }
        return result
    }

    fun parseEpgPrograms(raw: String): List<EpgProgram> {
        val root = runCatching { JSONObject(raw.trim()) }.getOrNull() ?: return emptyList()
        val arr = root.optJSONArray("epg_listings") ?: return emptyList()
        val result = ArrayList<EpgProgram>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val title = decodeMaybeBase64(obj.safeString("title"))
            val desc = decodeMaybeBase64(obj.safeString("description"))
            if (title.isNotBlank()) {
                result.add(
                    EpgProgram(
                        title = title,
                        description = desc,
                        startTime = obj.safeString("start"),
                        endTime = obj.safeString("end")
                    )
                )
            }
        }
        return result
    }

    private fun extractBackdrop(info: JSONObject): String {
        val arr = info.optJSONArray("backdrop_path")
        if (arr != null && arr.length() > 0) {
            val first = arr.optString(0, "")
            if (first.isNotBlank() && first != "null") return first
        }
        return info.safeString("backdrop_path")
    }

    private fun formatDurationSeconds(seconds: Long): String {
        if (seconds <= 0L) return ""
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes} min"
    }

    private fun decodeMaybeBase64(value: String): String {
        if (value.isBlank()) return ""
        if (value.contains(" ")) return value
        return runCatching {
            val bytes = Base64.decode(value, Base64.DEFAULT)
            val decoded = String(bytes, Charsets.UTF_8)
            if (decoded.isNotBlank() && decoded.none { it.code < 9 }) decoded else value
        }.getOrDefault(value)
    }

    private fun JSONObject.safeString(key: String): String {
        if (!has(key) || isNull(key)) return ""
        val value = opt(key)?.toString() ?: ""
        return if (value == "null") "" else value.trim()
    }

    private fun JSONObject.safeInt(key: String): Int {
        if (!has(key) || isNull(key)) return 0
        return when (val v = opt(key)) {
            is Number -> v.toInt()
            is String -> v.trim().toIntOrNull() ?: 0
            else -> 0
        }
    }

    private fun JSONObject.safeLong(key: String): Long {
        if (!has(key) || isNull(key)) return 0L
        return when (val v = opt(key)) {
            is Number -> v.toLong()
            is String -> v.trim().toLongOrNull() ?: 0L
            else -> 0L
        }
    }
}
