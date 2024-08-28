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
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.onat.plailist.Screen.HOME
import com.onat.plailist.Screen.ONBOARDING
import com.onat.plailist.Screen.PLAYER
import com.onat.plailist.Screen.PLAYLIST
import com.onat.plailist.screen.HomeScreen
import com.onat.plailist.screen.OnboardingScreen
import com.onat.plailist.screen.PlayerScreen
import com.onat.plailist.screen.PlaylistScreen
import com.onat.plailist.viewmodels.HomeViewModel
import com.onat.plailist.viewmodels.PlaylistViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

enum class Screen {
    HOME,
    PLAYLIST,
    PLAYER,
    ONBOARDING;

    fun goto(id: String = ""): String = when(this) {
        PLAYLIST -> "playlist/$id"
        else -> name
    }
}
sealed class NavigationItem(val route: Screen) {
    data object Home : NavigationItem(HOME)
    data object Playlist : NavigationItem(PLAYLIST)
    data object Player: NavigationItem(PLAYER)
    data object Onboarding: NavigationItem(ONBOARDING)

    fun navArguments(): List<NamedNavArgument> {
        val args = mutableListOf<NamedNavArgument>()
        when(route) {
            PLAYLIST -> args.add(navArgument("promptId") {
                type = NavType.StringType
            })
            else -> {}
        }
        return  args
    }

    val routeName: String
        get() = when (route) {
            HOME -> "home"
            PLAYLIST -> "playlist/{promptId}"
            PLAYER -> "player"
            ONBOARDING -> "onboarding"
        }

}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: String = NavigationItem.Home.routeName
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavigationItem.Onboarding.routeName) {
            OnboardingScreen(navController)
        }
        composable(NavigationItem.Home.routeName) {
            val viewModel: HomeViewModel = koinViewModel()
            HomeScreen(navController, viewModel)
        }
        composable(NavigationItem.Playlist.routeName, arguments = NavigationItem.Playlist.navArguments()) { backStackEntry ->
            val viewModel: PlaylistViewModel = koinViewModel()
            PlaylistScreen(navController, viewModel,promptId = backStackEntry.arguments?.getString("promptId"))
        }
        composable(NavigationItem.Player.routeName) {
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