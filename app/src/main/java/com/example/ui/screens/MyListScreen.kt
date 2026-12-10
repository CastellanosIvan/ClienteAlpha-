package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ContenidoEntity
import com.example.data.local.FavoritoConContenido
import com.example.data.local.VerMasTardeConContenido
import com.example.data.model.ContentType
import com.example.ui.components.AlphaAsyncPoster
import com.example.ui.components.AlphaEmptyState
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaGold
import com.example.ui.theme.AlphaLiveCyan
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaOutline
import com.example.ui.theme.AlphaSurface
import com.example.ui.theme.AlphaSurfaceElevated
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary

@Composable
fun MyListScreen(
    favorites: List<FavoritoConContenido>,
    watchLater: List<VerMasTardeConContenido>,
    onContentClick: (ContenidoEntity) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onRemoveWatchLater: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AlphaObsidian)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Mi Lista",
                style = MaterialTheme.typography.headlineLarge,
                color = AlphaTextPrimary
            )
            Text(
                text = "Tus favoritos y contenidos guardados para después",
                style = MaterialTheme.typography.bodyMedium,
                color = AlphaTextSecondary
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AlphaObsidian,
            contentColor = AlphaTextPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = AlphaCrimsonBright
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Favoritos (${favorites.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Ver más tarde (${watchLater.size})") }
            )
        }

        if (selectedTab == 0) {
            if (favorites.isEmpty()) {
                AlphaEmptyState(
                    icon = Icons.Filled.Favorite,
                    title = "Tu lista de favoritos está vacía",
                    subtitle = "Marca películas, series o canales con el corazón para acceder a ellos rápido."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(favorites, key = { it.contenido.idContenido }) { item ->
                        SavedContentRow(
                            contenido = item.contenido,
                            onClick = { onContentClick(item.contenido) },
                            onRemove = { onRemoveFavorite(item.contenido.idContenido) }
                        )
                    }
                }
            }
        } else {
            if (watchLater.isEmpty()) {
                AlphaEmptyState(
                    icon = Icons.Filled.Bookmark,
                    title = "Sin pendientes en Ver más tarde",
                    subtitle = "Guarda películas o series desde su pantalla de detalles para verlas después."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(watchLater, key = { it.contenido.idContenido }) { item ->
                        SavedContentRow(
                            contenido = item.contenido,
                            onClick = { onContentClick(item.contenido) },
                            onRemove = { onRemoveWatchLater(item.contenido.idContenido) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedContentRow(
    contenido: ContenidoEntity,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val typeLabel = when (ContentType.fromDb(contenido.tipo)) {
        ContentType.MOVIE -> "Película"
        ContentType.SERIES -> "Serie"
        ContentType.LIVE -> "Canal en vivo"
    }
    val typeColor = when (ContentType.fromDb(contenido.tipo)) {
        ContentType.MOVIE -> AlphaCrimsonBright
        ContentType.SERIES -> AlphaGold
        ContentType.LIVE -> AlphaLiveCyan
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AlphaSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AlphaOutline, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AlphaAsyncPoster(
                imageUrl = contenido.miniatura,
                contentDescription = contenido.titulo,
                modifier = Modifier
                    .width(64.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AlphaSurfaceElevated)
            )

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = typeColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = typeColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = contenido.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    color = AlphaTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (contenido.genero.isNotBlank()) {
                    Text(
                        text = contenido.genero,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlphaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Quitar de la lista",
                    tint = AlphaTextSecondary
                )
            }
        }
    }
}
