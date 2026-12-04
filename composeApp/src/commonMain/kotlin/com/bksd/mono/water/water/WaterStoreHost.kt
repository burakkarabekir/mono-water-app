package com.bksd.mono.water.water

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.bksd.mono.water.MonoWaterDependencies
import com.bksd.state.screenState
import kotlinx.coroutines.flow.MutableSharedFlow

private const val EVENT_BUFFER = 64

@Composable
fun WaterStoreHost(
    dependencies: MonoWaterDependencies,
    permissionAnswers: ReminderPermissionAnswers,
    onAskPermission: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val events = remember { MutableSharedFlow<WaterIntent>(extraBufferCapacity = EVENT_BUFFER) }
    val state by remember(dependencies) {
        screenState(
            initialValue = WaterUiState(),
            scope = scope,
            dispatcherProvider = dependencies.dispatcherProvider,
        ) { previous ->
            produceWaterState(previous, dependencies, events)
        }
    }
    val onIntent = remember<(WaterIntent) -> Unit> { { event -> events.tryEmit(event) } }
    var askedToken by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.permissionRequestToken) {
        if (state.permissionRequestToken != askedToken) {
            askedToken = state.permissionRequestToken
            onAskPermission()
        }
    }
    LaunchedEffect(permissionAnswers) {
        permissionAnswers.answers.collect { granted -> onIntent(WaterIntent.ReminderAnswered(granted)) }
    }
    LifecycleResumeEffect(onIntent) {
        onIntent(WaterIntent.Resumed)
        onPauseOrDispose {}
    }
    WaterScreen(state = state, onIntent = onIntent, fold = rememberTabletopFold())
}
