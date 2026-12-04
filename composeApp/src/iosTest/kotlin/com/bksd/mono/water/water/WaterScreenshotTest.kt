package com.bksd.mono.water.water

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.domain.sceneFor
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import com.bksd.mono.water.theme.outfitFontFamily
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class WaterScreenshotTest {
    private fun ComposeUiTest.captureScreen(
        name: String,
        width: Int,
        height: Int,
        useDark: Boolean = false,
        state: WaterUiState = WaterUiState(showHint = true),
        glowAtPeak: Boolean = false,
        reduceMotion: Boolean = true,
        fold: TabletopFold? = null,
    ) {
        setContent {
            ProvideMonoWaterTheme(useDark = useDark, reduceMotion = reduceMotion, fontFamily = outfitFontFamily()) {
                Box(modifier = Modifier.requiredSize(width.dp, height.dp).testTag("frame")) {
                    WaterScreen(state = state, onIntent = {}, glowAtPeak = glowAtPeak, fold = fold)
                }
            }
        }
        waitForIdle()
        onNodeWithTag("frame").captureRoboImage(this, filePath = "$name.png")
    }

    @Test
    fun firstLaunchLight() = runComposeUiTest { captureScreen("first_launch_light", 390, 844) }

    @Test
    fun firstLaunchDark() = runComposeUiTest { captureScreen("first_launch_dark", 390, 844, useDark = true) }

    @Test
    fun withCounterLight() =
        runComposeUiTest {
            captureScreen(
                "with_counter_light",
                390,
                844,
                state = WaterUiState(dayCount = 12, showHint = true),
            )
        }

    @Test
    fun withCounterDark() =
        runComposeUiTest {
            captureScreen(
                "with_counter_dark",
                390,
                844,
                useDark = true,
                state = WaterUiState(dayCount = 12, showHint = true),
            )
        }

    @Test
    fun shortLandscape() =
        runComposeUiTest {
            captureScreen(
                "short_landscape",
                844,
                390,
                state = WaterUiState(dayCount = 12, showHint = true),
            )
        }

    @Test
    fun shortFlipCover() =
        runComposeUiTest {
            captureScreen(
                "short_flip_cover",
                300,
                310,
                state = WaterUiState(dayCount = 12, showHint = true),
            )
        }

    @Test
    fun tabletopHalfFolded() =
        runComposeUiTest {
            captureScreen(
                "tabletop_half_folded",
                841,
                673,
                state =
                    WaterUiState(
                        dayCount = 12,
                        totalMl = 750,
                        scene = sceneFor(750),
                        scaleVisible = true,
                        sceneSharp = true,
                    ),
                fold = TabletopFold(336.dp, 337.dp),
            )
        }

    @Test
    fun wideUnfolded() =
        runComposeUiTest {
            captureScreen(
                "wide_unfolded",
                840,
                900,
                state = WaterUiState(dayCount = 12, showHint = true),
            )
        }

    @Test
    fun sharpScene() =
        runComposeUiTest {
            captureScreen(
                "sharp_scene_light",
                390,
                844,
                state = WaterUiState(scene = sceneFor(2_000), fillMl = 2_000, showHint = true),
            )
        }

    @Test
    fun sharpSceneDark() =
        runComposeUiTest {
            captureScreen(
                "sharp_scene_dark",
                390,
                844,
                useDark = true,
                state = WaterUiState(scene = sceneFor(2_000), fillMl = 2_000, showHint = true),
            )
        }

    @Test
    fun dayCounters() =
        runComposeUiTest {
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true, fontFamily = outfitFontFamily()) {
                    Row(
                        modifier = Modifier.testTag("frame").background(Tokens.colors.background).padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DayCounter(count = 7)
                        DayCounter(count = 12)
                        DayCounter(count = 365)
                    }
                }
            }
            waitForIdle()
            onNodeWithTag("frame").captureRoboImage(this, filePath = "day_counters.png")
        }

    @Test
    fun turkishHintRing() =
        runComposeUiTest {
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true, fontFamily = outfitFontFamily()) {
                    Box(
                        modifier = Modifier.testTag("frame").size(200.dp).background(Tokens.colors.background),
                        contentAlignment = Alignment.Center,
                    ) {
                        HintRing(
                            text = "DOKUN EKLE · KAYDIR AYARLA · BASILI TUT DOLDUR ·",
                            turning = false,
                            modifier = Modifier.size(MonoWaterDimens.orbSize),
                        )
                    }
                }
            }
            waitForIdle()
            onNodeWithTag("frame").captureRoboImage(this, filePath = "hint_ring_turkish.png")
        }

    @Test
    fun draggingLight() = runComposeUiTest { captureScreen("dragging_light", 390, 844, state = Dragging) }

    @Test
    fun draggingDark() = runComposeUiTest { captureScreen("dragging_dark", 390, 844, useDark = true, state = Dragging) }

    @Test
    fun pouringLight() = runComposeUiTest { captureScreen("pouring_light", 390, 844, state = Pouring) }

    @Test
    fun pouringDark() = runComposeUiTest { captureScreen("pouring_dark", 390, 844, useDark = true, state = Pouring) }

    @Test
    fun addedLight() = runComposeUiTest { captureScreen("added_light", 390, 844, state = Added) }

    @Test
    fun addedDark() = runComposeUiTest { captureScreen("added_dark", 390, 844, useDark = true, state = Added) }

    @Test
    fun partwayLight() = runComposeUiTest { captureScreen("partway_light", 390, 844, state = progress(750)) }

    @Test
    fun partwayDark() =
        runComposeUiTest { captureScreen("partway_dark", 390, 844, useDark = true, state = progress(750)) }

    @Test
    fun twoBottlesLight() = runComposeUiTest { captureScreen("two_bottles_light", 390, 844, state = progress(2_500)) }

    @Test
    fun twoBottlesDark() =
        runComposeUiTest { captureScreen("two_bottles_dark", 390, 844, useDark = true, state = progress(2_500)) }

    @Test
    fun twoSharpBottlesLight() =
        runComposeUiTest { captureScreen("two_sharp_bottles_light", 390, 844, state = progress(4_000)) }

    @Test
    fun twoSharpBottlesDark() =
        runComposeUiTest {
            captureScreen("two_sharp_bottles_dark", 390, 844, useDark = true, state = progress(4_000))
        }

    @Test
    fun twoBottlesShort() = runComposeUiTest { captureScreen("two_bottles_short", 844, 390, state = progress(4_000)) }

    @Test
    fun twoBottlesFlipCover() =
        runComposeUiTest { captureScreen("two_bottles_flip_cover", 300, 310, state = progress(4_000)) }

    @Test
    fun twoBottlesWide() = runComposeUiTest { captureScreen("two_bottles_wide", 840, 900, state = progress(4_000)) }

    @Test
    fun firstGlassLight() =
        runComposeUiTest {
            captureScreen("first_glass_light", 390, 844, state = FirstGlass, glowAtPeak = true)
        }

    @Test
    fun firstGlassDark() =
        runComposeUiTest {
            captureScreen("first_glass_dark", 390, 844, useDark = true, state = FirstGlass, glowAtPeak = true)
        }

    @Test
    fun pouringCapOffLight() =
        runComposeUiTest {
            captureScreen(
                "pouring_cap_off_light",
                390,
                844,
                state = PouringCapOff,
                reduceMotion = false,
            )
        }

    @Test
    fun pouringCapOffDark() =
        runComposeUiTest {
            captureScreen(
                "pouring_cap_off_dark",
                390,
                844,
                useDark = true,
                state = PouringCapOff,
                reduceMotion = false,
            )
        }

    @Test
    fun pouringCapRaised() =
        runComposeUiTest {
            captureScreen(
                "pouring_cap_raised",
                390,
                844,
                state = PouringCapOff.copy(capPose = CapPose.Raised),
                reduceMotion = false,
            )
        }

    @Test
    fun pouringTwoBottles() =
        runComposeUiTest {
            captureScreen(
                "pouring_two_bottles",
                390,
                844,
                state = PouringCapOff.copy(scene = sceneFor(2_500), fillMl = 2_500, capOnSecond = true),
                reduceMotion = false,
            )
        }

    @Test
    fun pouringCalm() = runComposeUiTest { captureScreen("pouring_reduced_motion", 390, 844, state = PouringCapOff) }

    @Test
    fun reminderPromptLight() =
        runComposeUiTest {
            captureScreen(
                "reminder_prompt_light",
                390,
                844,
                state = progress(250).copy(reminderPrompt = true),
            )
        }

    @Test
    fun reminderPromptDark() =
        runComposeUiTest {
            captureScreen(
                "reminder_prompt_dark",
                390,
                844,
                useDark = true,
                state = progress(250).copy(reminderPrompt = true),
            )
        }

    @Test
    fun resetStopLight() = runComposeUiTest { captureScreen("reset_stop_light", 390, 844, state = ResetStop) }

    @Test
    fun resetStopDark() =
        runComposeUiTest { captureScreen("reset_stop_dark", 390, 844, useDark = true, state = ResetStop) }

    @Test
    fun largeText() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                    ProvideMonoWaterTheme(useDark = false, reduceMotion = true, fontFamily = outfitFontFamily()) {
                        Box(modifier = Modifier.requiredSize(390.dp, 760.dp).testTag("frame")) {
                            WaterScreen(
                                state =
                                    WaterUiState(
                                        amountMl = 500,
                                        dayCount = 365,
                                        scene = sceneFor(750),
                                        fillMl = 750,
                                        feedback = WaterFeedback.Added(500),
                                    ),
                                onIntent = {},
                            )
                        }
                    }
                }
            }
            waitForIdle()
            onNodeWithTag("frame").captureRoboImage(this, filePath = "large_text_light.png")
        }

    @Test
    fun scaleLight() = runComposeUiTest { captureScreen("scale_light", 390, 844, state = scale(1_250)) }

    @Test
    fun scaleDark() = runComposeUiTest { captureScreen("scale_dark", 390, 844, useDark = true, state = scale(1_250)) }

    @Test
    fun scaleEmptyLight() = runComposeUiTest { captureScreen("scale_empty_light", 390, 844, state = scale(0)) }

    @Test
    fun scaleTwoBottlesLight() =
        runComposeUiTest { captureScreen("scale_two_bottles_light", 390, 844, state = scale(2_750)) }

    @Test
    fun scaleTwoBottlesDark() =
        runComposeUiTest { captureScreen("scale_two_bottles_dark", 390, 844, useDark = true, state = scale(3_000)) }

    @Test
    fun scaleShortLight() = runComposeUiTest { captureScreen("scale_short_light", 844, 390, state = scale(1_750)) }

    private fun scale(totalMl: Int) =
        WaterUiState(
            dayCount = 13,
            scene = sceneFor(totalMl),
            sceneSharp = true,
            totalMl = totalMl,
            scaleVisible = true,
        )

    private fun progress(totalMl: Int) = WaterUiState(dayCount = 13, scene = sceneFor(totalMl), fillMl = totalMl)

    private companion object {
        val FirstGlass =
            WaterUiState(dayCount = 13, scene = sceneFor(250), fillMl = 250, feedback = WaterFeedback.Added(250))
        val Dragging =
            WaterUiState(
                amountMl = 350,
                orbMode = OrbMode.Dragging,
                feedback = WaterFeedback.ReleaseToSet,
            )
        val Pouring =
            WaterUiState(
                shownAmountMl = 180,
                orbMode = OrbMode.Pouring,
                showArrows = false,
                feedback = WaterFeedback.ReleaseToAdd,
            )
        val Added = WaterUiState(feedback = WaterFeedback.Added(250))
        val ResetStop =
            WaterUiState(
                amountMl = 0,
                atReset = true,
                dayCount = 13,
                scene = sceneFor(750),
                fillMl = 750,
                feedback = WaterFeedback.TapToReset,
            )
        val PouringCapOff =
            WaterUiState(
                shownAmountMl = 180,
                orbMode = OrbMode.Pouring,
                showArrows = false,
                dayCount = 13,
                scene = sceneFor(500),
                fillMl = 500,
                capPose = CapPose.Off,
                sceneSharp = true,
                feedback = WaterFeedback.ReleaseToAdd,
            )
    }
}
