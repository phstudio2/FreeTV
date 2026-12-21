package com.phstudio.freetv

import android.app.Application
import com.phstudio.freetv.data.LogoRepository

class FreeTvApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LogoRepository.get(this)
    }
}
