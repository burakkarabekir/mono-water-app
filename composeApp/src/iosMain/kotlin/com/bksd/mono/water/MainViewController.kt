package com.bksd.mono.water

import androidx.compose.ui.window.ComposeUIViewController
import com.bksd.notifications.installNotificationHandling
import platform.UIKit.UIViewController

private val dependencies: MonoWaterDependencies by lazy { monoWaterDependencies() }

fun startMonoWater() {
    installNotificationHandling {}
    startReminders(dependencies)
}

@Suppress("ktlint:standard:function-naming")
fun MainViewController(): UIViewController = ComposeUIViewController { App(dependencies) }
