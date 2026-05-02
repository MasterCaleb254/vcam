package com.vcam.app.camera

import android.content.Context
import android.graphics.SurfaceTexture
import android.view.Surface

/**
 * Common interface for all video sources (Video file, RTMP, Screen)
 */
interface VideoSource {
    fun start(surface: Surface)
    fun stop()
    fun setOnFrameAvailableListener(listener: () -> Unit)
}
