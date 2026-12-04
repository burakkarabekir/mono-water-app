package com.bksd.mono.water.water

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme

private val BottleFocusCorner = 46.dp

@Composable
fun BottleButton(
    label: String,
    onIntent: (WaterIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .semantics {
                    role = Role.Button
                    contentDescription = label
                    traversalIndex = -1f
                    onClick {
                        onIntent(WaterIntent.BottleActivated)
                        true
                    }
                }.focusRing(RoundedCornerShape(BottleFocusCorner))
                .keyActivation { onIntent(WaterIntent.BottleActivated) }
                .pointerInput(onIntent) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        onIntent(WaterIntent.BottlePressed)
                        try {
                            waitForUpOrCancellation()
                        } finally {
                            onIntent(WaterIntent.BottleReleased)
                        }
                    }
                },
    )
}

@Preview
@Composable
private fun BottleButtonPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        BottleButton(
            label = "Today: 1,250 ml",
            onIntent = {},
            modifier = Modifier.size(MonoWaterDimens.bottleWidth, MonoWaterDimens.bottleHeight),
        )
    }
}
