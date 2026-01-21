package com.guy.class26a_and_9

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Service demonstrating 2 communication patterns:
 *
 * 1. BROADCAST - Classic Android way (Service → Activity)
 * 2. STATEFLOW - Modern Kotlin way (Service → Activity)
 *
 * Activity → Service: via Intent extras
 */
class CounterService : Service() {

    companion object {
        private const val TAG = "CounterService"

        // Actions for controlling the service
        const val ACTION_START_COUNTER = "com.guy.ACTION_START"
        const val ACTION_STOP_COUNTER = "com.guy.ACTION_STOP"
        const val ACTION_SET_VALUE = "com.guy.ACTION_SET_VALUE"

        // Broadcast action
        const val BROADCAST_COUNTER_UPDATE = "com.guy.COUNTER_UPDATE"

        // Extra keys
        const val EXTRA_COUNTER_VALUE = "counter_value"

        // ========== STATEFLOW (Singleton pattern) ==========
        // StateFlow accessible from Activity
        private val _counterState = MutableStateFlow(0)
        val counterState: StateFlow<Int> = _counterState
    }

    private var counterValue = 0
    private var isRunning = false

    // Coroutine scope for the service
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())

    // ==================== LIFECYCLE ====================

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate - Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand - action: ${intent?.action}")

        when (intent?.action) {
            ACTION_START_COUNTER -> startCounter()
            ACTION_STOP_COUNTER -> stopCounter()
            ACTION_SET_VALUE -> {
                // Activity → Service data transfer via Intent
                val newValue = intent.getIntExtra(EXTRA_COUNTER_VALUE, 0)
                setCounterValue(newValue)
            }
        }

        return START_STICKY
    }

    // Not using binding
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy - Service destroyed")
        stopCounter()
        serviceScope.cancel()
    }

    // ==================== COUNTER LOGIC ====================

    private fun startCounter() {
        if (isRunning) return
        isRunning = true
        Log.d(TAG, "Counter started")

        serviceScope.launch {
            while (isRunning) {
                delay(1000)
                counterValue++
                Log.d(TAG, "Counter: $counterValue")

                // Update both communication channels
                sendBroadcast()
                updateStateFlow()
            }
        }
    }

    private fun stopCounter() {
        isRunning = false
        Log.d(TAG, "Counter stopped")
    }

    private fun setCounterValue(value: Int) {
        counterValue = value
        Log.d(TAG, "Counter set to: $value")
        sendBroadcast()
        updateStateFlow()
    }

    // ==================== METHOD 1: BROADCAST ====================
    // Service → Activity (classic way)

    private fun sendBroadcast() {
        val intent = Intent(BROADCAST_COUNTER_UPDATE).apply {
            putExtra(EXTRA_COUNTER_VALUE, counterValue)
        }
        sendBroadcast(intent)
        Log.d(TAG, "Broadcast sent: $counterValue")
    }

    // ==================== METHOD 2: STATEFLOW ====================
    // Service → Activity (modern way)

    private fun updateStateFlow() {
        _counterState.value = counterValue
        Log.d(TAG, "StateFlow updated: $counterValue")
    }
}
