package com.guy.class26a_and_9

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * BroadcastReceiver - receives counter updates from Service
 *
 * Registration types:
 * 1. DYNAMIC (in code) - only receives while registered
 * 2. STATIC (in Manifest) - receives even when app is closed
 *
 * This example uses DYNAMIC registration
 */
class CounterReceiver(
    private val onCounterUpdate: (Int) -> Unit
) : BroadcastReceiver() {

    companion object {
        private const val TAG = "CounterReceiver"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d(TAG, "onReceive - Broadcast received")

        if (intent?.action == CounterService.BROADCAST_COUNTER_UPDATE) {
            val value = intent.getIntExtra(CounterService.EXTRA_COUNTER_VALUE, -1)
            Log.d(TAG, "Counter value: $value")

            // Callback to Activity
            onCounterUpdate(value)
        }
    }
}
