package com.yl.focus

import android.app.Application
import com.yl.focus.data.FocusRepository
import com.yl.focus.data.db.FocusDatabase
import com.yl.focus.timer.TimerController

class YlApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val database = FocusDatabase.get(this)
        TimerController.initialize(this, FocusRepository(database.focusDao()))
    }
}
