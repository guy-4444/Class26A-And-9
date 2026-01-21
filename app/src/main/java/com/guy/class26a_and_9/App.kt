package com.guy.class26a_and_9

import android.app.Application

class App: Application() {

    override fun onCreate() {
        super.onCreate()

        MCT7.init()
    }
}