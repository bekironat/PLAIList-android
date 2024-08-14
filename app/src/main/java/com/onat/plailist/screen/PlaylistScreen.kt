package com.onat.plailist.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.navigation.NavController
import com.onat.plailist.TopBar
import com.onat.plailist.model.AppleTrack
import com.onat.plailist.model.ViewState
import com.onat.plailist.ui.view.ErrorView
import com.onat.plailist.ui.view.LoadingView
import com.onat.plailist.viewmodels.PlaylistViewModel
import org.koin.compose.koinInject

@Composable
fun PlaylistResultView(result: List<AppleTrack>) {

}

@Composable
fun EmptyView() {
    Box(modifier = Modifier.background(Color.Transparent))
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistScreen(
    navController: NavController,
    viewModel: PlaylistViewModel = koinInject(),
    promptId: String?
) {
    LaunchedEffect(Unit) {
        viewModel.loadTracks(promptId ?: "")
    }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .systemBarsPadding(),
        topBar = {
            TopBar(scrollBehavior)
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            when (val viewState = viewModel.viewState) {
                is ViewState.Failure -> ErrorView(viewState.reason)
                is ViewState.Initial -> EmptyView()
                is ViewState.Loading -> LoadingView()
                is ViewState.Success -> PlaylistResultView(
                    result = viewState.data as? List<AppleTrack> ?: emptyList()
                )
            }
        }
    }
}