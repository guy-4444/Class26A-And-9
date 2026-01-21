package com.guy.class26a_and_9

import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * MainActivity demonstrating Service communication:
 *
 * ╔════════════════════════════════════════════════════════════════╗
 * ║  Activity → Service: Intent with extras                       ║
 * ║  Service → Activity: Broadcast OR StateFlow                   ║
 * ╚════════════════════════════════════════════════════════════════╝
 *
 * METHOD 1: BROADCAST (Classic Android)
 * - Service sends broadcast with Intent
 * - Activity registers BroadcastReceiver
 * - Receiver callback updates UI
 *
 * METHOD 2: STATEFLOW (Modern Kotlin)
 * - Service updates StateFlow
 * - Activity collects StateFlow
 * - Automatic UI updates
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    // UI Elements
    private lateinit var tvBroadcastValue: TextView
    private lateinit var tvStateFlowValue: TextView
    private lateinit var etSetValue: EditText

    // Broadcast Receiver
    private lateinit var counterReceiver: CounterReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupButtons()
        setupStateFlowCollection()
    }

    override fun onStart() {
        super.onStart()
        registerBroadcastReceiver()
    }

    override fun onStop() {
        super.onStop()
        unregisterBroadcastReceiver()
    }

    // ==================== INIT ====================

    private fun initViews() {
        tvBroadcastValue = findViewById(R.id.tvBroadcastValue)
        tvStateFlowValue = findViewById(R.id.tvStateFlowValue)
        etSetValue = findViewById(R.id.etSetValue)

        // Initialize receiver with callback
        counterReceiver = CounterReceiver { value ->
            // Update UI from broadcast
            tvBroadcastValue.text = "Broadcast: $value"
        }
    }

    private fun setupButtons() {
        // Start Service
        findViewById<Button>(R.id.btnStartService).setOnClickListener {
            val intent = Intent(this, CounterService::class.java)
            startService(intent)
            toast("Service Started")
        }

        // Stop Service
        findViewById<Button>(R.id.btnStopService).setOnClickListener {
            val intent = Intent(this, CounterService::class.java)
            stopService(intent)
            toast("Service Stopped")
        }

        // Start Counter (Activity → Service via Intent action)
        findViewById<Button>(R.id.btnStartCounter).setOnClickListener {
            val intent = Intent(this, CounterService::class.java).apply {
                action = CounterService.ACTION_START_COUNTER
            }
            startService(intent)
            toast("Start command sent")
        }

        // Stop Counter
        findViewById<Button>(R.id.btnStopCounter).setOnClickListener {
            val intent = Intent(this, CounterService::class.java).apply {
                action = CounterService.ACTION_STOP_COUNTER
            }
            startService(intent)
            toast("Stop command sent")
        }

        // Set Value (Activity → Service via Intent extras)
        findViewById<Button>(R.id.btnSetValue).setOnClickListener {
            val valueStr = etSetValue.text.toString()
            if (valueStr.isNotEmpty()) {
                val value = valueStr.toInt()

                val intent = Intent(this, CounterService::class.java).apply {
                    action = CounterService.ACTION_SET_VALUE
                    putExtra(CounterService.EXTRA_COUNTER_VALUE, value)
                }
                startService(intent)
                toast("Set value: $value")
            }
        }
    }

    // ==================== METHOD 1: BROADCAST ====================

    private fun registerBroadcastReceiver() {
        val filter = IntentFilter(CounterService.BROADCAST_COUNTER_UPDATE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(counterReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(counterReceiver, filter)
        }
        Log.d(TAG, "BroadcastReceiver registered")
    }

    private fun unregisterBroadcastReceiver() {
        unregisterReceiver(counterReceiver)
        Log.d(TAG, "BroadcastReceiver unregistered")
    }

    // ==================== METHOD 2: STATEFLOW ====================

    private fun setupStateFlowCollection() {
        // Collect StateFlow - automatic updates when value changes
        lifecycleScope.launch {
            CounterService.counterState.collectLatest { value ->
                tvStateFlowValue.text = "StateFlow: $value"
                Log.d(TAG, "StateFlow collected: $value")
            }
        }
    }

    // ==================== UTILS ====================

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}