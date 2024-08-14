package com.onat.plailist.viewmodels

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onat.plailist.model.AIPlaylist
import com.onat.plailist.model.AppleTrack
import com.onat.plailist.model.DataStore
import com.onat.plailist.model.PlaylistTrack
import com.onat.plailist.model.ViewState
import com.onat.plailist.service.AppleMusicService
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class PlaylistViewModel(
                        private val appleMusicService: AppleMusicService,
                        private val dataStore: DataStore<AIPlaylist>
) : ViewModel() {

    private val _viewState: MutableState<ViewState> = mutableStateOf(ViewState.Initial())
    private var _tracks = mutableListOf<PlaylistTrack>()

    val viewState: ViewState
        get() = _viewState.value

    fun loadTracks(promptId: String) {
        val data: AIPlaylist? = dataStore.load(promptId)
        data?.let {
            _tracks.addAll(it.tracks)
            _viewState.value = ViewState.Loading()
            viewModelScope.launch {
                val appleTracks = searchTracks()
                _viewState.value = ViewState.Success(appleTracks)
            }
        }
    }

    private suspend fun search(track: PlaylistTrack): AppleTrack? {
        return appleMusicService.search("${track.song} ${track.artist}")
    }

    private suspend fun searchTracks(): List<AppleTrack?> {
            /*val appleTracks = _tracks.map { track ->
                viewModelScope.async {
                    search(track)
                }
            }
            return appleTracks.awaitAll()*/
        val appleTracks = mutableListOf<AppleTrack?>()
        for (track in _tracks) {
            appleTracks.add(search(track))
        }
        return appleTracks
    }
}