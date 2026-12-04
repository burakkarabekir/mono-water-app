package com.bksd.mono.water.water

import androidx.compose.runtime.Immutable

@Immutable
sealed interface WaterFeedback {
    data object None : WaterFeedback

    data object ReleaseToSet : WaterFeedback

    data object ReleaseToAdd : WaterFeedback

    data class Added(
        val amountMl: Int,
    ) : WaterFeedback

    data object SaveFailed : WaterFeedback

    data object TapToReset : WaterFeedback

    data object ReleaseThenReset : WaterFeedback

    data object DayReset : WaterFeedback
}
