package com.hmxos.home

import android.app.Application
import com.hmxos.home.launcher.AppContainer
import com.hmxos.home.launcher.DefaultAppContainer

class HmxHomeApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(applicationContext)
    }
}
