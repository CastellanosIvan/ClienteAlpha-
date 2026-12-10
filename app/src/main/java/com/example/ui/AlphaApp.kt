package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ContenidoEntity
import com.example.data.local.HistorialConContenido
import com.example.data.model.ContentType
import com.example.data.model.LiveChannelItem
import com.example.data.model.MovieItem
import com.example.data.model.PlaybackRequest
import com.example.data.remote.XtreamConfig
import com.example.data.repository.AlphaRepository
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SeriesDetailScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.AlphaCrimsonBright
import com.example.ui.theme.AlphaCrimsonContainer
import com.example.ui.theme.AlphaObsidian
import com.example.ui.theme.AlphaSurface
import com.example.ui.theme.AlphaTextPrimary
import com.example.ui.theme.AlphaTextSecondary
import com.example.ui.viewmodel.AlphaViewModel
import com.example.ui.viewmodel.UserSessionState

object AlphaRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val MOVIES = "movies"
    const val SERIES = "series"
    const val LIVE = "live"
    const val MY_LIST = "my_list"
    const val SEARCH = "search"
    const val PROFILE = "profile"
    const val MOVIE_DETAIL = "movie_detail/{movieId}"
    const val SERIES_DETAIL = "series_detail/{seriesId}"
    const val PLAYER = "player"

    fun movieDetail(movieId: Int) = "movie_detail/$movieId"
    fun seriesDetail(seriesId: Int) = "series_detail/$seriesId"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelTabs = listOf(
    TopLevelTab(AlphaRoutes.HOME, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelTab(AlphaRoutes.MOVIES, "Películas", Icons.Filled.Movie, Icons.Outlined.Movie),
    TopLevelTab(AlphaRoutes.SERIES, "Series", Icons.Filled.Tv, Icons.Outlined.Tv),
    TopLevelTab(AlphaRoutes.LIVE, "TV en Vivo", Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    TopLevelTab(AlphaRoutes.MY_LIST, "Mi Lista", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder)
)

@Composable
fun AlphaApp(viewModel: AlphaViewModel) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()

    when (val session = sessionState) {
        is UserSessionState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AlphaObsidian),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AlphaCrimsonBright)
            }
        }

        is UserSessionState.LoggedOut -> {
            val authNav = rememberNavController()
            NavHost(
                navController = authNav,
                startDestination = AlphaRoutes.LOGIN
            ) {
                composable(AlphaRoutes.LOGIN) {
                    LoginScreen(
                        onLoginClick = { usuario -> viewModel.loginOpenAccess(usuario) },
                        onNavigateToRegister = { authNav.navigate(AlphaRoutes.REGISTER) }
                    )
                }
                composable(AlphaRoutes.REGISTER) {
                    RegisterScreen(
                        onRegisterClick = { nombre, correo, codigo ->
                            viewModel.registerWithUniqueCode(nombre, correo, codigo)
                        },
                        onBackToLogin = { authNav.popBackStack() }
                    )
                }
            }
        }

        is UserSessionState.LoggedIn -> {
            AlphaMainScaffold(
                viewModel = viewModel,
                currentUser = session.user
            )
        }
    }
}

