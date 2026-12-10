package com.example.data.repository

import com.example.data.local.AlphaDao
import com.example.data.local.ContenidoEntity
import com.example.data.local.FavoritoConContenido
import com.example.data.local.FavoritoEntity
import com.example.data.local.HistorialConContenido
import com.example.data.local.HistorialEntity
import com.example.data.local.PreferenciaEntity
import com.example.data.local.UsuarioLocalEntity
import com.example.data.local.VerMasTardeConContenido
import com.example.data.local.VerMasTardeEntity
import com.example.data.model.CategoryItem
import com.example.data.model.ContentType
import com.example.data.model.EpgProgram
import com.example.data.model.LiveChannelItem
import com.example.data.model.MovieDetail
import com.example.data.model.MovieItem
import com.example.data.model.SeriesDetail
import com.example.data.model.SeriesItem
import com.example.data.remote.XtreamApiService
import com.example.data.remote.XtreamJsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class CatalogSnapshot(
    val movieCategories: List<CategoryItem> = emptyList(),
    val movies: List<MovieItem> = emptyList(),
    val seriesCategories: List<CategoryItem> = emptyList(),
    val series: List<SeriesItem> = emptyList(),
    val liveCategories: List<CategoryItem> = emptyList(),
    val liveChannels: List<LiveChannelItem> = emptyList()
)

