package com.pryfinadisp.reportes

import android.app.Application
import com.pryfinadisp.reportes.di.ServiceLocator

class ReportesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