@Composable
private fun AlphaMainScaffold(
    viewModel: AlphaViewModel,
    currentUser: com.example.data.local.UsuarioLocalEntity
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val watchLater by viewModel.watchLater.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val epgPrograms by viewModel.channelEpg.collectAsStateWithLifecycle()
    val activePlayback by viewModel.activePlayback.collectAsStateWithLifecycle()

    val showNavigationChrome = currentRoute in topLevelTabs.map { it.route }

    val navigateToTopTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateBack: () -> Unit = {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

    val startPlayback: (PlaybackRequest) -> Unit = { req ->
        viewModel.preparePlayback(req) {
            navController.navigate(AlphaRoutes.PLAYER)
        }
    }

    val playMovie: (MovieItem) -> Unit = { movie ->
        startPlayback(
            PlaybackRequest(
                contentId = AlphaRepository.contentKey(ContentType.MOVIE, movie.id),
                contentType = ContentType.MOVIE,
                title = movie.title,
                subtitle = movie.categoryName,
                posterUrl = movie.posterUrl,
                streamUrl = movie.streamUrl
            )
        )
    }

    val playChannel: (LiveChannelItem) -> Unit = { channel ->
        startPlayback(
            PlaybackRequest(
                contentId = AlphaRepository.contentKey(ContentType.LIVE, channel.id),
                contentType = ContentType.LIVE,
                title = channel.name,
                subtitle = "Canal #${channel.num} • ${channel.categoryName}",
                posterUrl = channel.logoUrl,
                streamUrl = channel.streamUrl,
                fallbackUrl = channel.fallbackTsUrl,
                fallbackUrls = listOf(XtreamConfig.buildLiveRawUrl(channel.id))
            )
        )
    }

    val resumeFromHistory: (HistorialConContenido) -> Unit = { item ->
        val c = item.contenido
        val h = item.historial
        val type = ContentType.fromDb(c.tipo)
        if (type == ContentType.LIVE) {
            startPlayback(
                PlaybackRequest(
                    contentId = c.idContenido,
                    contentType = type,
                    title = c.titulo,
                    subtitle = c.genero,
                    posterUrl = c.miniatura,
                    streamUrl = h.streamUrl.ifBlank { c.streamUrl.ifBlank { XtreamConfig.buildLiveHlsUrl(c.idReferencia) } },
                    fallbackUrl = XtreamConfig.buildLiveTsUrl(c.idReferencia),
                    fallbackUrls = listOf(XtreamConfig.buildLiveRawUrl(c.idReferencia))
                )
            )
        } else {
            startPlayback(
                PlaybackRequest(
                    contentId = c.idContenido,
                    contentType = type,
                    title = c.titulo,
                    subtitle = h.episodeTitle ?: c.genero,
                    posterUrl = c.miniatura,
                    streamUrl = h.streamUrl.ifBlank { c.streamUrl },
                    episodeId = h.episodeId,
                    seasonNum = h.seasonNumber,
                    episodeNum = h.episodeNumber,
                    startPositionMs = h.progresoMs
                )
            )
        }
    }

    val openSavedContent: (ContenidoEntity) -> Unit = { c ->
        when (ContentType.fromDb(c.tipo)) {
            ContentType.MOVIE -> navController.navigate(AlphaRoutes.movieDetail(c.idReferencia))
            ContentType.SERIES -> navController.navigate(AlphaRoutes.seriesDetail(c.idReferencia))
            ContentType.LIVE -> {
                startPlayback(
                    PlaybackRequest(
                        contentId = c.idContenido,
                        contentType = ContentType.LIVE,
                        title = c.titulo,
                        subtitle = c.genero,
                        posterUrl = c.miniatura,
                        streamUrl = c.streamUrl.ifBlank { XtreamConfig.buildLiveHlsUrl(c.idReferencia) },
                        fallbackUrl = XtreamConfig.buildLiveTsUrl(c.idReferencia),
                        fallbackUrls = listOf(XtreamConfig.buildLiveRawUrl(c.idReferencia))
                    )
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = AlphaObsidian,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showNavigationChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = AlphaSurface,
                        contentColor = AlphaTextPrimary
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = AlphaTextPrimary,
                                    indicatorColor = AlphaCrimsonBright,
                                    unselectedIconColor = AlphaTextSecondary,
                                    unselectedTextColor = AlphaTextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigationChrome && useNavRail) {
                    NavigationRail(
                        containerColor = AlphaSurface,
                        contentColor = AlphaTextPrimary
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = AlphaTextPrimary,
                                    indicatorColor = AlphaCrimsonContainer,
                                    unselectedIconColor = AlphaTextSecondary,
                                    unselectedTextColor = AlphaTextSecondary
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AlphaRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AlphaRoutes.HOME) {
                        HomeScreen(
                            catalogState = catalogState,
                            history = history,
                            onRetry = { viewModel.refreshCatalog(force = true) },
                            onOpenSearch = { navController.navigate(AlphaRoutes.SEARCH) },
                            onOpenProfile = { navController.navigate(AlphaRoutes.PROFILE) },
                            onNavigateMovies = { navigateToTopTab(AlphaRoutes.MOVIES) },
                            onNavigateSeries = { navigateToTopTab(AlphaRoutes.SERIES) },
                            onNavigateLive = { navigateToTopTab(AlphaRoutes.LIVE) },
                            onNavigateMyList = { navigateToTopTab(AlphaRoutes.MY_LIST) },
                            onMovieClick = { id -> navController.navigate(AlphaRoutes.movieDetail(id)) },
                            onSeriesClick = { id -> navController.navigate(AlphaRoutes.seriesDetail(id)) },
                            onPlayMovie = playMovie,
                            onPlayChannel = playChannel,
                            onResumeHistory = resumeFromHistory
                        )
                    }

                    composable(AlphaRoutes.MOVIES) {
                        MoviesScreen(
                            catalogState = catalogState,
                            onRetry = { viewModel.refreshCatalog(force = true) },
                            onOpenSearch = { navController.navigate(AlphaRoutes.SEARCH) },
                            onMovieClick = { id -> navController.navigate(AlphaRoutes.movieDetail(id)) }
                        )
                    }

                    composable(AlphaRoutes.SERIES) {
                        SeriesScreen(
                            catalogState = catalogState,
                            onRetry = { viewModel.refreshCatalog(force = true) },
                            onOpenSearch = { navController.navigate(AlphaRoutes.SEARCH) },
                            onSeriesClick = { id -> navController.navigate(AlphaRoutes.seriesDetail(id)) }
                        )
                    }

                    composable(AlphaRoutes.LIVE) {
                        LiveTvScreen(
                            catalogState = catalogState,
                            favorites = favorites,
                            epgPrograms = epgPrograms,
                            onRetry = { viewModel.refreshCatalog(force = true) },
                            onOpenSearch = { navController.navigate(AlphaRoutes.SEARCH) },
                            onLoadEpg = { channelId -> viewModel.loadChannelEpg(channelId) },
                            onPlayChannel = playChannel,
                            onToggleFavorite = { channel -> viewModel.toggleChannelFavorite(channel) }
                        )
                    }

                    composable(AlphaRoutes.MY_LIST) {
                        MyListScreen(
                            favorites = favorites,
                            watchLater = watchLater,
                            onContentClick = openSavedContent,
                            onRemoveFavorite = { viewModel.removeFavorite(it) },
                            onRemoveWatchLater = { viewModel.removeWatchLater(it) }
                        )
                    }

                    composable(AlphaRoutes.SEARCH) {
                        SearchScreen(
                            catalogState = catalogState,
                            favorites = favorites,
                            onBack = navigateBack,
                            onMovieClick = { id -> navController.navigate(AlphaRoutes.movieDetail(id)) },
                            onSeriesClick = { id -> navController.navigate(AlphaRoutes.seriesDetail(id)) },
                            onPlayChannel = playChannel,
                            onToggleChannelFavorite = { viewModel.toggleChannelFavorite(it) }
                        )
                    }

                    composable(AlphaRoutes.PROFILE) {
                        ProfileScreen(
                            user = currentUser,
                            preferences = preferences,
                            history = history,
                            onBack = navigateBack,
                            onUpdatePreferences = { q, lang, subs ->
                                viewModel.updatePreferences(q, lang, subs)
                            },
                            onResumeHistory = resumeFromHistory,
                            onClearHistory = { viewModel.clearHistory() },
                            onLogout = { viewModel.logout() }
                        )
                    }

                    composable(
                        route = AlphaRoutes.MOVIE_DETAIL,
                        arguments = listOf(navArgument("movieId") { type = NavType.IntType })
                    ) { entry ->
                        val movieId = entry.arguments?.getInt("movieId") ?: 0
                        MovieDetailScreen(
                            movieId = movieId,
                            viewModel = viewModel,
                            onBack = navigateBack,
                            onPlayMovie = startPlayback
                        )
                    }

                    composable(
                        route = AlphaRoutes.SERIES_DETAIL,
                        arguments = listOf(navArgument("seriesId") { type = NavType.IntType })
                    ) { entry ->
                        val seriesId = entry.arguments?.getInt("seriesId") ?: 0
                        SeriesDetailScreen(
                            seriesId = seriesId,
                            viewModel = viewModel,
                            onBack = navigateBack,
                            onPlayEpisode = startPlayback
                        )
                    }

                    composable(AlphaRoutes.PLAYER) {
                        val req = activePlayback
                        if (req != null) {
                            VideoPlayerScreen(
                                playbackRequest = req,
                                onSaveProgress = { pos, dur ->
                                    viewModel.savePlaybackProgress(req, pos, dur)
                                },
                                onBack = navigateBack
                            )
                        }
                    }
                }
            }
        }
    }
}
