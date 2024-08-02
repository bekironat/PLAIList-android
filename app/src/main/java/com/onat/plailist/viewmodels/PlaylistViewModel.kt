package com.onat.plailist.viewmodels

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onat.plailist.model.AppleTrack
import com.onat.plailist.model.PlaylistTrack
import com.onat.plailist.model.ViewState
import com.onat.plailist.service.AppleMusicService
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class PlaylistViewModel(private val appleMusicService: AppleMusicService) : ViewModel() {

    private val _viewState: MutableState<ViewState> = mutableStateOf(ViewState.Initial)
    private var _tracks = mutableListOf<PlaylistTrack>()
    val viewState: ViewState
        get() = _viewState.value

    fun loadTracks(tracks: List<PlaylistTrack>) {
        _tracks.addAll(tracks)
        _viewState.value = ViewState.Loading
        viewModelScope.launch {
            val appleTracks = searchTracks(tracks)
            _viewState.value = ViewState.Success(appleTracks)
        }
    }

    private suspend fun search(track: PlaylistTrack): AppleTrack {
        return appleMusicService.search("${track.song} ${track.artist} ${track.album}")
    }

    private suspend fun searchTracks(tracks: List<PlaylistTrack>): List<AppleTrack> {
            val appleTracks = tracks.map { track ->
                viewModelScope.async {
                    search(track)
                }
            }
            return appleTracks.awaitAll()
    }
}