package com.bksd.mono.water.water

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.components.GlassSurface
import com.bksd.design.tokens.GlassTokens
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.domain.formatAmount
import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.hint_ring
import com.bksd.mono.water.resources.orb_add
import com.bksd.mono.water.resources.orb_decrease
import com.bksd.mono.water.resources.orb_increase
import com.bksd.mono.water.resources.orb_reset
import com.bksd.mono.water.resources.unit_ml
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import org.jetbrains.compose.resources.stringResource

private const val FULL_AMOUNT_ML = 500f
private const val ARROW_CENTRE_FROM_EDGE = 32
private const val ARROW_FADE_MILLIS = 160
private const val HINT_FADE_MILLIS = 300

@Composable
fun Orb(
    shownAmountMl: Int,
    selectedAmountMl: Int,
    showHint: Boolean,
    mode: OrbMode,
    showArrows: Boolean,
    atReset: Boolean,
    onIntent: (WaterIntent) -> Unit,
    modifier: Modifier = Modifier,
    glowToken: Int = 0,
    glowAtPeak: Boolean = false,
    sloshToken: Int = 0,
) {
    val colors = LocalMonoWaterColors.current
    val dimens = MonoWaterDimens
    val glass =
        remember(colors) {
            GlassTokens(
                tint = colors.orbGlassFill,
                blurRadius = dimens.orbBlur,
                edgeHighlight = colors.orbGlassBorder,
                edgeShade = colors.orbGlassBorder,
            )
        }
    val reduceMotion = Tokens.reduceMotion
    val orbScale by animateFloatAsState(
        targetValue =
            when (mode) {
                OrbMode.Rest -> 1f
                OrbMode.Pressed -> 0.97f
                OrbMode.Dragging -> 1.04f
                OrbMode.Pouring -> 1.06f
            },
        animationSpec = Tokens.motion.defaultSpatial.spec(),
    )
    val arrowAlpha by animateFloatAsState(
        targetValue = if (showArrows) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(ARROW_FADE_MILLIS),
    )
    val hintAlpha by animateFloatAsState(
        targetValue = if (showHint) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(HINT_FADE_MILLIS),
    )
    val increaseLabel = stringResource(Res.string.orb_increase)
    val decreaseLabel = stringResource(Res.string.orb_decrease)
    val addLabel =
        if (atReset) stringResource(Res.string.orb_reset) else stringResource(Res.string.orb_add, selectedAmountMl)
    val glowAlpha = rememberGlowAlpha(glowToken, glowAtPeak)
    val arrowOffset = ARROW_CENTRE_FROM_EDGE.dp - dimens.arrowTarget / 2
    Box(
        modifier =
            modifier
                .size(dimens.orbSize)
                .graphicsLayer {
                    scaleX = orbScale
                    scaleY = orbScale
                }.firstGlassGlow(
                    alpha = glowAlpha,
                    halo = colors.orbHalo,
                    haloWidth = 6.dp,
                    glow = colors.orbGlow,
                    glowBlur = 40.dp,
                    glowSpread = 10.dp,
                ).drawBehind {
                    val shadowCentre = Offset(center.x, center.y + 24.dp.toPx())
                    val shadowRadius = size.minDimension / 2 + 14.dp.toPx()
                    val outline = Path().apply { addOval(Rect(Offset.Zero, size)) }
                    clipPath(path = outline, clipOp = ClipOp.Difference) {
                        drawCircle(
                            brush =
                                Brush.radialGradient(
                                    0f to colors.orbShadow,
                                    0.55f to colors.orbShadow.copy(alpha = colors.orbShadow.alpha * 0.6f),
                                    1f to Color.Transparent,
                                    center = shadowCentre,
                                    radius = shadowRadius,
                                ),
                            radius = shadowRadius,
                            center = shadowCentre,
                        )
                    }
                }.border(width = dimens.orbRingWidth, color = colors.orbRing, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        GlassSurface(
            modifier =
                Modifier
                    .size(dimens.orbInnerSize)
                    .border(width = 1.dp, color = colors.orbGlassBorder, shape = CircleShape)
                    .focusRing(CircleShape)
                    .keyActivation { onIntent(WaterIntent.Activate) }
                    .orbGestures(onIntent)
                    .clearAndSetSemantics {
                        contentDescription = addLabel
                        role = Role.Button
                        customActions =
                            listOf(
                                CustomAccessibilityAction(increaseLabel) {
                                    onIntent(WaterIntent.Increase)
                                    true
                                },
                                CustomAccessibilityAction(decreaseLabel) {
                                    onIntent(WaterIntent.Decrease)
                                    true
                                },
                            )
                        onClick {
                            onIntent(WaterIntent.Activate)
                            true
                        }
                    },
            shape = CircleShape,
            rim = false,
            glass = glass,
        ) {
            OrbWater(
                fraction = (shownAmountMl / FULL_AMOUNT_ML).coerceIn(0f, 1f),
                pouring = mode == OrbMode.Pouring,
                rocking = mode == OrbMode.Pouring || mode == OrbMode.Dragging,
                sloshToken = sloshToken,
                fullHeight = dimens.orbWaterFullHeight,
            )
            Box(
                modifier =
                    Modifier.fillMaxSize().drawBehind {
                        val shine = Size(size.width * 0.42f, size.height * 0.24f)
                        val topLeft = Offset(size.width * 0.14f, size.height * 0.09f)
                        rotate(
                            degrees = -28f,
                            pivot = Offset(topLeft.x + shine.width / 2, topLeft.y + shine.height / 2),
                        ) {
                            drawOval(
                                brush =
                                    Brush.verticalGradient(
                                        listOf(colors.orbShine, Color.Transparent),
                                        startY = topLeft.y,
                                        endY = topLeft.y + shine.height,
                                    ),
                                topLeft = topLeft,
                                size = shine,
                            )
                        }
                    },
            )
            CappedFontScale(max = MonoWaterDimens.ORB_MAX_FONT_SCALE) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (atReset) 4.dp else 0.dp),
                ) {
                    if (atReset) {
                        ResetIcon()
                        BasicText(
                            text = stringResource(Res.string.orb_reset),
                            style =
                                Tokens.typography.labelMedium.copy(
                                    color = Tokens.colors.onBackground,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                        )
                    } else {
                        BasicText(
                            text = formatAmount(shownAmountMl),
                            style = Tokens.typography.headlineLarge.copy(color = Tokens.colors.onBackground),
                        )
                        BasicText(
                            text = stringResource(Res.string.unit_ml),
                            style = Tokens.typography.labelMedium.copy(color = Tokens.colors.onBackground),
                        )
                    }
                }
            }
        }
        OrbArrow(
            up = true,
            onClick = { onIntent(WaterIntent.Increase) },
            modifier = Modifier.align(Alignment.TopCenter).offset(y = arrowOffset).graphicsLayer { alpha = arrowAlpha },
            enabled = showArrows,
        )
        OrbArrow(
            up = false,
            onClick = { onIntent(WaterIntent.Decrease) },
            modifier =
                Modifier.align(Alignment.BottomCenter).offset(y = -arrowOffset).graphicsLayer { alpha = arrowAlpha },
            enabled = showArrows,
        )
        if (hintAlpha > 0f) {
            HintRing(
                text = stringResource(Res.string.hint_ring),
                turning = true,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = hintAlpha },
            )
        }
    }
}

@Preview
@Composable
private fun OrbPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(
            modifier = Modifier.size(220.dp).background(Tokens.colors.background),
            contentAlignment = Alignment.Center,
        ) {
            Orb(
                shownAmountMl = 250,
                selectedAmountMl = 250,
                showHint = true,
                mode = OrbMode.Rest,
                showArrows = true,
                atReset = false,
                onIntent = {},
            )
        }
    }
}
