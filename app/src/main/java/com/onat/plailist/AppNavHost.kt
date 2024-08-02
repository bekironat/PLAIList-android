package com.onat.plailist


import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.onat.plailist.screen.HomeScreen
import com.onat.plailist.screen.OnboardingScreen
import com.onat.plailist.screen.PlayerScreen
import com.onat.plailist.screen.PlaylistScreen

enum class Screen {
    HOME,
    PLAYLIST,
    PLAYER,
    ONBOARDING,
}
sealed class NavigationItem(val route: String) {
    object Home : NavigationItem(Screen.HOME.name)
    object Playlist : NavigationItem(Screen.PLAYLIST.name)
    object Player: NavigationItem(Screen.PLAYER.name)
    object Onboarding: NavigationItem(Screen.ONBOARDING.name)
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: String = NavigationItem.Home.route
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavigationItem.Onboarding.route) {
            OnboardingScreen(navController)
        }
        composable(NavigationItem.Home.route) {
            HomeScreen(navController)
        }
        composable(NavigationItem.Playlist.route) {
            PlaylistScreen(navController)
        }
        composable(NavigationItem.Player.route) {
            PlayerScreen(navController)
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TopBar(scrollBehavior: TopAppBarScrollBehavior, title: String = "PLAIList") {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        scrollBehavior = scrollBehavior
    )
}