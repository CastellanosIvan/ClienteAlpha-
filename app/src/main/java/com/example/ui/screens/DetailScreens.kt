package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.HistorialEntity
import com.example.data.model.ContentType
import com.example.data.model.EpisodeItem
import com.example.data.model.MovieDetail
import com.example.data.model.PlaybackRequest
import com.example.data.model.SeriesDetail
import com.example.data.repository.AlphaRepository
import com.example.ui.components.AlphaAsyncPoster
import com.example.ui.components.CatalogErrorView
import com.example.ui.components.CatalogLoadingView
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaGold
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaOutline
import com.example.ui.theme.AlphaSurface
import com.example.ui.theme.AlphaSurfaceElevated
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary
import com.example.ui.viewmodel.AlphaViewModel
import com.example.ui.viewmodel.DetailUiState

@Composable
fun MovieDetailScreen(
    movieId: Int,
    viewModel: AlphaViewModel,
    onBack: () -> Unit,
    onPlayMovie: (PlaybackRequest) -> Unit
) {
    LaunchedEffect(movieId) {
        viewModel.loadMovieDetail(movieId)
    }

    val state by viewModel.movieDetailState.collectAsStateWithLifecycle()
    val contentKey = remember(movieId) { AlphaRepository.contentKey(ContentType.MOVIE, movieId) }
    val isFavorite by viewModel.observeIsFavorite(contentKey).collectAsStateWithLifecycle(false)
    val isWatchLater by viewModel.observeIsWatchLater(contentKey).collectAsStateWithLifecycle(false)
    val historyList by viewModel.observeHistoryForContent(contentKey).collectAsStateWithLifecycle(emptyList())
    val savedProgress = historyList.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlphaObsidian)
            .navigationBarsPadding()
    ) {
        when (val current = state) {
            is DetailUiState.Loading -> CatalogLoadingView("Cargando detalles de la película...")
            is DetailUiState.Error -> CatalogErrorView(
                message = current.message,
                onRetry = { viewModel.loadMovieDetail(movieId) }
            )
            is DetailUiState.Success -> {
                val movie: MovieDetail = current.data
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 32.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp)
                        ) {
                            AlphaAsyncPoster(
                                imageUrl = movie.backdropUrl.ifBlank { movie.posterUrl },
                                contentDescription = movie.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                AlphaObsidian.copy(alpha = 0.35f),
                                                AlphaObsidian.copy(alpha = 0.65f),
                                                AlphaObsidian
                                            )
                                        )
                                    )
                            )

                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(16.dp)
                                    .clip(CircleShape)
                                    .background(AlphaObsidian.copy(alpha = 0.7f))
                                    .testTag("movie_detail_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = AlphaTextPrimary
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                AlphaAsyncPoster(
                                    imageUrl = movie.posterUrl,
                                    contentDescription = movie.title,
                                    modifier = Modifier
                                        .width(110.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, AlphaOutline, RoundedCornerShape(14.dp))
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = movie.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = AlphaTextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (movie.rating.isNotBlank()) {
                                            MetadataBadge(
                                                text = "★ ${movie.rating}",
                                                bgColor = AlphaGold.copy(alpha = 0.18f),
                                                textColor = AlphaGold
                                            )
                                        }
                                        MetadataBadge(
                                            text = movie.classification,
                                            bgColor = AlphaSurfaceElevated,
                                            textColor = AlphaTextPrimary
                                        )
                                        if (movie.duration.isNotBlank()) {
                                            MetadataBadge(
                                                text = movie.duration,
                                                bgColor = AlphaSurfaceElevated,
                                                textColor = AlphaTextSecondary
                                            )
                                        }
                                    }
                                    if (movie.genre.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = movie.genre,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AlphaTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val playLabel = if (savedProgress != null && savedProgress.progresoMs > 10_000L) {
                                "Continuar película"
                            } else {
                                "Reproducir película"
                            }

                            Button(
                                onClick = {
                                    onPlayMovie(
                                        PlaybackRequest(
                                            contentId = contentKey,
                                            contentType = ContentType.MOVIE,
                                            title = movie.title,
                                            subtitle = movie.genre,
                                            posterUrl = movie.posterUrl,
                                            streamUrl = movie.streamUrl,
                                            startPositionMs = savedProgress?.progresoMs ?: 0L
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AlphaCrimsonBright,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("play_movie_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(playLabel, fontWeight = FontWeight.Bold)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleMovieFavorite(movie) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("movie_favorite_button")
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (isFavorite) AlphaCrimsonBright else AlphaTextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isFavorite) "En favoritos" else "Favorito",
                                        color = AlphaTextPrimary
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.toggleMovieWatchLater(movie) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("movie_watch_later_button")
                                ) {
                                    Icon(
                                        imageVector = if (isWatchLater) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = null,
                                        tint = if (isWatchLater) AlphaGold else AlphaTextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isWatchLater) "Guardada" else "Ver tarde",
                                        color = AlphaTextPrimary
                                    )
                                }
                            }

                            Text(
                                text = "Sinopsis",
                                style = MaterialTheme.typography.titleLarge,
                                color = AlphaTextPrimary
                            )
                            Text(
                                text = movie.synopsis,
                                style = MaterialTheme.typography.bodyLarge,
                                color = AlphaTextSecondary
                            )

                            if (movie.director.isNotBlank() || movie.cast.isNotBlank() || movie.releaseDate.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = AlphaSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, AlphaOutline, RoundedCornerShape(16.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (movie.releaseDate.isNotBlank()) {
                                            DetailMetaLine("Estreno", movie.releaseDate)
                                        }
                                        if (movie.director.isNotBlank()) {
                                            DetailMetaLine("Dirección", movie.director)
                                        }
                                        if (movie.cast.isNotBlank()) {
                                            DetailMetaLine("Reparto", movie.cast)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeriesDetailScreen(
    seriesId: Int,
    viewModel: AlphaViewModel,
    onBack: () -> Unit,
    onPlayEpisode: (PlaybackRequest) -> Unit
) {
    LaunchedEffect(seriesId) {
        viewModel.loadSeriesDetail(seriesId)
    }

    val state by viewModel.seriesDetailState.collectAsStateWithLifecycle()
    val contentKey = remember(seriesId) { AlphaRepository.contentKey(ContentType.SERIES, seriesId) }
    val isFavorite by viewModel.observeIsFavorite(contentKey).collectAsStateWithLifecycle(false)
    val isWatchLater by viewModel.observeIsWatchLater(contentKey).collectAsStateWithLifecycle(false)
    val historyList by viewModel.observeHistoryForContent(contentKey).collectAsStateWithLifecycle(emptyList())
    val historyByEpisode = remember(historyList) {
        historyList.associateBy { it.episodeId ?: "" }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlphaObsidian)
            .navigationBarsPadding()
    ) {
        when (val current = state) {
            is DetailUiState.Loading -> CatalogLoadingView("Cargando temporadas y episodios...")
            is DetailUiState.Error -> CatalogErrorView(
                message = current.message,
                onRetry = { viewModel.loadSeriesDetail(seriesId) }
            )
            is DetailUiState.Success -> {
                val series: SeriesDetail = current.data
                var selectedSeasonIndex by remember(series.id) { mutableIntStateOf(0) }
                val activeSeason = series.seasons.getOrNull(selectedSeasonIndex)

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                        ) {
                            AlphaAsyncPoster(
                                imageUrl = series.backdropUrl.ifBlank { series.posterUrl },
                                contentDescription = series.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                AlphaObsidian.copy(alpha = 0.35f),
                                                AlphaObsidian.copy(alpha = 0.7f),
                                                AlphaObsidian
                                            )
                                        )
                                    )
                            )
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(16.dp)
                                    .clip(CircleShape)
                                    .background(AlphaObsidian.copy(alpha = 0.7f))
                                    .testTag("series_detail_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = AlphaTextPrimary
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = series.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AlphaTextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (series.rating.isNotBlank()) {
                                        MetadataBadge(
                                            text = "★ ${series.rating}",
                                            bgColor = AlphaGold.copy(alpha = 0.18f),
                                            textColor = AlphaGold
                                        )
                                    }
                                    if (series.genre.isNotBlank()) {
                                        MetadataBadge(
                                            text = series.genre,
                                            bgColor = AlphaSurfaceElevated,
                                            textColor = AlphaTextPrimary
                                        )
                                    }
                                    MetadataBadge(
                                        text = "${series.seasons.size} Temporadas",
                                        bgColor = AlphaSurfaceElevated,
                                        textColor = AlphaTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleSeriesFavorite(series) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("series_favorite_button")
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (isFavorite) AlphaCrimsonBright else AlphaTextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isFavorite) "En favoritos" else "Favorito",
                                        color = AlphaTextPrimary
                                    )
                                }
                                OutlinedButton(
                                    onClick = { viewModel.toggleSeriesWatchLater(series) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("series_watch_later_button")
                                ) {
                                    Icon(
                                        imageVector = if (isWatchLater) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = null,
                                        tint = if (isWatchLater) AlphaGold else AlphaTextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isWatchLater) "Guardada" else "Ver tarde",
                                        color = AlphaTextPrimary
                                    )
                                }
                            }

                            Text(
                                text = series.synopsis,
                                style = MaterialTheme.typography.bodyLarge,
                                color = AlphaTextSecondary
                            )
                        }
                    }

                    if (series.seasons.isNotEmpty()) {
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(series.seasons.indices.toList()) { idx ->
                                    val season = series.seasons[idx]
                                    FilterChip(
                                        selected = idx == selectedSeasonIndex,
                                        onClick = { selectedSeasonIndex = idx },
                                        label = { Text(season.name) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AlphaCrimsonBright,
                                            selectedLabelColor = Color.White,
                                            containerColor = AlphaSurfaceElevated,
                                            labelColor = AlphaTextSecondary
                                        ),
                                        border = null
                                    )
                                }
                            }
                        }

                        if (activeSeason != null) {
                            items(activeSeason.episodes, key = { it.id }) { ep ->
                                val epHistory = historyByEpisode[ep.id]
                                EpisodeRowCard(
                                    episode = ep,
                                    history = epHistory,
                                    onPlay = {
                                        onPlayEpisode(
                                            PlaybackRequest(
                                                contentId = contentKey,
                                                contentType = ContentType.SERIES,
                                                title = series.title,
                                                subtitle = "T${ep.seasonNum} E${ep.episodeNum} • ${ep.title}",
                                                posterUrl = series.posterUrl,
                                                streamUrl = ep.streamUrl,
                                                episodeId = ep.id,
                                                seasonNum = ep.seasonNum,
                                                episodeNum = ep.episodeNum,
                                                startPositionMs = epHistory?.progresoMs ?: 0L
                                            )
                                        )
                                    },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: EpisodeItem,
    history: HistorialEntity?,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressFraction = if (history != null && history.duracionTotalMs > 0L) {
        (history.progresoMs.toFloat() / history.duracionTotalMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AlphaSurface,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, AlphaOutline, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AlphaSurfaceElevated)
                ) {
                    AlphaAsyncPoster(
                        imageUrl = episode.posterUrl,
                        contentDescription = episode.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AlphaObsidian.copy(alpha = 0.78f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Reproducir episodio",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Episodio ${episode.episodeNum} • ${episode.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = AlphaTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (episode.duration.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = AlphaTextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = episode.duration,
                                style = MaterialTheme.typography.labelSmall,
                                color = AlphaTextSecondary
                            )
                        }
                    }
                    if (episode.synopsis.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = episode.synopsis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlphaTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (progressFraction > 0.02f) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = AlphaCrimsonBright,
                    trackColor = AlphaSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        }
    }
}

@Composable
private fun MetadataBadge(
    text: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DetailMetaLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelLarge,
            color = AlphaTextPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = AlphaTextSecondary
        )
    }
}
