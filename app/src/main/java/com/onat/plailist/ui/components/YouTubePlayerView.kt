package com.onat.plailist.ui.components

import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

private const val TAG = "YouTubePlayer"

/**
 * Manages the YouTubePlayerView using the official Android YouTube Player library.
 * Ensures bidirectional synchronization between YouTube playback state and app state.
 */
class YouTubePlayerManager(context: Context) {
    var currentVideoId: String? = null
        private set
    var isPlayerReady: Boolean = false
        private set

    var onIsPlayingChanged: ((Boolean) -> Unit)? = null
    var onTrackEnded: (() -> Unit)? = null
    var onError: ((PlayerConstants.PlayerError) -> Unit)? = null

    private var activePlayer: YouTubePlayer? = null
    private var pendingVideoId: String? = null
    private var pendingAutoPlay: Boolean = false
    private var isLoadingNewVideo: Boolean = false

    val playerView: YouTubePlayerView = YouTubePlayerView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        enableAutomaticInitialization = false

        val options = IFramePlayerOptions.Builder(context)
            .controls(1)
            .build()

        initialize(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                Log.d(TAG, "YouTubePlayer onReady")
                activePlayer = youTubePlayer
                isPlayerReady = true
                pendingVideoId?.let { id ->
                    loadVideoInternal(id, pendingAutoPlay)
                    pendingVideoId = null
                }
            }

            override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                Log.d(TAG, "YouTubePlayer onStateChange: $state (isLoadingNewVideo=$isLoadingNewVideo)")
                when (state) {
                    PlayerConstants.PlayerState.PLAYING -> {
                        isLoadingNewVideo = false
                        onIsPlayingChanged?.invoke(true)
                    }
                    PlayerConstants.PlayerState.PAUSED -> {
                        if (!isLoadingNewVideo) {
                            onIsPlayingChanged?.invoke(false)
                        }
                    }
                    PlayerConstants.PlayerState.ENDED -> {
                        if (!isLoadingNewVideo) {
                            onTrackEnded?.invoke()
                        }
                    }
                    else -> {}
                }
            }

            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                Log.e(TAG, "YouTubePlayer onError: $error")
                isLoadingNewVideo = false
                onError?.invoke(error)
            }
        }, options)
    }

    private fun loadVideoInternal(videoId: String, autoPlay: Boolean) {
        currentVideoId = videoId
        val player = activePlayer ?: return
        if (autoPlay) {
            player.loadVideo(videoId, 0f)
        } else {
            player.cueVideo(videoId, 0f)
        }
    }

    fun play() {
        Log.d(TAG, "play() invoked, isPlayerReady=$isPlayerReady")
        isLoadingNewVideo = false
        activePlayer?.play()
    }

    fun pause() {
        Log.d(TAG, "pause() invoked, isPlayerReady=$isPlayerReady")
        isLoadingNewVideo = false
        activePlayer?.pause()
    }

    fun stop() {
        Log.d(TAG, "stop() invoked")
        isLoadingNewVideo = false
        currentVideoId = null
        activePlayer?.pause()
    }

    fun loadVideo(videoId: String, autoPlay: Boolean) {
        if (videoId.isBlank()) return
        Log.d(TAG, "loadVideo: videoId=$videoId, autoPlay=$autoPlay, currentVideoId=$currentVideoId, isPlayerReady=$isPlayerReady")
        if (currentVideoId == videoId && isPlayerReady) {
            if (autoPlay) play() else pause()
            return
        }
        isLoadingNewVideo = autoPlay
        if (isPlayerReady) {
            loadVideoInternal(videoId, autoPlay)
        } else {
            pendingVideoId = videoId
            pendingAutoPlay = autoPlay
        }
    }

    fun attachTo(parent: ViewGroup) {
        if (playerView.parent != parent) {
            (playerView.parent as? ViewGroup)?.removeView(playerView)
            parent.addView(playerView)
        }
    }

    fun release() {
        (playerView.parent as? ViewGroup)?.removeView(playerView)
        playerView.release()
    }
}

/**
 * Compose wrapper for the persistent [YouTubePlayerManager.playerView].
 */
@Composable
fun YouTubePlayerView(
    playerManager: YouTubePlayerManager,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            FrameLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                playerManager.attachTo(this)
            }
        },
        update = { frameLayout ->
            playerManager.attachTo(frameLayout)
        }
    )
}
