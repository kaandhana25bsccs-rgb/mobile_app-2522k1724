package com.griefguide.app

import android.app.Application
import com.griefguide.app.data.AppContainer
import com.griefguide.app.data.DefaultAppContainer

class GriefGuideApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
