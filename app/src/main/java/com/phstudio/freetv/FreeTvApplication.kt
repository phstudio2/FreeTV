package com.phstudio.freetv

import android.app.Application
import android.content.res.Resources
import com.phstudio.freetv.data.LogoRepository

class FreeTvApplication : Application() {
    companion object {
        internal lateinit var appResources: Resources
            private set
    }

    override fun onCreate() {
        super.onCreate()
        appResources = resources
        LogoRepository.get(this)
    }
}
