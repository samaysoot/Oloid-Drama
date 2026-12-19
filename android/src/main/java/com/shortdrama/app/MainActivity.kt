package com.shortdrama.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shortdrama.app.ui.components.BottomTab
import com.shortdrama.app.ui.components.ShortDramaBottomBar
import com.shortdrama.app.ui.screens.ClipsScreen
import com.shortdrama.app.ui.screens.DownloadsScreen
import com.shortdrama.app.ui.screens.HomeScreen
import com.shortdrama.app.ui.screens.SearchScreen
import com.shortdrama.app.ui.screens.YouScreen
import com.shortdrama.app.ui.theme.BrandPrimary
import com.shortdrama.app.ui.theme.BrandPrimaryContainer
import com.shortdrama.app.ui.theme.SearchActiveLabel
import com.shortdrama.app.ui.theme.SearchActivePill
import com.shortdrama.app.ui.theme.SearchSurfaceColor
import com.shortdrama.app.ui.theme.ShortDramaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ShortDramaTheme {
                ShortDramaApp()
            }
        }
    }
}

@Composable
fun ShortDramaApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val onSearchScreen = currentRoute == "search"
    val showBottomBar = onSearchScreen || currentRoute in BottomTab.entries.map { it.route }
    val activeTabRoute = if (onSearchScreen) BottomTab.Home.route else currentRoute

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = if (onSearchScreen) SearchSurfaceColor else MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                ShortDramaBottomBar(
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
                    activeContainerColor = if (onSearchScreen) SearchActivePill else BrandPrimaryContainer,
                    activeContentColor = if (onSearchScreen) SearchActiveLabel else BrandPrimary,
                    activeLabelColor = if (onSearchScreen) SearchActiveLabel else BrandPrimary,
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("home") {
                HomeScreen(onSearchClick = { navController.navigate("search") })
            }
            composable("clips") {
                ClipsScreen()
            }
            composable("downloads") {
                DownloadsScreen()
            }
            composable("you") {
                YouScreen()
            }
            composable("search") {
                SearchScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