class AlphaRepository(
    private val api: XtreamApiService,
    private val dao: AlphaDao
) {
    private var cachedCatalog: CatalogSnapshot? = null

    val currentUser: Flow<UsuarioLocalEntity?> = dao.observeCurrentUser()
    val favorites: Flow<List<FavoritoConContenido>> = dao.observeFavoritos()
    val watchLater: Flow<List<VerMasTardeConContenido>> = dao.observeVerMasTarde()
    val history: Flow<List<HistorialConContenido>> = dao.observeHistorial()
    val preferences: Flow<PreferenciaEntity> = dao.observePreferencias().map {
        it ?: PreferenciaEntity()
    }

    // --- Autenticación Local (HU-01, HU-02) ---
    suspend fun loginOpenAccess(usuarioInput: String) {
        val cleanName = usuarioInput.trim().ifBlank { "Usuario Alpha+" }
        val email = if (cleanName.contains("@")) cleanName else "${cleanName.lowercase().replace(" ", ".")}@alphaplus.mx"
        dao.logoutAllUsers()
        dao.insertUser(
            UsuarioLocalEntity(
                nombre = cleanName,
                correo = email,
                token = "alpha_session_local"
            )
        )
        // Inicializar preferencias por defecto si no existen
        dao.upsertPreferencias(PreferenciaEntity())
    }

    suspend fun registerWithUniqueCode(
        nombre: String,
        correo: String,
        codigoUnico: String
    ) {
        val finalName = nombre.trim().ifBlank { "Nuevo Usuario" }
        val finalEmail = correo.trim().ifBlank { "usuario@alphaplus.mx" }
        val finalCode = codigoUnico.trim().ifBlank { "ALPHA-001" }
        dao.logoutAllUsers()
        dao.insertUser(
            UsuarioLocalEntity(
                nombre = finalName,
                correo = finalEmail,
                codigoUnico = finalCode,
                token = "alpha_registered_$finalCode"
            )
        )
        dao.upsertPreferencias(PreferenciaEntity())
    }

    suspend fun logout() {
        dao.logoutAllUsers()
    }

    // --- Catálogo Remoto (flashtv.mx) ---
    suspend fun loadCatalog(forceRefresh: Boolean = false): Result<CatalogSnapshot> = withContext(Dispatchers.IO) {
        if (!forceRefresh && cachedCatalog != null) {
            return@withContext Result.success(cachedCatalog!!)
        }
        runCatching {
            coroutineScope {
                val vodCatsDeferred = async { runCatching { api.getVodCategories().string() } }
                val vodStreamsDeferred = async { runCatching { api.getVodStreams().string() } }
                val seriesCatsDeferred = async { runCatching { api.getSeriesCategories().string() } }
                val seriesDeferred = async { runCatching { api.getSeries().string() } }
                val liveCatsDeferred = async { runCatching { api.getLiveCategories().string() } }
                val liveStreamsDeferred = async { runCatching { api.getLiveStreams().string() } }

                val vodStreamsResult = vodStreamsDeferred.await()
                val seriesResult = seriesDeferred.await()
                val liveStreamsResult = liveStreamsDeferred.await()

                if (vodStreamsResult.isFailure && seriesResult.isFailure && liveStreamsResult.isFailure) {
                    throw vodStreamsResult.exceptionOrNull()
                        ?: IllegalStateException("No se pudo conectar con flashtv.mx")
                }

                val movieCats = vodCatsDeferred.await().getOrNull()
                    ?.let { XtreamJsonParser.parseCategories(it) }.orEmpty()
                val movieCatMap = movieCats.associate { it.id to it.name }
                val movies = vodStreamsResult.getOrNull()
                    ?.let { XtreamJsonParser.parseMovies(it, movieCatMap) }.orEmpty()

                val seriesCats = seriesCatsDeferred.await().getOrNull()
                    ?.let { XtreamJsonParser.parseCategories(it) }.orEmpty()
                val seriesCatMap = seriesCats.associate { it.id to it.name }
                val series = seriesResult.getOrNull()
                    ?.let { XtreamJsonParser.parseSeries(it, seriesCatMap) }.orEmpty()

                val liveCats = liveCatsDeferred.await().getOrNull()
                    ?.let { XtreamJsonParser.parseCategories(it) }.orEmpty()
                val liveCatMap = liveCats.associate { it.id to it.name }
                val liveChannels = liveStreamsResult.getOrNull()
                    ?.let { XtreamJsonParser.parseLiveChannels(it, liveCatMap) }.orEmpty()

                CatalogSnapshot(
                    movieCategories = movieCats,
                    movies = movies,
                    seriesCategories = seriesCats,
                    series = series,
                    liveCategories = liveCats,
                    liveChannels = liveChannels
                ).also { cachedCatalog = it }
            }
        }
    }

    fun getCachedMovie(movieId: Int): MovieItem? =
        cachedCatalog?.movies?.firstOrNull { it.id == movieId }

    fun getCachedSeries(seriesId: Int): SeriesItem? =
        cachedCatalog?.series?.firstOrNull { it.id == seriesId }

    fun getCachedChannel(channelId: Int): LiveChannelItem? =
        cachedCatalog?.liveChannels?.firstOrNull { it.id == channelId }

    suspend fun getMovieDetail(movieId: Int): Result<MovieDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = api.getVodInfo(vodId = movieId).string()
            XtreamJsonParser.parseMovieDetail(raw, getCachedMovie(movieId))
        }
    }

    suspend fun getSeriesDetail(seriesId: Int): Result<SeriesDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = api.getSeriesInfo(seriesId = seriesId).string()
            XtreamJsonParser.parseSeriesDetail(raw, seriesId, getCachedSeries(seriesId))
        }
    }

    suspend fun getChannelEpg(channelId: Int): List<EpgProgram> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = api.getShortEpg(streamId = channelId).string()
            XtreamJsonParser.parseEpgPrograms(raw)
        }.getOrDefault(emptyList())
    }

    // --- Favoritos (HU-11) ---
    fun observeIsFavorite(contentId: String): Flow<Boolean> = dao.observeIsFavorito(contentId)

    suspend fun toggleFavorite(contenido: ContenidoEntity) {
        dao.upsertContenido(contenido)
        if (dao.isFavoritoOnce(contenido.idContenido)) {
            dao.deleteFavorito(contenido.idContenido)
        } else {
            dao.insertFavorito(FavoritoEntity(idContenido = contenido.idContenido))
        }
    }

    suspend fun removeFavorite(contentId: String) {
        dao.deleteFavorito(contentId)
    }

    // --- Ver más tarde (HU-12) ---
    fun observeIsWatchLater(contentId: String): Flow<Boolean> = dao.observeIsVerMasTarde(contentId)

    suspend fun toggleWatchLater(contenido: ContenidoEntity) {
        dao.upsertContenido(contenido)
        if (dao.isVerMasTardeOnce(contenido.idContenido)) {
            dao.deleteVerMasTarde(contenido.idContenido)
        } else {
            dao.insertVerMasTarde(VerMasTardeEntity(idContenido = contenido.idContenido))
        }
    }

    suspend fun removeWatchLater(contentId: String) {
        dao.deleteVerMasTarde(contentId)
    }

    // --- Historial y Progreso (HU-06, HU-08) ---
    fun observeHistoryForContent(contentId: String): Flow<List<HistorialEntity>> =
        dao.observeHistorialForContent(contentId)

    suspend fun getSavedProgress(historyId: String): Long =
        dao.getHistorialById(historyId)?.progresoMs ?: 0L

    suspend fun savePlaybackProgress(
        contenido: ContenidoEntity,
        historyId: String,
        streamUrl: String,
        progresoMs: Long,
        duracionTotalMs: Long,
        episodeId: String? = null,
        episodeTitle: String? = null,
        seasonNumber: Int? = null,
        episodeNumber: Int? = null
    ) {
        dao.upsertContenido(contenido)
        dao.upsertHistorial(
            HistorialEntity(
                idHistorial = historyId,
                idContenido = contenido.idContenido,
                episodeId = episodeId,
                episodeTitle = episodeTitle,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                streamUrl = streamUrl,
                fechaReproduccion = System.currentTimeMillis(),
                progresoMs = progresoMs,
                duracionTotalMs = duracionTotalMs
            )
        )
    }

    suspend fun clearHistory() {
        dao.clearHistorial()
    }

    // --- Preferencias ---
    suspend fun updatePreferences(calidadVideo: String, idioma: String, subtitulos: Boolean) {
        dao.upsertPreferencias(
            PreferenciaEntity(
                idPreferencia = 1,
                idUsuario = 1,
                calidadVideo = calidadVideo,
                idioma = idioma,
                subtitulos = subtitulos
            )
        )
    }

    companion object {
        fun contentKey(type: ContentType, id: Int): String = "${type.dbValue}_$id"
    }
}
