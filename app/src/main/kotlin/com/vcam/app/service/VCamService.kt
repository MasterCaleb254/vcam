package com.vcam.app.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

import com.vcam.app.camera.VideoSource
import com.vcam.app.camera.VirtualCameraManager

class VCamService : Service() {

    private val binder = VCamBinder()
    private lateinit var cameraManager: VirtualCameraManager

    override fun onCreate() {
        super.onCreate()
        cameraManager = VirtualCameraManager(this)
    }

    inner class VCamBinder : Binder() {
        fun getService(): VCamService = this@VCamService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun startVirtualCamera(source: VideoSource) {
        cameraManager.setSource(source)
        cameraManager.startInjection()
    }

    fun stopVirtualCamera() {
        cameraManager.stopInjection()
    }
}
