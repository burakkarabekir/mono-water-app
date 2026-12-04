package com.bksd.mono.water.water

import androidx.compose.runtime.Immutable
import com.bksd.mono.water.domain.DEFAULT_AMOUNT_ML
import com.bksd.mono.water.domain.SceneProgress
import com.bksd.mono.water.domain.sceneFor

@Immutable
data class WaterUiState(
    val amountMl: Int = DEFAULT_AMOUNT_ML,
    val shownAmountMl: Int = amountMl,
    val orbMode: OrbMode = OrbMode.Rest,
    val showArrows: Boolean = true,
    val atReset: Boolean = false,
    val dayCount: Int? = null,
    val showHint: Boolean = false,
    val scene: SceneProgress = sceneFor(0),
    val glowToken: Int = 0,
    val bubbles: BubbleBurst? = null,
    val capPose: CapPose = CapPose.Closed,
    val capOnSecond: Boolean = false,
    val sceneSharp: Boolean = false,
    val totalMl: Int = 0,
    val scaleVisible: Boolean = false,
    val sloshToken: Int = 0,
    val fillMl: Int = totalMl,
    val reminderPrompt: Boolean = false,
    val permissionRequestToken: Int = 0,
    val feedback: WaterFeedback = WaterFeedback.None,
)
