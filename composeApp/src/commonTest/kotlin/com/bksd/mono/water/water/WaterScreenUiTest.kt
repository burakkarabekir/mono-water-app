package com.bksd.mono.water.water

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import com.bksd.mono.water.domain.sceneFor
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class WaterScreenUiTest {
    private fun ComposeUiTest.show(
        state: WaterUiState,
        reduceMotion: Boolean = true,
        nativeBlur: Boolean = true,
    ) {
        setContent {
            CompositionLocalProvider(LocalNativeBlur provides nativeBlur) {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = reduceMotion) {
                    Box(modifier = Modifier.requiredSize(390.dp, 844.dp).testTag("frame")) {
                        WaterScreen(state = state, onIntent = {})
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.framePixels(): List<Int> {
        val pixels = onNodeWithTag("frame").captureToImage().toPixelMap()
        return pixels.buffer.toList()
    }

    @Test
    fun `first launch shows the orb and no day counter`() =
        runComposeUiTest {
            show(WaterUiState(showHint = true))
            onNodeWithContentDescription("Add 250 ml").assertIsDisplayed()
            onAllNodes(hasContentDescription("days logged", substring = true)).assertCountEquals(0)
        }

    @Test
    fun `a day count shows the counter`() =
        runComposeUiTest {
            show(WaterUiState(dayCount = 12))
            onNodeWithContentDescription("12 days logged").assertIsDisplayed()
        }

    @Test
    fun `arrows carry their labels`() =
        runComposeUiTest {
            show(WaterUiState())
            onNodeWithContentDescription("Increase by 50 ml").assertIsDisplayed()
            onNodeWithContentDescription("Decrease by 50 ml").assertIsDisplayed()
        }

    @Test
    fun `each feedback shows its text`() =
        runComposeUiTest {
            show(WaterUiState(feedback = WaterFeedback.Added(250)))
            onNodeWithText("Added 250 ml").assertIsDisplayed()
            onNodeWithText("Undo").assertIsDisplayed()
        }

    @Test
    fun `a failed save offers no undo`() =
        runComposeUiTest {
            show(WaterUiState(feedback = WaterFeedback.SaveFailed))
            onNodeWithText("Couldn’t save. Try again.").assertIsDisplayed()
            onAllNodes(
                androidx.compose.ui.test
                    .hasText("Undo"),
            ).assertCountEquals(0)
        }

    @Test
    fun `the scene and the hint ring are hidden from accessibility`() =
        runComposeUiTest {
            show(WaterUiState(showHint = true))
            onAllNodes(hasContentDescription("TAP TO ADD", substring = true)).assertCountEquals(0)
        }

    @Test
    fun `the hint ring stands still with reduced motion`() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            show(WaterUiState(showHint = true), reduceMotion = true)
            mainClock.advanceTimeBy(100)
            val before = framePixels()
            mainClock.advanceTimeBy(5_000)
            assertThat(framePixels()).isEqualTo(before)
        }

    @Test
    fun `the hint ring turns otherwise`() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            show(WaterUiState(showHint = true), reduceMotion = false)
            mainClock.advanceTimeBy(1_000)
            val before = framePixels()
            mainClock.advanceTimeBy(5_000)
            assertThat(framePixels()).isNotEqualTo(before)
        }

    @Test
    fun `a hidden hint ring is not drawn`() =
        runComposeUiTest {
            show(WaterUiState(showHint = true))
            val withHint = framePixels()
            show(WaterUiState(showHint = false))
            waitForIdle()
            assertThat(framePixels()).isNotEqualTo(withHint)
        }

    @Test
    fun `large system text leaves the orb and the counter at their sizes`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                    ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                        Box(modifier = Modifier.requiredSize(390.dp, 760.dp)) {
                            WaterScreen(state = WaterUiState(amountMl = 500, dayCount = 365), onIntent = {})
                        }
                    }
                }
            }
            onNodeWithContentDescription("Add 500 ml").assertWidthIsEqualTo(116.dp).assertHeightIsEqualTo(116.dp)
            onNodeWithContentDescription("365 days logged").assertWidthIsEqualTo(44.dp).assertHeightIsEqualTo(44.dp)
        }

    @Test
    fun `the bottle is a button that reads today's total`() =
        runComposeUiTest {
            show(WaterUiState(totalMl = 1_250))
            onNodeWithContentDescription("Today: 1,250 ml").assertIsDisplayed()
        }

    @Test
    fun `pressing the bottle reports a press and a release`() =
        runComposeUiTest {
            val intents = mutableListOf<WaterIntent>()
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                    Box(modifier = Modifier.requiredSize(390.dp, 844.dp)) {
                        WaterScreen(state = WaterUiState(), onIntent = { intents += it })
                    }
                }
            }
            onNodeWithContentDescription("Today: 0 ml").performTouchInput { down(center) }
            assertThat(intents).containsExactly(WaterIntent.BottlePressed)
            onNodeWithContentDescription("Today: 0 ml").performTouchInput { up() }
            assertThat(intents).containsExactly(WaterIntent.BottlePressed, WaterIntent.BottleReleased)
        }

    @Test
    fun `activating the bottle from a screen reader asks for the scale`() =
        runComposeUiTest {
            val intents = mutableListOf<WaterIntent>()
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                    Box(modifier = Modifier.requiredSize(390.dp, 844.dp)) {
                        WaterScreen(state = WaterUiState(), onIntent = { intents += it })
                    }
                }
            }
            onNodeWithContentDescription("Today: 0 ml").performSemanticsAction(SemanticsActions.OnClick)
            assertThat(intents).containsExactly(WaterIntent.BottleActivated)
        }

    @Test
    fun `with two bottles the button covers both`() =
        runComposeUiTest {
            show(WaterUiState(totalMl = 2_750, scene = sceneFor(2_750)))
            onNodeWithContentDescription("Today: 2,750 ml").assertWidthIsEqualTo(326.4.dp)
        }

    @Test
    fun `a visible scale is drawn and a hidden one is not`() =
        runComposeUiTest {
            show(WaterUiState(totalMl = 750, scene = sceneFor(2_000)))
            val hidden = framePixels()
            show(WaterUiState(totalMl = 750, scene = sceneFor(2_000), scaleVisible = true))
            waitForIdle()
            assertThat(framePixels()).isNotEqualTo(hidden)
        }

    @Test
    fun `one day reads in the singular`() =
        runComposeUiTest {
            show(WaterUiState(dayCount = 1))
            onNodeWithContentDescription("1 day logged").assertIsDisplayed()
        }

    @Test
    fun `enter on the focused orb activates it`() =
        runComposeUiTest {
            val intents = mutableListOf<WaterIntent>()
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                    Box(modifier = Modifier.requiredSize(390.dp, 844.dp)) {
                        WaterScreen(state = WaterUiState(), onIntent = { intents += it })
                    }
                }
            }
            onNodeWithContentDescription("Add 250 ml").requestFocus()
            onNodeWithContentDescription("Add 250 ml").performKeyInput { pressKey(Key.Enter) }
            assertThat(intents).containsExactly(WaterIntent.Activate)
        }

    @Test
    fun `the orb shows a ring only while it has keyboard focus`() =
        runComposeUiTest {
            show(WaterUiState())
            waitForIdle()
            val before = framePixels()
            onNodeWithContentDescription("Add 250 ml").requestFocus()
            waitForIdle()
            assertThat(framePixels()).isNotEqualTo(before)
        }

    @Test
    fun `the orb offers increase and decrease as its own actions`() =
        runComposeUiTest {
            val intents = mutableListOf<WaterIntent>()
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                    Box(modifier = Modifier.requiredSize(390.dp, 844.dp)) {
                        WaterScreen(state = WaterUiState(), onIntent = { intents += it })
                    }
                }
            }
            val actions =
                onNodeWithContentDescription("Add 250 ml")
                    .fetchSemanticsNode()
                    .config[SemanticsActions.CustomActions]
            assertThat(actions.map { it.label }).containsExactly("Increase by 50 ml", "Decrease by 50 ml")
            actions.first().action()
            assertThat(intents).containsExactly(WaterIntent.Increase)
        }

    @Test
    fun `the orb's waves move`() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            show(WaterUiState(), reduceMotion = false)
            mainClock.advanceTimeBy(1_000)
            val before = framePixels()
            mainClock.advanceTimeBy(700)
            assertThat(framePixels()).isNotEqualTo(before)
        }

    @Test
    fun `with reduced motion the orb's water is still`() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            show(WaterUiState(sloshToken = 0), reduceMotion = true)
            mainClock.advanceTimeBy(1_000)
            val before = framePixels()
            show(WaterUiState(sloshToken = 1), reduceMotion = true)
            mainClock.advanceTimeBy(700)
            assertThat(framePixels()).isEqualTo(before)
        }

    @Test
    fun `no water is drawn at level zero`() =
        runComposeUiTest {
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                    Box(modifier = Modifier.requiredSize(116.dp, 116.dp).testTag("frame")) {
                        OrbWater(fraction = 0f, pouring = false, rocking = false, sloshToken = 0, fullHeight = 114.dp)
                    }
                }
            }
            waitForIdle()
            assertThat(framePixels().toSet().size).isEqualTo(1)
        }

    @Test
    fun `water is drawn with a wavy surface above level zero`() =
        runComposeUiTest {
            setContent {
                ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                    Box(modifier = Modifier.requiredSize(116.dp, 116.dp).testTag("frame")) {
                        OrbWater(fraction = 0.5f, pouring = false, rocking = false, sloshToken = 0, fullHeight = 114.dp)
                    }
                }
            }
            waitForIdle()
            val image = onNodeWithTag("frame").captureToImage().toPixelMap()
            val firstWaterRow = { x: Int -> (0 until image.height).first { y -> image[x, y] != image[0, 0] } }
            assertThat(firstWaterRow(image.width / 4)).isNotEqualTo(firstWaterRow(image.width * 3 / 4 - 1))
        }

    @Test
    fun `without native blur a sharp scene is drawn as with it`() =
        runComposeUiTest {
            show(WaterUiState(sceneSharp = true, totalMl = 750, scene = sceneFor(750)))
            waitForIdle()
            val native = framePixels()
            show(WaterUiState(sceneSharp = true, totalMl = 750, scene = sceneFor(750)), nativeBlur = false)
            waitForIdle()
            assertThat(framePixels()).isEqualTo(native)
        }

    @Test
    fun `without native blur a finished day is drawn as with it`() =
        runComposeUiTest {
            show(WaterUiState(totalMl = 2_000, scene = sceneFor(2_000)))
            waitForIdle()
            val native = framePixels()
            show(WaterUiState(totalMl = 2_000, scene = sceneFor(2_000)), nativeBlur = false)
            waitForIdle()
            assertThat(framePixels()).isEqualTo(native)
        }

    @Test
    fun `the info icon opens the privacy policy`() =
        runComposeUiTest {
            val opened = mutableListOf<String>()
            val uriHandler =
                object : UriHandler {
                    override fun openUri(uri: String) {
                        opened += uri
                    }
                }
            setContent {
                CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                    ProvideMonoWaterTheme(useDark = false) {
                        Box(modifier = Modifier.requiredSize(390.dp, 844.dp)) {
                            WaterScreen(state = WaterUiState(), onIntent = {})
                        }
                    }
                }
            }
            onNodeWithContentDescription("Privacy policy").assertIsDisplayed().performClick()
            assertThat(opened).containsExactly("https://burakkarabekir.github.io/water-legal/")
        }
}
