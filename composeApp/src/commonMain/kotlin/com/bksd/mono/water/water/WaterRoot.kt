package com.bksd.mono.water.water

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.bksd.mono.water.MonoWaterDependencies
import com.bksd.permissions.Permission
import com.bksd.permissions.PermissionStatus
import com.bksd.permissions.rememberPermissionState

@Composable
fun WaterRoot(dependencies: MonoWaterDependencies) {
    val answers = remember { ReminderPermissionAnswers() }
    val permission =
        rememberPermissionState(Permission.Notifications) { status ->
            answers.answer(status is PermissionStatus.Granted)
        }
    WaterStoreHost(
        dependencies = dependencies,
        permissionAnswers = answers,
        onAskPermission = {
            when (val status = permission.status) {
                PermissionStatus.Granted -> {
                    answers.answer(true)
                }

                is PermissionStatus.NotGranted -> {
                    if (status.canRequest) {
                        permission.request()
                    } else {
                        answers.answer(
                            false,
                        )
                    }
                }
            }
        },
    )
}
