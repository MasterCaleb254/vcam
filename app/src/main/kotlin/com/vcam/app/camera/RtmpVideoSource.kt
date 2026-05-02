package com.vcam.app.camera

import android.content.Context
import android.view.Surface
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player

class RtmpVideoSource(private val context: Context, private val url: String) : VideoSource {
    private var player: ExoPlayer? = null

    override fun start(surface: Surface) {
        player = ExoPlayer.Builder(context).build().apply {
            setVideoSurface(surface)
            // Note: ExoPlayer requires extension-rtmp for rtmp://
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            play()
        }
    }

    override fun stop() {
        player?.release()
        player = null
    }

    override fun setOnFrameAvailableListener(listener: () -> Unit) { }
}
