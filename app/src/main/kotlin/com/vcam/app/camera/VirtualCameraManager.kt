package com.vcam.app.camera

import android.content.Context
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraManager
import android.view.Surface

class VirtualCameraManager private constructor(private val context: Context) {
    
    companion object {
        @Volatile
        private var instance: VirtualCameraManager? = null

        fun getInstance(context: Context): VirtualCameraManager {
            return instance ?: synchronized(this) {
                instance ?: VirtualCameraManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private var activeSource: VideoSource? = null
    fun getSource(): VideoSource? = activeSource

    private var frameSplitter: FrameSplitter? = null
    private var injectionSurface: Surface? = null
    private var previewSurface: Surface? = null

    /**
     * Set the current source (Video/RTMP/Screen)
     */
    fun setSource(source: VideoSource) {
        activeSource?.stop()
        activeSource = source
    }

    /**
     * Start the virtual camera.
     * In a full implementation, this would either:
     * 1. Register a VirtualCamera device (Android 14)
     * 2. Hook CameraManager.openCamera via root
     * 3. Provide a surface that apps can bind to
     */
    fun startInjection() {
        if (frameSplitter == null) {
            frameSplitter = FrameSplitter()
        }
        
        val inputSurface = frameSplitter!!.start()
        
        // Mock injection surface (in real use, this comes from CameraManager hook)
        val mockST = SurfaceTexture(11)
        injectionSurface = Surface(mockST)
        frameSplitter!!.addOutputSurface(injectionSurface!!, 1280, 720)
        
        activeSource?.start(inputSurface)
    }

    fun setPreviewSurface(surface: Surface, width: Int, height: Int) {
        previewSurface = surface
        frameSplitter?.addOutputSurface(surface, width, height)
    }

    fun removePreviewSurface(surface: Surface) {
        frameSplitter?.removeOutputSurface(surface)
        previewSurface = null
    }

    fun stopInjection() {
        activeSource?.stop()
        frameSplitter?.release()
        frameSplitter = null
        injectionSurface?.release()
        injectionSurface = null
    }

    fun isRooted(): Boolean {
        // Basic check for su binary
        return try {
            Runtime.getRuntime().exec("su").destroy()
            true
        } catch (e: Exception) {
            false
        }
    }
}
