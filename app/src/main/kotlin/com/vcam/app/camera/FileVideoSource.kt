package com.vcam.app.camera

import android.content.Context
import android.net.Uri
import android.view.Surface
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player

class FileVideoSource(private val context: Context, private val videoUri: Uri) : VideoSource {
    private var player: ExoPlayer? = null

    override fun start(surface: Surface) {
        player = ExoPlayer.Builder(context).build().apply {
            setVideoSurface(surface)
            setMediaItem(MediaItem.fromUri(videoUri))
            repeatMode = Player.REPEAT_MODE_ALL
            prepare()
            play()
        }
    }

    override fun stop() {
        player?.release()
        player = null
    }

    override fun setOnFrameAvailableListener(listener: () -> Unit) {
        // ExoPlayer handles surface rendering internally
    }
}
