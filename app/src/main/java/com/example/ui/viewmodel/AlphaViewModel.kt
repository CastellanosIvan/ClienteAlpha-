package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ContenidoEntity
import com.example.data.local.FavoritoConContenido
import com.example.data.local.HistorialConContenido
import com.example.data.local.PreferenciaEntity
import com.example.data.local.UsuarioLocalEntity
import com.example.data.local.VerMasTardeConContenido
import com.example.data.model.ContentType
import com.example.data.model.EpgProgram
import com.example.data.model.LiveChannelItem
import com.example.data.model.MovieDetail
import com.example.data.model.MovieItem
import com.example.data.model.PlaybackRequest
import com.example.data.model.SeriesDetail
import com.example.data.model.SeriesItem
import com.example.data.repository.AlphaRepository
import com.example.data.repository.CatalogSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UserSessionState {
    data object Loading : UserSessionState
    data object LoggedOut : UserSessionState
    data class LoggedIn(val user: UsuarioLocalEntity) : UserSessionState
}

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Success(val catalog: CatalogSnapshot) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}

sealed interface DetailUiState<out T> {
    data object Loading : DetailUiState<Nothing>
    data class Success<T>(val data: T) : DetailUiState<T>
    data class Error(val message: String) : DetailUiState<Nothing>
}

