package com.bksd.mono.water.water

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.bksd.components.LocalGlassBackdrop
import com.bksd.components.rememberGlassBackdropState
import com.bksd.mono.water.domain.EMPTY_BLUR
import com.bksd.mono.water.domain.fillFor
import com.bksd.mono.water.domain.groupThousands
import com.bksd.mono.water.domain.scaleFor
import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.amount_ml
import com.bksd.mono.water.resources.scale_litres
import com.bksd.mono.water.resources.thousands_separator
import com.bksd.mono.water.resources.today_total
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun WaterScreen(
    state: WaterUiState,
    onIntent: (WaterIntent) -> Unit,
    modifier: Modifier = Modifier,
    glowAtPeak: Boolean = false,
    fold: TabletopFold? = null,
) {
    val backdrop = rememberGlassBackdropState()
    val direction = LocalLayoutDirection.current
    val safe = WindowInsets.safeDrawing.asPaddingValues()
    val insets =
        WaterInsets(
            top = safe.calculateTopPadding(),
            bottom = safe.calculateBottomPadding(),
            start = safe.calculateStartPadding(direction),
            end = safe.calculateEndPadding(direction),
        )
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val window = DpSize(maxWidth, maxHeight)
        val layout = remember(window, insets, fold) { waterLayout(window, insets, fold) }
        val dimens = MonoWaterDimens
        val twoBottles = state.scene.bottleCount == 2
        val reading = remember(state.totalMl) { scaleFor(state.totalMl) }
        val fill = remember(state.fillMl) { fillFor(state.fillMl) }
        val totalText =
            stringResource(
                Res.string.amount_ml,
                groupThousands(state.totalMl, stringResource(Res.string.thousands_separator)),
            )
        val scale =
            ScaleDisplay(
                visible = state.scaleVisible,
                onSecondBottle = reading.onSecondBottle,
                fraction = reading.fraction,
                totalText = totalText,
                lowerLabel = stringResource(Res.string.scale_litres, reading.lowerLabelLitres),
                upperLabel = stringResource(Res.string.scale_litres, reading.upperLabelLitres),
            )
        BottleScene(
            roomBlur = state.scene.roomBlur,
            firstBottleBlur = state.scene.firstBottleBlur,
            secondBottleBlur = state.scene.secondBottleBlur ?: EMPTY_BLUR,
            sharp = state.sceneSharp,
            twoBottles = twoBottles,
            single = layout.single,
            pairFirst = layout.pairFirst,
            pairSecond = layout.pairSecond,
            pairOffstage = layout.pairOffstage,
            floorY = layout.floorY,
            backdrop = backdrop,
            bubbles = state.bubbles,
            capPose = state.capPose,
            capOnSecond = state.capOnSecond,
            scale = scale,
            scaleEndLimit = layout.scaleEndLimit,
            firstFill = fill.first,
            secondFill = fill.second,
            fastFill = state.orbMode == OrbMode.Pouring,
        )
        val firstBottle = if (twoBottles) layout.pairFirst else layout.single
        val lastBottle = if (twoBottles) layout.pairSecond else layout.single
        val bottlesLeft = firstBottle.baseCenter.x - dimens.bottleWidth * firstBottle.scale / 2
        val bottlesRight = lastBottle.baseCenter.x + dimens.bottleWidth * lastBottle.scale / 2
        BottleButton(
            label = stringResource(Res.string.today_total, totalText),
            onIntent = onIntent,
            modifier =
                Modifier
                    .offset(
                        x = bottlesLeft,
                        y = firstBottle.baseCenter.y - dimens.bottleBaseY * firstBottle.scale,
                    ).size(bottlesRight - bottlesLeft, dimens.bottleHeight * firstBottle.scale),
        )
        CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
            if (state.dayCount != null) {
                DayCounter(
                    count = state.dayCount,
                    modifier = Modifier.offset(x = layout.counterTopLeft.x, y = layout.counterTopLeft.y),
                    glowToken = state.glowToken,
                    glowAtPeak = glowAtPeak,
                    prompting = state.reminderPrompt,
                    onClick = { onIntent(WaterIntent.ReminderPromptTapped) },
                )
            }
            Orb(
                shownAmountMl = state.shownAmountMl,
                selectedAmountMl = state.amountMl,
                showHint = state.showHint,
                mode = state.orbMode,
                showArrows = state.showArrows,
                atReset = state.atReset,
                onIntent = onIntent,
                modifier = Modifier.offset(x = layout.orbTopLeft.x, y = layout.orbTopLeft.y),
                glowToken = state.glowToken,
                glowAtPeak = glowAtPeak,
                sloshToken = state.sloshToken,
            )
            val feedbackWidth = minOf(maxWidth - dimens.contentSide * 2, FeedbackMaxWidth).coerceAtLeast(dimens.orbSize)
            val feedbackLeft =
                (layout.orbTopLeft.x + dimens.orbSize / 2 - feedbackWidth / 2)
                    .coerceIn(0.dp, (maxWidth - feedbackWidth).coerceAtLeast(0.dp))
            FeedbackLine(
                feedback = state.feedback,
                onUndo = { onIntent(WaterIntent.Undo) },
                modifier =
                    Modifier
                        .offset(
                            x = feedbackLeft,
                            y = layout.orbTopLeft.y + dimens.orbSize + dimens.orbFeedbackGap,
                        ).width(feedbackWidth),
            )
        }
        PrivacyButton(modifier = Modifier.offset(x = layout.privacyTopLeft.x, y = layout.privacyTopLeft.y))
    }
}

private val FeedbackMaxWidth = 342.dp

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun WaterScreenPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        WaterScreen(state = WaterUiState(dayCount = 12, showHint = true), onIntent = {})
    }
}
