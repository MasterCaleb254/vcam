package com.vcam.app.camera

import android.content.Context
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.projection.MediaProjection
import android.view.Surface

class ScreenVideoSource(
    private val context: Context,
    private val mediaProjection: MediaProjection,
    private val width: Int,
    private val height: Int,
    private val densityDpi: Int
) : VideoSource {
    private var virtualDisplay: VirtualDisplay? = null

    override fun start(surface: Surface) {
        virtualDisplay = mediaProjection.createVirtualDisplay(
            "VCamScreenCapture",
            width,
            height,
            densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            surface,
            null,
            null
        )
    }

    override fun stop() {
        virtualDisplay?.release()
        virtualDisplay = null
        mediaProjection.stop()
    }

    override fun setOnFrameAvailableListener(listener: () -> Unit) {
        // MediaProjection renders directly to the surface
    }
}
