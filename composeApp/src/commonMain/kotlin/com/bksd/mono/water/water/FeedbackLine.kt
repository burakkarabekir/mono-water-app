package com.bksd.mono.water.water

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.feedback_added
import com.bksd.mono.water.resources.feedback_day_reset
import com.bksd.mono.water.resources.feedback_release_then_reset
import com.bksd.mono.water.resources.feedback_release_to_add
import com.bksd.mono.water.resources.feedback_release_to_set
import com.bksd.mono.water.resources.feedback_save_failed
import com.bksd.mono.water.resources.feedback_tap_to_reset
import com.bksd.mono.water.resources.feedback_undo
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import org.jetbrains.compose.resources.stringResource

private const val FADE_IN_MILLIS = 200
private const val FADE_OUT_MILLIS = 300

@Composable
fun FeedbackLine(
    feedback: WaterFeedback,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = Tokens.reduceMotion
    val scaledLine =
        with(LocalDensity.current) {
            Tokens.typography.bodyMedium.lineHeight
                .toDp()
        }
    val lineHeight = max(MonoWaterDimens.feedbackHeight, scaledLine)
    var shown by remember { mutableStateOf(feedback) }
    val alpha = remember { Animatable(if (feedback == WaterFeedback.None) 0f else 1f) }
    LaunchedEffect(feedback, reduceMotion) {
        if (reduceMotion) {
            shown = feedback
            alpha.snapTo(if (feedback == WaterFeedback.None) 0f else 1f)
        } else {
            if (shown != feedback && shown != WaterFeedback.None) alpha.animateTo(0f, tween(FADE_OUT_MILLIS))
            shown = feedback
            if (feedback != WaterFeedback.None) alpha.animateTo(1f, tween(FADE_IN_MILLIS))
        }
    }
    Box(
        modifier =
            modifier
                .height(lineHeight)
                .graphicsLayer { this.alpha = alpha.value }
                .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center,
    ) {
        val current = shown
        val text =
            when (current) {
                WaterFeedback.None -> ""
                WaterFeedback.ReleaseToSet -> stringResource(Res.string.feedback_release_to_set)
                WaterFeedback.ReleaseToAdd -> stringResource(Res.string.feedback_release_to_add)
                is WaterFeedback.Added -> stringResource(Res.string.feedback_added, current.amountMl)
                WaterFeedback.SaveFailed -> stringResource(Res.string.feedback_save_failed)
                WaterFeedback.TapToReset -> stringResource(Res.string.feedback_tap_to_reset)
                WaterFeedback.ReleaseThenReset -> stringResource(Res.string.feedback_release_then_reset)
                WaterFeedback.DayReset -> stringResource(Res.string.feedback_day_reset)
            }
        if (text.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = text,
                    style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (current is WaterFeedback.Added || current == WaterFeedback.DayReset) {
                    Box(
                        modifier =
                            Modifier
                                .wrapContentHeight(unbounded = true)
                                .requiredHeight(MonoWaterDimens.arrowTarget)
                                .focusRing(RoundedCornerShape(8.dp))
                                .clickable(
                                    interactionSource = null,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = onUndo,
                                ).padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = stringResource(Res.string.feedback_undo),
                            style =
                                Tokens.typography.bodyMedium.copy(
                                    color = LocalMonoWaterColors.current.accentText,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun FeedbackLinePreview() {
    ProvideMonoWaterTheme(useDark = false) {
        FeedbackLine(feedback = WaterFeedback.Added(250), onUndo = {}, modifier = Modifier.width(204.dp))
    }
}
