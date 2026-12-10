package com.example.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface XtreamApiService {

    @GET("player_api.php")
    suspend fun getServerInfo(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getVodCategories(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_vod_categories"
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getVodStreams(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_vod_streams"
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getVodInfo(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_vod_info",
        @Query("vod_id") vodId: Int
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getSeriesCategories(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_series_categories"
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getSeries(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_series"
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getSeriesInfo(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_series_info",
        @Query("series_id") seriesId: Int
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getLiveCategories(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_live_categories"
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getLiveStreams(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_live_streams"
    ): ResponseBody

    @GET("player_api.php")
    suspend fun getShortEpg(
        @Query("username") username: String = XtreamConfig.SERVER_USER,
        @Query("password") password: String = XtreamConfig.SERVER_PASS,
        @Query("action") action: String = "get_short_epg",
        @Query("stream_id") streamId: Int,
        @Query("limit") limit: Int = 4
    ): ResponseBody
}
