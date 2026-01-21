package com.guy.class26a_and_9

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.guy.class26a_and_9.databinding.ActivityPanelBinding

class PanelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPanelBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPanelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnStart.setOnClickListener {
            startLocationService()
        }

        binding.btnStop.setOnClickListener {
            stopLocationService()
        }

        Thread(object : Runnable {
            override fun run() {
                longOperation()
            }
        }).start()
    }


    private fun startLocationService() {
        var intent = Intent(this, LocationService::class.java)
        intent.action = LocationService.ACTION_START
        startService(intent)
    }

    private fun stopLocationService() {
        var intent = Intent(this, LocationService::class.java)
        intent.action = LocationService.ACTION_STOP
        startService(intent)
    }

    private fun longOperation() {
        var x = 0
        for (i in 0..200000) {
            var y = x + 1
            for (j in 0..10000) {
                var z = y / 2
                x += z
            }
        }

        runOnUiThread {
            binding.lblInfo.text = "$x"
        }

        Log.d("pttt", "$x")
    }
}