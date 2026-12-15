package com.example.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.Wallpaper
import com.example.data.WallpaperRepository
import com.example.ui.ai.AiWallpaperViewModel
import com.example.ui.screens.AiGeneratorScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen

@Composable
fun NavGraph(
    repository: WallpaperRepository,
    aiViewModel: AiWallpaperViewModel
) {
    val navController = rememberNavController()
    val wallpapers by repository.wallpapers.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == "home" || currentRoute == "favorites"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = { navController.navigate("home") { popUpTo("home") { inclusive = true } } },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Explore") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "favorites",
                        onClick = { navController.navigate("favorites") { popUpTo("home") } },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                        label = { Text("Favorites") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    wallpapers = wallpapers,
                    onWallpaperClick = { wallpaper ->
                        navController.navigate("detail/${wallpaper.id}")
                    },
                    onFavoriteClick = { id ->
                        repository.toggleFavorite(id)
                    },
                    onNavigateToAi = {
                        navController.navigate("ai_generator")
                    }
                )
            }
            composable("favorites") {
                FavoritesScreen(
                    wallpapers = wallpapers,
                    onWallpaperClick = { wallpaper ->
                        navController.navigate("detail/${wallpaper.id}")
                    },
                    onFavoriteClick = { id ->
                        repository.toggleFavorite(id)
                    }
                )
            }
            composable("ai_generator") {
                AiGeneratorScreen(
                    viewModel = aiViewModel,
                    onBackClick = { navController.popBackStack() },
                    onWallpaperCreated = { newWallpaper ->
                        repository.addWallpaper(newWallpaper)
                    },
                    onViewWallpaper = { wallpaper ->
                        navController.navigate("detail/${wallpaper.id}") {
                            popUpTo("home")
                        }
                    }
                )
            }
            composable(
                route = "detail/{wallpaperId}",
                arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType })
            ) { backStackEntry ->
                val wallpaperId = backStackEntry.arguments?.getString("wallpaperId")
                val wallpaper = wallpapers.find { it.id == wallpaperId } ?: wallpapers.first()
                DetailScreen(
                    wallpaper = wallpaper,
                    onBackClick = { navController.popBackStack() },
                    onFavoriteClick = { id ->
                        repository.toggleFavorite(id)
                    }
                )
            }
        }
    }
}
