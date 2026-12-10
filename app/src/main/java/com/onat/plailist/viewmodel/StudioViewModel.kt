package com.onat.plailist.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.onat.plailist.data.local.PlaiListDatabase
import com.onat.plailist.data.local.PlaylistEntity
import com.onat.plailist.data.local.PlaylistItemEntity
import com.onat.plailist.data.local.toGenerativeModel
import com.onat.plailist.model.AlertMessage
import com.onat.plailist.model.GenerativePlaylistModel
import com.onat.plailist.model.LyricsTheme
import com.onat.plailist.model.Playlist
import com.onat.plailist.model.PlaylistCriteria
import com.onat.plailist.model.PlaylistGenre
import com.onat.plailist.model.PlaylistItem
import com.onat.plailist.model.PlaylistMood
import com.onat.plailist.model.PlaylistPreset
import com.onat.plailist.model.PlaylistSong
import com.onat.plailist.model.RhythmStyle
import com.onat.plailist.model.TempoRange
import com.onat.plailist.service.OnDeviceAIService
import com.onat.plailist.service.YouTubeRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val PREFS_NAME = "plailist_v2_prefs"
        private const val KEY_DID_SHOW_ONBOARDING_V2 = "DidShowOnboardingV2"
    }

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val playlistDao = PlaiListDatabase.getInstance(application).playlistDao()

    private val _criteria = MutableStateFlow(PlaylistCriteria())
    val criteria: StateFlow<PlaylistCriteria> = _criteria.asStateFlow()

    private val _selectedPresetId = MutableStateFlow<String?>("late_night_drive")
    val selectedPresetId: StateFlow<String?> = _selectedPresetId.asStateFlow()

    private val _generativeResult = MutableStateFlow<GenerativePlaylistModel?>(null)
    val generativeResult: StateFlow<GenerativePlaylistModel?> = _generativeResult.asStateFlow()

    private val _playlist = MutableStateFlow<Playlist?>(null)
    val playlist: StateFlow<Playlist?> = _playlist.asStateFlow()

    private val _selectedSong = MutableStateFlow<PlaylistSong?>(null)
    val selectedSong: StateFlow<PlaylistSong?> = _selectedSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _showMiniPlayer = MutableStateFlow(false)
    val showMiniPlayer: StateFlow<Boolean> = _showMiniPlayer.asStateFlow()

    private val _showPlayerSheet = MutableStateFlow(false)
    val showPlayerSheet: StateFlow<Boolean> = _showPlayerSheet.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _matchingYouTube = MutableStateFlow(false)
    val matchingYouTube: StateFlow<Boolean> = _matchingYouTube.asStateFlow()

    private val _alertMessage = MutableStateFlow<AlertMessage?>(null)
    val alertMessage: StateFlow<AlertMessage?> = _alertMessage.asStateFlow()

    private val _showOnboarding = MutableStateFlow(
        !prefs.getBoolean(KEY_DID_SHOW_ONBOARDING_V2, false)
    )
    val showOnboarding: StateFlow<Boolean> = _showOnboarding.asStateFlow()

    val savedMixes: StateFlow<List<GenerativePlaylistModel>> = playlistDao
        .observePlaylists()
        .map { list -> list.map { it.toGenerativeModel() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun applyPreset(preset: PlaylistPreset) {
        _selectedPresetId.value = preset.id
        _criteria.value = preset.criteria
    }

    fun updateCriteria(transform: (PlaylistCriteria) -> PlaylistCriteria) {
        _selectedPresetId.value = null
        _criteria.value = transform(_criteria.value)
    }

    fun randomizeCriteria() {
        _selectedPresetId.value = null
        val randomMoods = PlaylistMood.entries.shuffled().take(2).toSet()
        val randomGenres = PlaylistGenre.entries.shuffled().take(2).toSet()
        val randomTempo = TempoRange.entries.random()
        val randomRhythm = RhythmStyle.entries.random()
        val randomTheme = LyricsTheme.entries.random()
        val randomVariance = Random.nextInt(20, 86) / 100f

        val base = PlaylistCriteria(
            moods = randomMoods,
            genres = randomGenres,
            subgenres = emptySet(),
            tempoRange = randomTempo,
            targetBpm = randomTempo.defaultBpm,
            rhythm = randomRhythm,
            lyricsTheme = randomTheme,
            variance = randomVariance
        )
        val pickedSubs = base.availableSubgenres.shuffled().take(2).toSet()
        _criteria.value = base.copy(subgenres = pickedSubs)
    }

    fun generatePlaylist(onSuccess: (GenerativePlaylistModel) -> Unit) {
        if (_loading.value) return
        viewModelScope.launch {
            _loading.value = true
            try {
                val result = OnDeviceAIService.generatePlaylist(_criteria.value)
                _generativeResult.value = result
                _loading.value = false
                onSuccess(result)
            } catch (e: Exception) {
                _loading.value = false
                _alertMessage.value = AlertMessage(
                    title = "Generation Error",
                    message = e.localizedMessage ?: "Unable to synthesize mix right now."
                )
            }
        }
    }

    /**
     * Matches all tracks concurrently on YouTube while preserving original track order
     * (exact port of ViewModel.generateListForYouTube in Swift).
     */
    fun matchAndGenerateYouTubePlaylist(
        result: GenerativePlaylistModel,
        onSuccess: (Playlist) -> Unit
    ) {
        if (_matchingYouTube.value) return
        stopPlaying()
        viewModelScope.launch {
            _matchingYouTube.value = true
            try {
                val matchedPairs = coroutineScope {
                    result.playlist.mapIndexed { index, item ->
                        async {
                            val video = YouTubeRepository.search(item)
                            if (video != null) {
                                index to PlaylistSong(item = item, youtubeVideo = video)
                            } else {
                                null
                            }
                        }
                    }.awaitAll().filterNotNull().sortedBy { it.first }
                }

                val builtPlaylist = Playlist(
                    title = result.title,
                    prompt = result.prompt.orEmpty(),
                    songs = matchedPairs.map { it.second }
                )
                _playlist.value = builtPlaylist
                _matchingYouTube.value = false
                onSuccess(builtPlaylist)
            } catch (e: Exception) {
                _matchingYouTube.value = false
                _alertMessage.value = AlertMessage(
                    title = "YouTube Match Error",
                    message = e.localizedMessage ?: "Failed to match tracks on YouTube."
                )
            }
        }
    }

    fun saveMixToLibrary(result: GenerativePlaylistModel) {
        viewModelScope.launch {
            val playlistEntity = PlaylistEntity(
                playlistId = result.id,
                title = result.title,
                prompt = result.prompt.orEmpty(),
                insertDate = System.currentTimeMillis()
            )
            val itemEntities = result.playlist.mapIndexed { index, item ->
                PlaylistItemEntity(
                    ownerId = result.id,
                    artist = item.artist,
                    song = item.song,
                    album = item.album,
                    badge = item.badge,
                    artworkUrl = item.artworkUrl,
                    trackOrder = index
                )
            }
            playlistDao.savePlaylistWithItems(playlistEntity, itemEntities)
        }
    }

    fun deleteSavedMix(playlistId: String) {
        viewModelScope.launch {
            playlistDao.deleteById(playlistId)
        }
    }

    fun selectSong(song: PlaylistSong?, fromList: Playlist) {
        val targetSong = song ?: fromList.foundSongs.firstOrNull() ?: return
        val filteredPlaylist = fromList.copy(songs = fromList.foundSongs)
        _playlist.value = filteredPlaylist
        _selectedSong.value = targetSong
        _isPlaying.value = true
        _showPlayerSheet.value = true
        _showMiniPlayer.value = true
    }

    fun changeSongInQueue(song: PlaylistSong) {
        _selectedSong.value = song
        _isPlaying.value = true
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun setPlaying(playing: Boolean) {
        _isPlaying.value = playing
    }

    fun skipNextSong() {
        val songs = _playlist.value?.foundSongs.orEmpty()
        if (songs.isEmpty()) return
        val currentIndex = songs.indexOfFirst { it.id == _selectedSong.value?.id }
        val nextIndex = if (currentIndex >= 0) (currentIndex + 1) % songs.size else 0
        changeSongInQueue(songs[nextIndex])
    }

    fun skipPreviousSong() {
        val songs = _playlist.value?.foundSongs.orEmpty()
        if (songs.isEmpty()) return
        val currentIndex = songs.indexOfFirst { it.id == _selectedSong.value?.id }
        val prevIndex = if (currentIndex >= 0) (currentIndex - 1 + songs.size) % songs.size else 0
        changeSongInQueue(songs[prevIndex])
    }

    fun openPlayerSheet() {
        if (_selectedSong.value != null) {
            _showPlayerSheet.value = true
        }
    }

    fun closePlayerSheet() {
        _showPlayerSheet.value = false
    }

    fun stopPlaying() {
        _isPlaying.value = false
        _showMiniPlayer.value = false
        _showPlayerSheet.value = false
    }

    fun openOnboarding() {
        _showOnboarding.value = true
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean(KEY_DID_SHOW_ONBOARDING_V2, true).apply()
        _showOnboarding.value = false
    }

    fun dismissAlert() {
        _alertMessage.value = null
    }

    fun setGenerativeResult(result: GenerativePlaylistModel) {
        _generativeResult.value = result
    }
}
