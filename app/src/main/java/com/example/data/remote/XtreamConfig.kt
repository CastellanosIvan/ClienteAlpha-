package com.example.data.remote

object XtreamConfig {
    const val BASE_URL = "http://flashtv.mx:80/"
    const val SERVER_USER = "PruebaTec"
    const val SERVER_PASS = "PruebaTec"

    fun buildMovieStreamUrl(streamId: Int, extension: String): String {
        val ext = extension.ifBlank { "mp4" }
        return "${BASE_URL}movie/$SERVER_USER/$SERVER_PASS/$streamId.$ext"
    }

    fun buildEpisodeStreamUrl(episodeId: String, extension: String): String {
        val ext = extension.ifBlank { "mp4" }
        return "${BASE_URL}series/$SERVER_USER/$SERVER_PASS/$episodeId.$ext"
    }

    fun buildLiveHlsUrl(streamId: Int): String {
        return "${BASE_URL}live/$SERVER_USER/$SERVER_PASS/$streamId.m3u8"
    }

    fun buildLiveTsUrl(streamId: Int): String {
        return "${BASE_URL}live/$SERVER_USER/$SERVER_PASS/$streamId.ts"
    }

    fun buildLiveRawUrl(streamId: Int): String {
        return "${BASE_URL}$SERVER_USER/$SERVER_PASS/$streamId"
    }
}
