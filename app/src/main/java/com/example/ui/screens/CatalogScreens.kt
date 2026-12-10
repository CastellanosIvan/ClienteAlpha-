package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoritoConContenido
import com.example.data.model.CategoryItem
import com.example.data.model.ContentType
import com.example.data.model.EpgProgram
import com.example.data.model.LiveChannelItem
import com.example.data.repository.AlphaRepository
import com.example.ui.components.AlphaEmptyState
import com.example.ui.components.CatalogErrorView
import com.example.ui.components.CatalogLoadingView
import com.example.ui.components.LiveChannelRowCard
import com.example.ui.components.MediaPosterCard
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaLiveCyan
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaSurface
import com.example.ui.theme.AlphaSurfaceElevated
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary
import com.example.ui.viewmodel.CatalogUiState

@Composable
fun MoviesScreen(
    catalogState: CatalogUiState,
    onRetry: () -> Unit,
    onOpenSearch: () -> Unit,
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryId by remember { mutableStateOf("ALL") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AlphaObsidian)
    ) {
        CatalogHeaderBar(
            title = "Películas",
            subtitle = "Explora por género y tendencias",
            onOpenSearch = onOpenSearch
        )

        when (catalogState) {
            is CatalogUiState.Loading -> CatalogLoadingView()
            is CatalogUiState.Error -> CatalogErrorView(catalogState.message, onRetry)
            is CatalogUiState.Success -> {
                val categories = remember(catalogState.catalog.movieCategories) {
                    listOf(
                        CategoryItem("ALL", "Todas"),
                        CategoryItem("TRENDING", "Tendencias")
                    ) + catalogState.catalog.movieCategories
                }

                val filteredMovies = remember(selectedCategoryId, catalogState.catalog.movies) {
                    when (selectedCategoryId) {
                        "ALL" -> catalogState.catalog.movies
                        "TRENDING" -> catalogState.catalog.movies
                            .sortedByDescending { it.rating.toDoubleOrNull() ?: 0.0 }
                            .take(60)
                        else -> catalogState.catalog.movies.filter { it.categoryId == selectedCategoryId }
                    }
                }

                CategoryFilterRow(
                    categories = categories,
                    selectedId = selectedCategoryId,
                    onSelect = { selectedCategoryId = it }
                )

                if (filteredMovies.isEmpty()) {
                    AlphaEmptyState(
                        icon = Icons.Filled.Movie,
                        title = "Sin películas en este género",
                        subtitle = "Selecciona otra categoría para seguir explorando."
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 112.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredMovies, key = { it.id }) { movie ->
                            MediaPosterCard(
                                title = movie.title,
                                posterUrl = movie.posterUrl,
                                rating = movie.rating,
                                subtitle = movie.categoryName,
                                onClick = { onMovieClick(movie.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeriesScreen(
    catalogState: CatalogUiState,
    onRetry: () -> Unit,
    onOpenSearch: () -> Unit,
    onSeriesClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryId by remember { mutableStateOf("ALL") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AlphaObsidian)
    ) {
        CatalogHeaderBar(
            title = "Series",
            subtitle = "Temporadas y episodios disponibles",
            onOpenSearch = onOpenSearch
        )

        when (catalogState) {
            is CatalogUiState.Loading -> CatalogLoadingView()
            is CatalogUiState.Error -> CatalogErrorView(catalogState.message, onRetry)
            is CatalogUiState.Success -> {
                val categories = remember(catalogState.catalog.seriesCategories) {
                    listOf(CategoryItem("ALL", "Todas")) + catalogState.catalog.seriesCategories
                }

                val filteredSeries = remember(selectedCategoryId, catalogState.catalog.series) {
                    if (selectedCategoryId == "ALL") {
                        catalogState.catalog.series
                    } else {
                        catalogState.catalog.series.filter { it.categoryId == selectedCategoryId }
                    }
                }

                CategoryFilterRow(
                    categories = categories,
                    selectedId = selectedCategoryId,
                    onSelect = { selectedCategoryId = it }
                )

                if (filteredSeries.isEmpty()) {
                    AlphaEmptyState(
                        icon = Icons.Filled.Tv,
                        title = "Sin series en esta categoría",
                        subtitle = "Prueba seleccionando otro género."
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 112.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredSeries, key = { it.id }) { series ->
                            MediaPosterCard(
                                title = series.title,
                                posterUrl = series.posterUrl,
                                rating = series.rating,
                                subtitle = series.categoryName,
                                onClick = { onSeriesClick(series.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTvScreen(
    catalogState: CatalogUiState,
    favorites: List<FavoritoConContenido>,
    epgPrograms: List<EpgProgram>,
    onRetry: () -> Unit,
    onOpenSearch: () -> Unit,
    onLoadEpg: (Int) -> Unit,
    onPlayChannel: (LiveChannelItem) -> Unit,
    onToggleFavorite: (LiveChannelItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryId by remember { mutableStateOf("ALL") }
    var selectedChannelForEpg by remember { mutableStateOf<LiveChannelItem?>(null) }

    val favoriteKeys = remember(favorites) {
        favorites.map { it.contenido.idContenido }.toSet()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AlphaObsidian)
    ) {
        CatalogHeaderBar(
            title = "TV en Vivo",
            subtitle = "Canales y transmisiones en directo",
            onOpenSearch = onOpenSearch
        )

        when (catalogState) {
            is CatalogUiState.Loading -> CatalogLoadingView()
            is CatalogUiState.Error -> CatalogErrorView(catalogState.message, onRetry)
            is CatalogUiState.Success -> {
                val categories = remember(catalogState.catalog.liveCategories) {
                    listOf(CategoryItem("ALL", "Todos")) + catalogState.catalog.liveCategories
                }

                val filteredChannels = remember(selectedCategoryId, catalogState.catalog.liveChannels) {
                    if (selectedCategoryId == "ALL") {
                        catalogState.catalog.liveChannels
                    } else {
                        catalogState.catalog.liveChannels.filter { it.categoryId == selectedCategoryId }
                    }
                }

                CategoryFilterRow(
                    categories = categories,
                    selectedId = selectedCategoryId,
                    onSelect = { selectedCategoryId = it }
                )

                if (filteredChannels.isEmpty()) {
                    AlphaEmptyState(
                        icon = Icons.Filled.LiveTv,
                        title = "No hay canales disponibles",
                        subtitle = "Selecciona otra categoría de televisión en vivo."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredChannels, key = { it.id }) { channel ->
                            val isFav = favoriteKeys.contains(
                                AlphaRepository.contentKey(ContentType.LIVE, channel.id)
                            )
                            LiveChannelRowCard(
                                channel = channel,
                                isFavorite = isFav,
                                onSelectChannel = {
                                    selectedChannelForEpg = channel
                                    onLoadEpg(channel.id)
                                },
                                onPlayDirect = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel) }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedChannelForEpg?.let { channel ->
        ModalBottomSheet(
            onDismissRequest = { selectedChannelForEpg = null },
            containerColor = AlphaSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "#${channel.num} • ${channel.name}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AlphaTextPrimary
                )
                Text(
                    text = channel.categoryName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlphaLiveCyan
                )

                Button(
                    onClick = {
                        selectedChannelForEpg = null
                        onPlayChannel(channel)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlphaCrimsonBright,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sintonizar en vivo", fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "Programación (EPG)",
                    style = MaterialTheme.typography.titleMedium,
                    color = AlphaTextPrimary
                )

                if (epgPrograms.isEmpty()) {
                    Text(
                        text = "Guía de programación no disponible para este canal en este momento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlphaTextSecondary
                    )
                } else {
                    epgPrograms.take(4).forEach { program ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AlphaSurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = AlphaLiveCyan,
                                        modifier = Modifier.height(14.dp)
                                    )
                                    Text(
                                        text = "${program.startTime} - ${program.endTime}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlphaLiveCyan
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = program.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AlphaTextPrimary
                                )
                                if (program.description.isNotBlank()) {
                                    Text(
                                        text = program.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AlphaTextSecondary,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CatalogHeaderBar(
    title: String,
    subtitle: String,
    onOpenSearch: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = AlphaTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AlphaTextSecondary
            )
        }
        IconButton(onClick = onOpenSearch) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Buscar",
                tint = AlphaTextPrimary
            )
        }
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<CategoryItem>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it.id }) { cat ->
            val selected = cat.id == selectedId
            FilterChip(
                selected = selected,
                onClick = { onSelect(cat.id) },
                label = {
                    Text(
                        text = cat.name,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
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
