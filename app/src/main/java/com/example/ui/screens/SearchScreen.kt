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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoritoConContenido
import com.example.data.model.ContentType
import com.example.data.model.LiveChannelItem
import com.example.data.repository.AlphaRepository
import com.example.ui.components.AlphaEmptyState
import com.example.ui.components.CatalogLoadingView
import com.example.ui.components.LiveChannelRowCard
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaOutline
import com.example.ui.theme.AlphaSurfaceElevated
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary
import com.example.ui.viewmodel.CatalogUiState

private enum class SearchFilter(val label: String) {
    ALL("Todo"),
    MOVIES("Películas"),
    SERIES("Series"),
    LIVE("TV en Vivo")
}

@Composable
fun SearchScreen(
    catalogState: CatalogUiState,
    favorites: List<FavoritoConContenido>,
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onSeriesClick: (Int) -> Unit,
    onPlayChannel: (LiveChannelItem) -> Unit,
    onToggleChannelFavorite: (LiveChannelItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SearchFilter.ALL) }
    val favoriteKeys = remember(favorites) {
        favorites.map { it.contenido.idContenido }.toSet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlphaObsidian)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("search_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = AlphaTextPrimary
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar por título o categoría...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AlphaCrimsonBright,
                    unfocusedBorderColor = AlphaOutline,
                    focusedTextColor = AlphaTextPrimary,
                    unfocusedTextColor = AlphaTextPrimary,
                    focusedContainerColor = AlphaSurfaceElevated,
                    unfocusedContainerColor = AlphaSurfaceElevated
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_input")
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SearchFilter.entries) { item ->
                FilterChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = { Text(item.label) },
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

        when (catalogState) {
            is CatalogUiState.Loading -> CatalogLoadingView()
            is CatalogUiState.Error -> AlphaEmptyState(
                icon = Icons.Filled.Search,
                title = "Catálogo no disponible",
                subtitle = catalogState.message
            )
            is CatalogUiState.Success -> {
                val q = query.trim().lowercase()
                val catalog = catalogState.catalog

                val matchedMovies = remember(q, filter, catalog.movies) {
                    if (filter == SearchFilter.ALL || filter == SearchFilter.MOVIES) {
                        catalog.movies.filter {
                            q.isEmpty() ||
                                it.title.lowercase().contains(q) ||
                                it.categoryName.lowercase().contains(q)
                        }.take(30)
                    } else emptyList()
                }

                val matchedSeries = remember(q, filter, catalog.series) {
                    if (filter == SearchFilter.ALL || filter == SearchFilter.SERIES) {
                        catalog.series.filter {
                            q.isEmpty() ||
                                it.title.lowercase().contains(q) ||
                                it.categoryName.lowercase().contains(q) ||
                                it.genre.lowercase().contains(q)
                        }.take(30)
                    } else emptyList()
                }

                val matchedChannels = remember(q, filter, catalog.liveChannels) {
                    if (filter == SearchFilter.ALL || filter == SearchFilter.LIVE) {
                        catalog.liveChannels.filter {
                            q.isEmpty() ||
                                it.name.lowercase().contains(q) ||
                                it.categoryName.lowercase().contains(q)
                        }.take(30)
                    } else emptyList()
                }

                if (matchedMovies.isEmpty() && matchedSeries.isEmpty() && matchedChannels.isEmpty()) {
                    AlphaEmptyState(
                        icon = Icons.Filled.Search,
                        title = "Sin resultados para \"$query\"",
                        subtitle = "Intenta con otro nombre, género o categoría."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (matchedMovies.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Películas (${matchedMovies.size})")
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(matchedMovies, key = { it.id }) { movie ->
                                        MediaPosterCard(
                                            title = movie.title,
                                            posterUrl = movie.posterUrl,
                                            rating = movie.rating,
                                            subtitle = movie.categoryName,
                                            onClick = { onMovieClick(movie.id) },
                                            modifier = Modifier.width(124.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (matchedSeries.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Series (${matchedSeries.size})")
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(matchedSeries, key = { it.id }) { series ->
                                        MediaPosterCard(
                                            title = series.title,
                                            posterUrl = series.posterUrl,
                                            rating = series.rating,
                                            subtitle = series.categoryName,
                                            onClick = { onSeriesClick(series.id) },
                                            modifier = Modifier.width(124.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (matchedChannels.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Canales en vivo (${matchedChannels.size})")
                            }
                            items(matchedChannels, key = { it.id }) { channel ->
                                val isFav = favoriteKeys.contains(
                                    AlphaRepository.contentKey(ContentType.LIVE, channel.id)
                                )
                                LiveChannelRowCard(
                                    channel = channel,
                                    isFavorite = isFav,
                                    onSelectChannel = { onPlayChannel(channel) },
                                    onPlayDirect = { onPlayChannel(channel) },
                                    onToggleFavorite = { onToggleChannelFavorite(channel) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
