package com.perrillostv.app

import android.app.Application
import com.perrillostv.app.core.ServiceLocator

class PerrillosTvApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
