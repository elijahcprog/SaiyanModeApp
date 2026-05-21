package com.example.saiyanmodeapp.saiyanmode

import android.app.Application
import com.example.saiyanmodeapp.saiyanmode.data.WorkoutRepository
import com.example.saiyanmodeapp.saiyanmode.notifications.NotificationHelper

class SaiyanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        WorkoutRepository.init(this)
        NotificationHelper.createNotificationChannel(this)
    }
}
