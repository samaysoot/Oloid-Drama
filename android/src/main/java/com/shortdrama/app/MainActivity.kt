package com.shortdrama.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shortdrama.app.data.SettingsViewModel
import com.shortdrama.app.ui.components.BottomTab
import com.shortdrama.app.ui.components.ShortDramaBottomBar
import com.shortdrama.app.ui.screens.ClipsScreen
import com.shortdrama.app.ui.screens.DramaDetailScreen
import com.shortdrama.app.ui.screens.DownloadsScreen
import com.shortdrama.app.ui.screens.HomeScreen
import com.shortdrama.app.ui.screens.PlayerScreen
import com.shortdrama.app.ui.screens.SearchScreen
import com.shortdrama.app.ui.screens.SettingsScreen
import com.shortdrama.app.ui.screens.WatchHistoryScreen
import com.shortdrama.app.ui.screens.YouScreen
import com.shortdrama.app.ui.theme.ExtraColorsProvider
import com.shortdrama.app.ui.theme.ShortDramaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            ShortDramaTheme(darkTheme = settingsState.darkMode) {
                ShortDramaApp(settingsViewModel = settingsViewModel)
            }
        }
    }
}

@Composable
fun ShortDramaApp(settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val onSearchScreen = currentRoute == "search"
    val onClipsScreen = currentRoute == "clips"
    val showBottomBar = onSearchScreen || currentRoute in BottomTab.entries.map { it.route }
    val activeTabRoute = if (onSearchScreen) BottomTab.Home.route else currentRoute
    val extraColors = ExtraColorsProvider.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = when {
            onSearchScreen -> extraColors.searchSurface
            onClipsScreen -> Color.Transparent
            else -> MaterialTheme.colorScheme.background
        },
        bottomBar = {
            if (showBottomBar) {
                ShortDramaBottomBar(
                    modifier = if (onClipsScreen) {
                        Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x99000000)),
                            ),
                        )
                    } else {
                        Modifier
                    },
                    overContent = onClipsScreen,
                    currentRoute = activeTabRoute,
                    onTabSelected = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    activeContainerColor = if (onSearchScreen) extraColors.searchActivePill else MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = if (onSearchScreen) extraColors.searchActiveLabel else MaterialTheme.colorScheme.primary,
                    activeLabelColor = if (onSearchScreen) extraColors.searchActiveLabel else MaterialTheme.colorScheme.primary,
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(
                top = innerPadding.calculateTopPadding(),
                bottom = if (onClipsScreen) 0.dp else innerPadding.calculateBottomPadding(),
            ),
        ) {
            composable("home") {
                HomeScreen(
                    onSearchClick = { navController.navigate("search") },
                    onDramaClick = { drama -> navController.navigate("drama/${drama.id}") },
                )
            }
            composable("clips") {
                ClipsScreen(
                    onDramaClick = { dramaId -> navController.navigate("drama/$dramaId") },
                )
            }
            composable("downloads") {
                DownloadsScreen()
            }
            composable("you") {
                YouScreen(
                    onWatchHistoryClick = { navController.navigate("history") },
                    onSettingsClick = { navController.navigate("settings") },
                )
            }
            composable("search") {
                SearchScreen(
                    onBack = { navController.popBackStack() },
                    onDramaClick = { drama -> navController.navigate("drama/${drama.id}") },
                )
            }
            composable(
                route = "drama/{dramaId}",
            ) { entry ->
                val dramaId = entry.arguments?.getString("dramaId").orEmpty()
                DramaDetailScreen(
                    dramaId = dramaId,
                    onBack = { navController.popBackStack() },
                    onPlayClick = { id, episode ->
                        navController.navigate("player/$id/${episode.id}")
                    },
                    onDownloadAllClick = { },
                    onEpisodeDownloadClick = { },
                )
            }
            composable(
                route = "player/{dramaId}/{episodeId}",
            ) { entry ->
                val dramaId = entry.arguments?.getString("dramaId").orEmpty()
                val episodeId = entry.arguments?.getString("episodeId").orEmpty()
                PlayerScreen(
                    dramaId = dramaId,
                    episodeId = episodeId,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("history") {
                WatchHistoryScreen(
                    onBack = { navController.popBackStack() },
                    onPlayClick = { dramaId, episodeId ->
                        navController.navigate("player/$dramaId/$episodeId")
                    },
                )
            }
            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    settingsViewModel = settingsViewModel,
                )
            }
        }
    }
}
