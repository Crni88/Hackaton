package com.classroom2.app

import android.app.Application
import com.classroom2.app.data.local.AppDatabase

class Classroom2App : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getInstance(this)
    }

    companion object {
        lateinit var instance: Classroom2App
            private set
    }
}
