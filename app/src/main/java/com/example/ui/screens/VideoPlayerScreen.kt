package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.model.ContentType
import com.example.data.model.PlaybackRequest
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaLiveCyan
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaSurface
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary
import kotlinx.coroutines.delay
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    playbackRequest: PlaybackRequest,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var isFullscreen by remember { mutableStateOf(false) }

    val candidateUrls = remember(playbackRequest) {
        buildList {
            add(playbackRequest.streamUrl)
            playbackRequest.fallbackUrl?.takeIf { it.isNotBlank() }?.let { add(it) }
            addAll(playbackRequest.fallbackUrls.filter { it.isNotBlank() })
        }.distinct()
    }

    var candidateIndex by remember(playbackRequest) { mutableIntStateOf(0) }
    var retryCounter by remember(playbackRequest) { mutableIntStateOf(0) }
    var errorMessage by remember(playbackRequest) { mutableStateOf<String?>(null) }
    val currentUrl = candidateUrls.getOrElse(candidateIndex) { playbackRequest.streamUrl }

    val exoPlayer = remember(playbackRequest) {
        val cookieStore = ConcurrentHashMap<String, List<Cookie>>()
        val sessionCookieJar = object : CookieJar {
            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                if (cookies.isNotEmpty()) {
                    cookieStore[url.host] = cookies
                }
            }

            override fun loadForRequest(url: HttpUrl): List<Cookie> {
                return cookieStore[url.host].orEmpty()
            }
        }

        val streamOkHttpClient = OkHttpClient.Builder()
            .cookieJar(sessionCookieJar)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val httpDataSourceFactory = OkHttpDataSource.Factory(streamOkHttpClient)
            .setUserAgent(
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            )

        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(context).setDataSourceFactory(dataSourceFactory)
            )
            .build()
            .apply {
                playWhenReady = true
            }
    }

    LaunchedEffect(currentUrl, retryCounter) {
        errorMessage = null
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        val mediaItem = MediaItem.fromUri(currentUrl)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        if (playbackRequest.startPositionMs > 0L && playbackRequest.contentType != ContentType.LIVE) {
            exoPlayer.seekTo(playbackRequest.startPositionMs)
        }
        exoPlayer.play()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                if (candidateIndex + 1 < candidateUrls.size) {
                    candidateIndex += 1
                } else {
                    errorMessage = "No se pudo reproducir el flujo multimedia (${error.errorCodeName})."
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            if (playbackRequest.contentType != ContentType.LIVE) {
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                if (pos > 0L) {
                    onSaveProgress(pos, dur)
                }
            } else {
                onSaveProgress(0L, 0L)
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Guardar progreso periódicamente cada 5 segundos
    LaunchedEffect(exoPlayer, playbackRequest) {
        while (true) {
            delay(5000L)
            if (exoPlayer.isPlaying && playbackRequest.contentType != ContentType.LIVE) {
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                if (pos > 0L) {
                    onSaveProgress(pos, dur)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AlphaObsidian)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AlphaSurface)
                    .testTag("player_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Salir del reproductor",
                    tint = AlphaTextPrimary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playbackRequest.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = AlphaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (playbackRequest.subtitle.isNotBlank()) {
                    Text(
                        text = playbackRequest.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (playbackRequest.contentType == ContentType.LIVE) AlphaLiveCyan else AlphaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = {
                    isFullscreen = !isFullscreen
                    activity?.requestedOrientation = if (isFullscreen) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AlphaSurface)
                    .testTag("player_fullscreen_button")
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                    contentDescription = "Alternar pantalla completa",
                    tint = AlphaTextPrimary
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { playerView ->
                    if (playerView.player !== exoPlayer) {
                        playerView.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            errorMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AlphaSurface.copy(alpha = 0.94f),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Error de reproducción",
                            style = MaterialTheme.typography.titleLarge,
                            color = AlphaTextPrimary
                        )
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlphaTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                errorMessage = null
                                candidateIndex = 0
                                retryCounter += 1
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AlphaCrimsonBright)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}
