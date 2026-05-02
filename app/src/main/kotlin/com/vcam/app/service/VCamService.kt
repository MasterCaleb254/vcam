package com.vcam.app.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.vcam.app.App
import com.vcam.app.R

import com.vcam.app.camera.VideoSource
import com.vcam.app.camera.VirtualCameraManager

class VCamService : Service() {

    private val binder = VCamBinder()
    private lateinit var cameraManager: VirtualCameraManager

    override fun onCreate() {
        super.onCreate()
        cameraManager = VirtualCameraManager.getInstance(this)
    }

    inner class VCamBinder : Binder() {
        fun getService(): VCamService = this@VCamService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun startVirtualCamera(source: VideoSource) {
        startForeground(NOTIFICATION_ID, createNotification())
        cameraManager.setSource(source)
        cameraManager.startInjection()
    }

    fun stopVirtualCamera() {
        cameraManager.stopInjection()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun createNotification(): android.app.Notification {
        return NotificationCompat.Builder(this, App.CHANNEL_ID)
            .setContentTitle("VCam Active")
            .setContentText("Injecting video to virtual camera")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        private const val NOTIFICATION_ID = 2001
    }
}
