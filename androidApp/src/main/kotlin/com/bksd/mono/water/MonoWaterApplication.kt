package com.bksd.mono.water

import android.app.Application

class MonoWaterApplication : Application() {
    val dependencies: MonoWaterDependencies by lazy {
        monoWaterDependencies(
            context = this,
            notificationIcon = R.drawable.ic_notification,
            reminderChannelName = getString(R.string.reminder_channel_name),
        )
    }

    override fun onCreate() {
        super.onCreate()
        startReminders(dependencies)
    }
}
