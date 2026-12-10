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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HistorialConContenido
import com.example.data.local.PreferenciaEntity
import com.example.data.local.UsuarioLocalEntity
import com.example.ui.components.AlphaAsyncPoster
import com.example.ui.components.AlphaEmptyState
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaGold
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaOutline
import com.example.ui.theme.AlphaSurface
import com.example.ui.theme.AlphaSurfaceElevated
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary

@Composable
fun ProfileScreen(
    user: UsuarioLocalEntity?,
    preferences: PreferenciaEntity,
    history: List<HistorialConContenido>,
    onBack: () -> Unit,
    onUpdatePreferences: (calidad: String, idioma: String, subtitulos: Boolean) -> Unit,
    onResumeHistory: (HistorialConContenido) -> Unit,
    onClearHistory: () -> Unit,
    onLogout: () -> Unit
) {
    val qualityOptions = listOf("Auto", "1080p", "720p", "480p")
    val languageOptions = listOf("Español", "Inglés", "Original")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlphaObsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("profile_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = AlphaTextPrimary
                )
            }
            Text(
                text = "Perfil y Preferencias",
                style = MaterialTheme.typography.headlineMedium,
                color = AlphaTextPrimary
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Tarjeta de usuario local
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AlphaSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AlphaOutline, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(AlphaCrimsonBright.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = AlphaCrimsonBright,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.nombre ?: "Usuario Alpha+",
                                style = MaterialTheme.typography.titleLarge,
                                color = AlphaTextPrimary
                            )
                            Text(
                                text = user?.correo ?: "usuario@alphaplus.mx",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AlphaTextSecondary
                            )
                            if (!user?.codigoUnico.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Código: ${user?.codigoUnico}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AlphaGold
                                )
                            }
                        }
                    }
                }
            }

            // Preferencias de reproducción (Room)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AlphaSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AlphaOutline, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Preferencias de reproducción",
                            style = MaterialTheme.typography.titleLarge,
                            color = AlphaTextPrimary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Calidad de video",
                                style = MaterialTheme.typography.labelLarge,
                                color = AlphaTextSecondary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(qualityOptions) { quality ->
                                    FilterChip(
                                        selected = preferences.calidadVideo == quality,
                                        onClick = {
                                            onUpdatePreferences(
                                                quality,
                                                preferences.idioma,
                                                preferences.subtitulos
                                            )
                                        },
                                        label = { Text(quality) },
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

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Idioma preferido",
                                style = MaterialTheme.typography.labelLarge,
                                color = AlphaTextSecondary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(languageOptions) { lang ->
                                    FilterChip(
                                        selected = preferences.idioma == lang,
                                        onClick = {
                                            onUpdatePreferences(
                                                preferences.calidadVideo,
                                                lang,
                                                preferences.subtitulos
                                            )
                                        },
                                        label = { Text(lang) },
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Subtítulos automáticos",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AlphaTextPrimary
                                )
                                Text(
                                    text = "Activar subtítulos si están disponibles",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AlphaTextSecondary
                                )
                            }
                            Switch(
                                checked = preferences.subtitulos,
                                onCheckedChange = { checked ->
                                    onUpdatePreferences(
                                        preferences.calidadVideo,
                                        preferences.idioma,
                                        checked
                                    )
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AlphaCrimsonBright
                                )
                            )
                        }
                    }
                }
            }

            // Historial de reproducción (HU-08)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historial de reproducción",
                        style = MaterialTheme.typography.titleLarge,
                        color = AlphaTextPrimary
                    )
                    if (history.isNotEmpty()) {
                        TextButton(onClick = onClearHistory) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = null,
                                tint = AlphaCrimsonBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpiar", color = AlphaCrimsonBright)
                        }
                    }
                }
            }

            if (history.isEmpty()) {
                item {
                    AlphaEmptyState(
                        icon = Icons.Filled.History,
                        title = "Sin historial aún",
                        subtitle = "Las películas, series y canales que reproduzcas aparecerán aquí."
                    )
                }
            } else {
                items(history, key = { it.historial.idHistorial }) { item ->
                    val prog = item.historial.progresoMs
                    val dur = item.historial.duracionTotalMs
                    val fraction = if (dur > 0L) (prog.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AlphaSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AlphaOutline, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onResumeHistory(item) }
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AlphaAsyncPoster(
                                    imageUrl = item.contenido.miniatura,
                                    contentDescription = item.contenido.titulo,
                                    modifier = Modifier
                                        .size(width = 64.dp, height = 46.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.contenido.titulo,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AlphaTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = item.historial.episodeTitle ?: item.contenido.tipo.replaceFirstChar { it.uppercase() }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AlphaTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Reanudar",
                                    tint = AlphaCrimsonBright
                                )
                            }
                            if (fraction > 0.02f) {
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    color = AlphaCrimsonBright,
                                    trackColor = AlphaSurfaceElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Cerrar sesión
            item {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlphaCrimsonBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
