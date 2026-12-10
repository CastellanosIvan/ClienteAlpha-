package com.example.data.model

enum class ContentType(val dbValue: String) {
    MOVIE("pelicula"),
    SERIES("serie"),
    LIVE("canal");

    companion object {
        fun fromDb(value: String): ContentType = when (value) {
            "serie" -> SERIES
            "canal" -> LIVE
            else -> MOVIE
        }
    }
}

data class CategoryItem(
    val id: String,
    val name: String
)

data class MovieItem(
    val id: Int,
    val title: String,
    val posterUrl: String,
    val categoryId: String,
    val categoryName: String,
    val rating: String,
    val added: String,
    val containerExtension: String,
    val streamUrl: String
)

data class MovieDetail(
    val id: Int,
    val title: String,
    val posterUrl: String,
    val backdropUrl: String,
    val synopsis: String,
    val duration: String,
    val rating: String,
    val classification: String,
    val releaseDate: String,
    val genre: String,
    val director: String,
    val cast: String,
    val containerExtension: String,
    val streamUrl: String
)

data class SeriesItem(
    val id: Int,
    val title: String,
    val posterUrl: String,
    val categoryId: String,
    val categoryName: String,
    val rating: String,
    val releaseDate: String,
    val plot: String,
    val genre: String
)

data class SeriesDetail(
    val id: Int,
    val title: String,
    val posterUrl: String,
    val backdropUrl: String,
    val synopsis: String,
    val genre: String,
    val rating: String,
    val releaseDate: String,
    val cast: String,
    val director: String,
    val seasons: List<SeasonItem>
)

data class SeasonItem(
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int,
    val episodes: List<EpisodeItem>
)

data class EpisodeItem(
    val id: String,
    val episodeNum: Int,
    val seasonNum: Int,
    val title: String,
    val synopsis: String,
    val duration: String,
    val durationSeconds: Long,
    val posterUrl: String,
    val containerExtension: String,
    val streamUrl: String
)

data class LiveChannelItem(
    val id: Int,
    val num: Int,
    val name: String,
    val logoUrl: String,
    val categoryId: String,
    val categoryName: String,
    val epgChannelId: String,
    val streamUrl: String,
    val fallbackTsUrl: String
)

data class EpgProgram(
    val title: String,
    val description: String,
    val startTime: String,
    val endTime: String
)

data class PlaybackRequest(
    val contentId: String,
    val contentType: ContentType,
    val title: String,
    val subtitle: String = "",
    val posterUrl: String = "",
    val streamUrl: String,
    val fallbackUrl: String? = null,
    val fallbackUrls: List<String> = emptyList(),
    val episodeId: String? = null,
    val seasonNum: Int? = null,
    val episodeNum: Int? = null,
    val startPositionMs: Long = 0L
)