class AlphaViewModel(
    private val repository: AlphaRepository
) : ViewModel() {

    val sessionState: StateFlow<UserSessionState> = repository.currentUser
        .map { user ->
            if (user != null) UserSessionState.LoggedIn(user) else UserSessionState.LoggedOut
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSessionState.Loading)

    val currentUser: StateFlow<UsuarioLocalEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val favorites: StateFlow<List<FavoritoConContenido>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchLater: StateFlow<List<VerMasTardeConContenido>> = repository.watchLater
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistorialConContenido>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<PreferenciaEntity> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PreferenciaEntity())

    private val _catalogState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

    private val _movieDetailState = MutableStateFlow<DetailUiState<MovieDetail>>(DetailUiState.Loading)
    val movieDetailState: StateFlow<DetailUiState<MovieDetail>> = _movieDetailState.asStateFlow()

    private val _seriesDetailState = MutableStateFlow<DetailUiState<SeriesDetail>>(DetailUiState.Loading)
    val seriesDetailState: StateFlow<DetailUiState<SeriesDetail>> = _seriesDetailState.asStateFlow()

    private val _channelEpg = MutableStateFlow<List<EpgProgram>>(emptyList())
    val channelEpg: StateFlow<List<EpgProgram>> = _channelEpg.asStateFlow()

    private val _activePlayback = MutableStateFlow<PlaybackRequest?>(null)
    val activePlayback: StateFlow<PlaybackRequest?> = _activePlayback.asStateFlow()

    init {
        refreshCatalog(force = false)
    }

    fun refreshCatalog(force: Boolean = true) {
        viewModelScope.launch {
            _catalogState.value = CatalogUiState.Loading
            repository.loadCatalog(forceRefresh = force)
                .onSuccess { snapshot ->
                    _catalogState.value = CatalogUiState.Success(snapshot)
                }
                .onFailure { error ->
                    _catalogState.value = CatalogUiState.Error(
                        error.localizedMessage ?: "No se pudo conectar con flashtv.mx"
                    )
                }
        }
    }

    fun loginOpenAccess(usuarioInput: String) {
        viewModelScope.launch {
            repository.loginOpenAccess(usuarioInput)
        }
    }

    fun registerWithUniqueCode(nombre: String, correo: String, codigoUnico: String) {
        viewModelScope.launch {
            repository.registerWithUniqueCode(nombre, correo, codigoUnico)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun loadMovieDetail(movieId: Int) {
        viewModelScope.launch {
            _movieDetailState.value = DetailUiState.Loading
            repository.getMovieDetail(movieId)
                .onSuccess { _movieDetailState.value = DetailUiState.Success(it) }
                .onFailure { err ->
                    val cached = repository.getCachedMovie(movieId)
                    if (cached != null) {
                        _movieDetailState.value = DetailUiState.Success(
                            MovieDetail(
                                id = cached.id,
                                title = cached.title,
                                posterUrl = cached.posterUrl,
                                backdropUrl = cached.posterUrl,
                                synopsis = "Sinopsis no disponible en este momento.",
                                duration = "N/D",
                                rating = cached.rating,
                                classification = "General",
                                releaseDate = "",
                                genre = cached.categoryName,
                                director = "",
                                cast = "",
                                containerExtension = cached.containerExtension,
                                streamUrl = cached.streamUrl
                            )
                        )
                    } else {
                        _movieDetailState.value = DetailUiState.Error(
                            err.localizedMessage ?: "Error al cargar detalles"
                        )
                    }
                }
        }
    }

    fun loadSeriesDetail(seriesId: Int) {
        viewModelScope.launch {
            _seriesDetailState.value = DetailUiState.Loading
            repository.getSeriesDetail(seriesId)
                .onSuccess { _seriesDetailState.value = DetailUiState.Success(it) }
                .onFailure { err ->
                    _seriesDetailState.value = DetailUiState.Error(
                        err.localizedMessage ?: "Error al cargar la serie"
                    )
                }
        }
    }

    fun loadChannelEpg(channelId: Int) {
        viewModelScope.launch {
            _channelEpg.value = emptyList()
            _channelEpg.value = repository.getChannelEpg(channelId)
        }
    }

    fun observeIsFavorite(contentId: String) = repository.observeIsFavorite(contentId)
    fun observeIsWatchLater(contentId: String) = repository.observeIsWatchLater(contentId)
    fun observeHistoryForContent(contentId: String) = repository.observeHistoryForContent(contentId)

    fun toggleMovieFavorite(movie: MovieItem) {
        viewModelScope.launch {
            repository.toggleFavorite(movie.toContenidoEntity())
        }
    }

    fun toggleMovieFavorite(movie: MovieDetail) {
        viewModelScope.launch {
            repository.toggleFavorite(movie.toContenidoEntity())
        }
    }

    fun toggleMovieWatchLater(movie: MovieDetail) {
        viewModelScope.launch {
            repository.toggleWatchLater(movie.toContenidoEntity())
        }
    }

    fun toggleSeriesFavorite(series: SeriesItem) {
        viewModelScope.launch {
            repository.toggleFavorite(series.toContenidoEntity())
        }
    }

    fun toggleSeriesFavorite(series: SeriesDetail) {
        viewModelScope.launch {
            repository.toggleFavorite(series.toContenidoEntity())
        }
    }

    fun toggleSeriesWatchLater(series: SeriesDetail) {
        viewModelScope.launch {
            repository.toggleWatchLater(series.toContenidoEntity())
        }
    }

    fun toggleChannelFavorite(channel: LiveChannelItem) {
        viewModelScope.launch {
            repository.toggleFavorite(channel.toContenidoEntity())
        }
    }

    fun removeFavorite(contentId: String) {
        viewModelScope.launch { repository.removeFavorite(contentId) }
    }

    fun removeWatchLater(contentId: String) {
        viewModelScope.launch { repository.removeWatchLater(contentId) }
    }

    fun preparePlayback(request: PlaybackRequest, onReady: () -> Unit) {
        viewModelScope.launch {
            val historyId = if (request.episodeId != null) {
                "${request.contentId}_ep_${request.episodeId}"
            } else {
                request.contentId
            }
            val savedPos = if (request.contentType == ContentType.LIVE) {
                0L
            } else if (request.startPositionMs > 0L) {
                request.startPositionMs
            } else {
                repository.getSavedProgress(historyId)
            }
            _activePlayback.value = request.copy(startPositionMs = savedPos)
            onReady()
        }
    }

    fun savePlaybackProgress(
        request: PlaybackRequest,
        positionMs: Long,
        durationMs: Long
    ) {
        viewModelScope.launch {
            val refId = request.contentId.substringAfter("_").toIntOrNull() ?: 0
            val contenido = ContenidoEntity(
                idContenido = request.contentId,
                tipo = request.contentType.dbValue,
                idReferencia = refId,
                titulo = request.title,
                miniatura = request.posterUrl,
                streamUrl = request.streamUrl
            )
            val historyId = if (request.episodeId != null) {
                "${request.contentId}_ep_${request.episodeId}"
            } else {
                request.contentId
            }
            repository.savePlaybackProgress(
                contenido = contenido,
                historyId = historyId,
                streamUrl = request.streamUrl,
                progresoMs = positionMs,
                duracionTotalMs = durationMs,
                episodeId = request.episodeId,
                episodeTitle = request.subtitle.takeIf { request.episodeId != null },
                seasonNumber = request.seasonNum,
                episodeNumber = request.episodeNum
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun updatePreferences(calidadVideo: String, idioma: String, subtitulos: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences(calidadVideo, idioma, subtitulos)
        }
    }

    private fun MovieItem.toContenidoEntity() = ContenidoEntity(
        idContenido = AlphaRepository.contentKey(ContentType.MOVIE, id),
        tipo = ContentType.MOVIE.dbValue,
        idReferencia = id,
        titulo = title,
        miniatura = posterUrl,
        clasificacion = rating,
        genero = categoryName,
        streamUrl = streamUrl,
        containerExtension = containerExtension
    )

    private fun MovieDetail.toContenidoEntity() = ContenidoEntity(
        idContenido = AlphaRepository.contentKey(ContentType.MOVIE, id),
        tipo = ContentType.MOVIE.dbValue,
        idReferencia = id,
        titulo = title,
        miniatura = posterUrl,
        duracion = duration,
        clasificacion = classification,
        genero = genre,
        streamUrl = streamUrl,
        containerExtension = containerExtension
    )

    private fun SeriesItem.toContenidoEntity() = ContenidoEntity(
        idContenido = AlphaRepository.contentKey(ContentType.SERIES, id),
        tipo = ContentType.SERIES.dbValue,
        idReferencia = id,
        titulo = title,
        miniatura = posterUrl,
        clasificacion = rating,
        genero = genre
    )

    private fun SeriesDetail.toContenidoEntity() = ContenidoEntity(
        idContenido = AlphaRepository.contentKey(ContentType.SERIES, id),
        tipo = ContentType.SERIES.dbValue,
        idReferencia = id,
        titulo = title,
        miniatura = posterUrl,
        clasificacion = rating,
        genero = genre
    )

    private fun LiveChannelItem.toContenidoEntity() = ContenidoEntity(
        idContenido = AlphaRepository.contentKey(ContentType.LIVE, id),
        tipo = ContentType.LIVE.dbValue,
        idReferencia = id,
        titulo = name,
        miniatura = logoUrl,
        genero = categoryName,
        streamUrl = streamUrl
    )

    class Factory(private val repository: AlphaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AlphaViewModel(repository) as T
        }
    }
}
