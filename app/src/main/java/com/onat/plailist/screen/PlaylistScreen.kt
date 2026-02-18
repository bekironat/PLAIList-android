package com.onat.plailist.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.onat.plailist.TopBar
import com.onat.plailist.model.AppleTrack
import com.onat.plailist.model.ViewState
import com.onat.plailist.ui.view.ErrorView
import com.onat.plailist.ui.view.LoadingView
import com.onat.plailist.viewmodels.PlaylistViewModel
import org.koin.compose.koinInject

@Composable
fun PlaylistResultView(result: List<AppleTrack?>, modifier: Modifier = Modifier, onTrackSelected: (AppleTrack) -> Unit) {
    val list: List<AppleTrack> = result.filterNotNull()
    LazyColumn(modifier = modifier) {
        items(items = list,
            key = { item -> item.id }) {
        }
    }
}

@Composable
fun PlaylistTrackView(track: AppleTrack, onTrackSelected: (AppleTrack)-> Unit = {}) {
    Surface(onClick = { onTrackSelected(track) },
        modifier = Modifier.padding(16.dp).fillMaxWidth())  {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
                    Row(horizontalArrangement = Arrangement.Center) {
                        AsyncImage(model = track.image,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            contentScale = ContentScale.Crop)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = track.album,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(start = 36.dp, end = 16.dp, top = 8.dp)
                    )
        }
    }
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
                    result = viewState.data as? List<AppleTrack> ?: emptyList(),
                onTrackSelected = {})
            }
        }
    }
}