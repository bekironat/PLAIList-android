package com.onat.plailist.ui

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.onat.plailist.ui.components.MiniPlayerBar
import com.onat.plailist.ui.components.PlayerBottomSheet
import com.onat.plailist.ui.components.YouTubePlayerManager
import com.onat.plailist.ui.screens.MixPreviewScreen
import com.onat.plailist.ui.screens.OnboardingDialog
import com.onat.plailist.ui.screens.PlaylistScreen
import com.onat.plailist.ui.screens.SavedMixesScreen
import com.onat.plailist.ui.screens.StudioMixerScreen
import com.onat.plailist.ui.theme.AccentCrimson
import com.onat.plailist.ui.theme.CardSurface
import com.onat.plailist.ui.theme.ObsidianBackground
import com.onat.plailist.viewmodel.StudioViewModel
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants

private object Routes {
    const val STUDIO = "studio"
    const val LIBRARY = "library"
    const val PREVIEW = "preview?fromSaved={fromSaved}"
    const val PLAYLIST = "playlist"

    fun previewRoute(fromSaved: Boolean) = "preview?fromSaved=$fromSaved"
}

@Composable
fun PlaiListRootScreen(viewModel: StudioViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()

    val criteria by viewModel.criteria.collectAsState()
    val selectedPresetId by viewModel.selectedPresetId.collectAsState()
    val generativeResult by viewModel.generativeResult.collectAsState()
    val playlist by viewModel.playlist.collectAsState()
    val selectedSong by viewModel.selectedSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val showMiniPlayer by viewModel.showMiniPlayer.collectAsState()
    val showPlayerSheet by viewModel.showPlayerSheet.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val matchingYouTube by viewModel.matchingYouTube.collectAsState()
    val savedMixes by viewModel.savedMixes.collectAsState()
    val showOnboarding by viewModel.showOnboarding.collectAsState()
    val alertMessage by viewModel.alertMessage.collectAsState()

    val context = LocalContext.current
    val playerManager = remember { YouTubePlayerManager(context) }

    DisposableEffect(playerManager) {
        playerManager.onIsPlayingChanged = { playing ->
            viewModel.setPlaying(playing)
        }
        playerManager.onTrackEnded = {
            viewModel.skipNextSong()
        }
        playerManager.onError = { error ->
            android.util.Log.e("PlaiListRootScreen", "YouTube player error: $error")
            if (error == PlayerConstants.PlayerError.VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER ||
                error == PlayerConstants.PlayerError.VIDEO_NOT_FOUND) {
                viewModel.skipNextSong()
            }
        }
        onDispose {
            playerManager.release()
        }
    }

    val currentVideoId = selectedSong?.youtubeVideo?.id.orEmpty()

    LaunchedEffect(currentVideoId) {
        if (currentVideoId.isNotBlank()) {
            playerManager.loadVideo(currentVideoId, isPlaying)
        }
    }

    LaunchedEffect(isPlaying) {
        if (currentVideoId.isNotBlank()) {
            if (isPlaying) {
                playerManager.play()
            } else {
                playerManager.pause()
            }
        }
    }

    LaunchedEffect(selectedSong) {
        if (selectedSong == null) {
            playerManager.stop()
        }
    }

    Scaffold(
        containerColor = ObsidianBackground,
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianBackground,
                contentColor = Color.White
            ) {
                val isStudioSelected = currentRoute == Routes.STUDIO ||
                    currentRoute.startsWith("preview") ||
                    currentRoute == Routes.PLAYLIST
                val isLibrarySelected = currentRoute == Routes.LIBRARY

                NavigationBarItem(
                    selected = isStudioSelected && !isLibrarySelected,
                    onClick = {
                        navController.navigate(Routes.STUDIO) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Studio"
                        )
                    },
                    label = { Text("Studio") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentCrimson,
                        selectedTextColor = AccentCrimson,
                        unselectedIconColor = Color.White.copy(alpha = 0.55f),
                        unselectedTextColor = Color.White.copy(alpha = 0.55f),
                        indicatorColor = AccentCrimson.copy(alpha = 0.14f)
                    )
                )

                NavigationBarItem(
                    selected = isLibrarySelected,
                    onClick = {
                        navController.navigate(Routes.LIBRARY) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = "Library"
                        )
                    },
                    label = { Text("Library") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentCrimson,
                        selectedTextColor = AccentCrimson,
                        unselectedIconColor = Color.White.copy(alpha = 0.55f),
                        unselectedTextColor = Color.White.copy(alpha = 0.55f),
                        indicatorColor = AccentCrimson.copy(alpha = 0.14f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.STUDIO
            ) {
                composable(Routes.STUDIO) {
                    StudioMixerScreen(
                        criteria = criteria,
                        selectedPresetId = selectedPresetId,
                        loading = loading,
                        showMiniPlayer = showMiniPlayer,
                        onApplyPreset = { viewModel.applyPreset(it) },
                        onRandomize = { viewModel.randomizeCriteria() },
                        onUpdateCriteria = { viewModel.updateCriteria(it) },
                        onGeneratePlaylist = {
                            viewModel.generatePlaylist {
                                navController.navigate(Routes.previewRoute(fromSaved = false))
                            }
                        },
                        onOpenGuide = { viewModel.openOnboarding() }
                    )
                }

                composable(
                    route = Routes.PREVIEW,
                    arguments = listOf(
                        navArgument("fromSaved") {
                            type = NavType.BoolType
                            defaultValue = false
                        }
                    )
                ) { entry ->
                    val fromSaved = entry.arguments?.getBoolean("fromSaved") ?: false
                    val result = generativeResult
                    if (result != null) {
                        MixPreviewScreen(
                            result = result,
                            fromSavedSection = fromSaved,
                            matchingYouTube = matchingYouTube,
                            onBack = { navController.popBackStack() },
                            onContinueToYouTube = {
                                viewModel.matchAndGenerateYouTubePlaylist(result) {
                                    navController.navigate(Routes.PLAYLIST)
                                }
                            },
                            onSaveMixToLibrary = {
                                viewModel.saveMixToLibrary(result)
                            }
                        )
                    }
                }

                composable(Routes.PLAYLIST) {
                    val activePlaylist = playlist
                    if (activePlaylist != null) {
                        PlaylistScreen(
                            playlist = activePlaylist,
                            showMiniPlayer = showMiniPlayer,
                            onBack = { navController.popBackStack() },
                            onStartPlaying = { song ->
                                viewModel.selectSong(song = song, fromList = activePlaylist)
                            }
                        )
                    }
                }

                composable(Routes.LIBRARY) {
                    SavedMixesScreen(
                        savedMixes = savedMixes,
                        showMiniPlayer = showMiniPlayer,
                        onOpenMix = { mix ->
                            viewModel.setGenerativeResult(mix)
                            navController.navigate(Routes.previewRoute(fromSaved = true))
                        },
                        onDeleteMix = { id ->
                            viewModel.deleteSavedMix(id)
                        }
                    )
                }
            }

            if (showMiniPlayer && selectedSong != null) {
                MiniPlayerBar(
                    song = selectedSong!!,
                    isPlaying = isPlaying,
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onOpenPlayer = { viewModel.openPlayerSheet() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                )
            }

            // Keep playback WebView active in background when bottom sheet is collapsed
            if (!showPlayerSheet && selectedSong != null) {
                AndroidView(
                    modifier = Modifier
                        .size(1.dp)
                        .alpha(0.001f),
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(1, 1)
                            playerManager.attachTo(this)
                        }
                    },
                    update = { frameLayout ->
                        playerManager.attachTo(frameLayout)
                    }
                )
            }
        }
    }

    if (showPlayerSheet && playlist != null && selectedSong != null) {
        PlayerBottomSheet(
            playlist = playlist!!,
            selectedSong = selectedSong!!,
            isPlaying = isPlaying,
            playerManager = playerManager,
            onTogglePlayPause = { viewModel.togglePlayPause() },
            onSkipNext = { viewModel.skipNextSong() },
            onSkipPrevious = { viewModel.skipPreviousSong() },
            onSelectSong = { viewModel.changeSongInQueue(it) },
            onDismiss = { viewModel.closePlayerSheet() }
        )
    }

    if (showOnboarding) {
        OnboardingDialog(
            onFinish = { viewModel.completeOnboarding() }
        )
    }

    alertMessage?.let { alert ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissAlert() },
            containerColor = CardSurface,
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.8f),
            title = { Text(text = alert.title) },
            text = { Text(text = alert.message) },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissAlert() }) {
                    Text(text = "OK", color = AccentCrimson)
                }
            }
        )
    }
}
