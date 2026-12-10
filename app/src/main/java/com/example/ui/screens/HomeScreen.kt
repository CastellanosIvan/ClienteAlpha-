package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HistorialConContenido
import com.example.data.model.ContentType
import com.example.data.model.LiveChannelItem
import com.example.data.model.MovieItem
import com.example.data.model.PlaybackRequest
import com.example.data.model.SeriesItem
import com.example.ui.components.AlphaAsyncPoster
import com.example.ui.components.CatalogErrorView
import com.example.ui.components.CatalogLoadingView
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaGold
import com.example.ui.theme.AlphaLiveCyan
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaOutline
import com.example.ui.theme.AlphaSurface
import com.example.ui.theme.AlphaSurfaceElevated
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary
import com.example.ui.viewmodel.CatalogUiState

@Composable
fun HomeScreen(
    catalogState: CatalogUiState,
    history: List<HistorialConContenido>,
    onRetry: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateSeries: () -> Unit,
    onNavigateLive: () -> Unit,
    onNavigateMyList: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onSeriesClick: (Int) -> Unit,
    onPlayMovie: (MovieItem) -> Unit,
    onPlayChannel: (LiveChannelItem) -> Unit,
    onResumeHistory: (HistorialConContenido) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AlphaObsidian)
    ) {
        HomeTopBar(
            onOpenSearch = onOpenSearch,
            onOpenProfile = onOpenProfile
        )

        when (catalogState) {
            is CatalogUiState.Loading -> CatalogLoadingView()
            is CatalogUiState.Error -> CatalogErrorView(
                message = catalogState.message,
                onRetry = onRetry
            )
            is CatalogUiState.Success -> {
                val catalog = catalogState.catalog
                val featuredMovie = catalog.movies.firstOrNull { it.posterUrl.isNotBlank() }
                    ?: catalog.movies.firstOrNull()
                val featuredMovies = catalog.movies.take(20)
                val popularSeries = catalog.series.take(20)
                val featuredLive = catalog.liveChannels.take(15)

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (featuredMovie != null) {
                        item {
                            HeroBannerCard(
                                movie = featuredMovie,
                                onPlay = { onPlayMovie(featuredMovie) },
                                onDetails = { onMovieClick(featuredMovie.id) }
                            )
                        }
                    }

                    // Accesos directos (HU-03)
                    item {
                        QuickAccessRow(
                            onNavigateMovies = onNavigateMovies,
                            onNavigateSeries = onNavigateSeries,
                            onNavigateLive = onNavigateLive,
                            onNavigateMyList = onNavigateMyList,
                            onOpenProfile = onOpenProfile
                        )
                    }

                    // Continuar viendo (HU-08 / Historial)
                    if (history.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Continuar viendo",
                                actionLabel = "Historial",
                                onActionClick = onOpenProfile
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(history, key = { it.historial.idHistorial }) { item ->
                                    val total = item.historial.duracionTotalMs
                                    val prog = item.historial.progresoMs
                                    val fraction = if (total > 0L) (prog.toFloat() / total.toFloat()) else 0.25f
                                    val sub = item.historial.episodeTitle?.takeIf { it.isNotBlank() }
                                        ?: item.contenido.genero
                                    MediaPosterCard(
                                        title = item.contenido.titulo,
                                        posterUrl = item.contenido.miniatura,
                                        rating = "",
                                        subtitle = sub,
                                        progressFraction = fraction,
                                        onClick = { onResumeHistory(item) },
                                        modifier = Modifier.width(126.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Películas destacadas (HU-03)
                    if (featuredMovies.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Películas destacadas",
                                actionLabel = "Ver todas",
                                onActionClick = onNavigateMovies
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(featuredMovies, key = { it.id }) { movie ->
                                    MediaPosterCard(
                                        title = movie.title,
                                        posterUrl = movie.posterUrl,
                                        rating = movie.rating,
                                        subtitle = movie.categoryName,
                                        onClick = { onMovieClick(movie.id) },
                                        modifier = Modifier.width(128.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Series populares (HU-03)
                    if (popularSeries.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Series populares",
                                actionLabel = "Ver todas",
                                onActionClick = onNavigateSeries
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(popularSeries, key = { it.id }) { series ->
                                    MediaPosterCard(
                                        title = series.title,
                                        posterUrl = series.posterUrl,
                                        rating = series.rating,
                                        subtitle = series.categoryName,
                                        onClick = { onSeriesClick(series.id) },
                                        modifier = Modifier.width(128.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Canales de TV en vivo (HU-03, HU-09)
                    if (featuredLive.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "TV en vivo ahora",
                                actionLabel = "Ver guía",
                                onActionClick = onNavigateLive
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(featuredLive, key = { it.id }) { channel ->
                                    LiveChannelMiniCard(
                                        channel = channel,
                                        onClick = { onPlayChannel(channel) }
                                    )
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
private fun HomeTopBar(
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_alpha_plus_logo_1796324900959),
                contentDescription = "Alpha+",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column {
                Text(
                    text = "ALPHA+",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AlphaTextPrimary
                )
                Text(
                    text = "Streaming HD",
                    style = MaterialTheme.typography.labelSmall,
                    color = AlphaCrimsonBright
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AlphaSurfaceElevated)
                    .testTag("home_search_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Buscar",
                    tint = AlphaTextPrimary
                )
            }
            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AlphaSurfaceElevated)
                    .testTag("home_profile_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Perfil y preferencias",
                    tint = AlphaTextPrimary
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    movie: MovieItem,
    onPlay: () -> Unit,
    onDetails: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(340.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, AlphaOutline, RoundedCornerShape(24.dp))
            .clickable(onClick = onDetails)
    ) {
        AlphaAsyncPoster(
            imageUrl = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            AlphaObsidian.copy(alpha = 0.55f),
                            AlphaObsidian.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AlphaCrimsonBright
                ) {
                    Text(
                        text = "DESTACADO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (movie.categoryName.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AlphaSurfaceElevated.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = movie.categoryName,
                            style = MaterialTheme.typography.labelSmall,
                            color = AlphaTextPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (movie.rating.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AlphaSurfaceElevated.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = "★ ${movie.rating}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AlphaGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = movie.title,
                style = MaterialTheme.typography.headlineMedium,
                color = AlphaTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlphaCrimsonBright,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_play_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reproducir", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onDetails,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_details_button")
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = AlphaTextPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Detalles", color = AlphaTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun QuickAccessRow(
    onNavigateMovies: () -> Unit,
    onNavigateSeries: () -> Unit,
    onNavigateLive: () -> Unit,
    onNavigateMyList: () -> Unit,
    onOpenProfile: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            QuickChip(
                icon = Icons.Filled.Movie,
                label = "Películas",
                accent = AlphaCrimsonBright,
                onClick = onNavigateMovies
            )
        }
        item {
            QuickChip(
                icon = Icons.Filled.Tv,
                label = "Series",
                accent = AlphaGold,
                onClick = onNavigateSeries
            )
        }
        item {
            QuickChip(
                icon = Icons.Filled.LiveTv,
                label = "TV en Vivo",
                accent = AlphaLiveCyan,
                onClick = onNavigateLive
            )
        }
        item {
            QuickChip(
                icon = Icons.Filled.Favorite,
                label = "Favoritos",
                accent = AlphaCrimsonBright,
                onClick = onNavigateMyList
            )
        }
        item {
            QuickChip(
                icon = Icons.Filled.Bookmark,
                label = "Ver más tarde",
                accent = AlphaGold,
                onClick = onNavigateMyList
            )
        }
        item {
            QuickChip(
                icon = Icons.Filled.History,
                label = "Historial",
                accent = AlphaLiveCyan,
                onClick = onOpenProfile
            )
        }
    }
}

@Composable
private fun QuickChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AlphaSurface,
        modifier = Modifier
            .border(1.dp, AlphaOutline, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = AlphaTextPrimary
            )
        }
    }
}

@Composable
private fun LiveChannelMiniCard(
    channel: LiveChannelItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AlphaSurface,
        modifier = Modifier
            .width(156.dp)
            .border(1.dp, AlphaOutline, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AlphaCrimsonBright.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "EN VIVO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AlphaCrimsonBright,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "#${channel.num}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AlphaLiveCyan
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            AlphaAsyncPoster(
                imageUrl = channel.logoUrl,
                contentDescription = channel.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AlphaSurfaceElevated)
                    .padding(4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleSmall,
                color = AlphaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = channel.categoryName,
                style = MaterialTheme.typography.labelSmall,
                color = AlphaTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
