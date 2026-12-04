package com.bksd.mono.water.water

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.components.GlassSurface
import com.bksd.design.tokens.GlassTokens
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.days_logged
import com.bksd.mono.water.resources.days_logged_reminder
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import org.jetbrains.compose.resources.pluralStringResource

@Composable
fun DayCounter(
    count: Int,
    modifier: Modifier = Modifier,
    glowToken: Int = 0,
    glowAtPeak: Boolean = false,
    prompting: Boolean = false,
    onClick: () -> Unit = {},
) {
    val colors = LocalMonoWaterColors.current
    val glass =
        remember(colors) {
            GlassTokens(
                tint = colors.counterFill,
                blurRadius = MonoWaterDimens.counterBlur,
                edgeHighlight = colors.counterBorder,
                edgeShade = colors.counterBorder,
            )
        }
    val label =
        pluralStringResource(
            if (prompting) Res.plurals.days_logged_reminder else Res.plurals.days_logged,
            count,
            count,
        )
    val reduceMotion = Tokens.reduceMotion
    val cells = promptCells(sliding = prompting && !reduceMotion)
    val glowAlpha = rememberGlowAlpha(glowToken, glowAtPeak)
    GlassSurface(
        modifier =
            modifier
                .size(MonoWaterDimens.counterSize)
                .firstGlassGlow(
                    alpha = glowAlpha,
                    halo = colors.counterHalo,
                    haloWidth = 5.dp,
                    glow = colors.counterGlow,
                    glowBlur = 26.dp,
                    glowSpread = 6.dp,
                ).border(width = 1.dp, color = colors.counterBorder, shape = CircleShape)
                .focusRing(CircleShape)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    enabled = prompting,
                    role = Role.Button,
                    onClick = onClick,
                ).clearAndSetSemantics {
                    contentDescription = label
                    if (prompting) {
                        role = Role.Button
                        onClick {
                            onClick()
                            true
                        }
                    }
                },
        shape = CircleShape,
        rim = false,
        glass = glass,
    ) {
        if (prompting && reduceMotion) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { BellIcon() }
        } else {
            Column(
                modifier =
                    Modifier
                        .wrapContentHeight(align = Alignment.Top, unbounded = true)
                        .graphicsLayer { translationY = -cells.value * size.height / CELL_COUNT },
            ) {
                CounterCell { CountText(count) }
                if (prompting) {
                    CounterCell { BellIcon() }
                    CounterCell { CountText(count) }
                }
            }
        }
    }
}

@Composable
private fun promptCells(sliding: Boolean): State<Float> {
    if (!sliding) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec =
            infiniteRepeatable(
                animation =
                    keyframes {
                        durationMillis = PROMPT_LOOP_MILLIS
                        0f at 0
                        0f at 4_200 using FastOutSlowInEasing
                        1f at 4_700
                        1f at 9_200 using FastOutSlowInEasing
                        2f at 9_700
                        2f at PROMPT_LOOP_MILLIS
                    },
                repeatMode = RepeatMode.Restart,
            ),
    )
}

@Composable
private fun CounterCell(content: @Composable () -> Unit) {
    Box(modifier = Modifier.size(MonoWaterDimens.counterSize), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun CountText(count: Int) {
    CappedFontScale(max = MonoWaterDimens.COUNTER_MAX_FONT_SCALE) {
        BasicText(
            text = count.toString(),
            style = Tokens.typography.titleMedium.copy(color = Tokens.colors.onBackground),
            maxLines = 1,
        )
    }
}

private const val CELL_COUNT = 3f
private const val PROMPT_LOOP_MILLIS = 10_000

@Preview
@Composable
private fun DayCounterPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(modifier = Modifier.size(80.dp).background(Tokens.colors.background), contentAlignment = Alignment.Center) {
            DayCounter(count = 12)
        }
    }
}
