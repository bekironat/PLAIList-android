package com.onat.plailist.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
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
fun EmptView() {
    TODO("Not yet implemented")
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistScreen(navController: NavController, viewModel: PlaylistViewModel = koinInject()) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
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
                ViewState.Initial -> EmptView()
                ViewState.Loading -> LoadingView()
                is ViewState.Success -> PlaylistResultView(
                    result = viewState.data as? List<AppleTrack> ?: emptyList()
                )
            }
        }
    }
}