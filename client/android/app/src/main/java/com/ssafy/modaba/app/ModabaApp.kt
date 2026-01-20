package com.ssafy.modaba.app

import android.app.Application
import com.ssafy.modaba.data.NetworkModule

class ModabaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NetworkModule.init(this)
    }
}
