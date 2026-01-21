package com.guy.class26a_and_9

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class LocationService: Service() {

    companion object {
         const val ACTION_START = "ACTION_START"
         val ACTION_STOP = "ACTION_STOP"
    }

    private var counter = 0;
    private var isServiceRunning = false

    override fun onCreate() {
        super.onCreate()
        Log.d("pttt", "onCreate")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("pttt", "onStartCommand")


        val action = intent?.action
        when (action) {
            ACTION_START -> startRecording()
            ACTION_STOP -> stopRecording()
        }

        return START_STICKY
    }

    private fun tick() {
        Log.d("pttt", "tick: ${counter++}")

        if (counter == 11) {
            stopRecording()
        }
    }


    private fun startRecording() {
        if (isServiceRunning) return

        isServiceRunning = true
        MCT7.get().cycle(MCT7.INFINITE, 1000, "LocationService") {
            tick()
        }

    }


    private fun stopRecording() {
        MCT7.get().cancelByTag("LocationService")
        stopSelf()
        isServiceRunning = false


    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

}