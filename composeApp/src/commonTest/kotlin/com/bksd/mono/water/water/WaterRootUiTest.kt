package com.bksd.mono.water.water

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.bksd.mono.water.MonoWaterDependencies
import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.FakeEntryStore
import com.bksd.mono.water.domain.FakeReminderScheduler
import com.bksd.mono.water.domain.FakeTodaySource
import com.bksd.mono.water.domain.FakeWaterPrefs
import com.bksd.mono.water.domain.RecordingWaterHaptics
import com.bksd.mono.water.domain.RefreshReminders
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import kotlin.test.Test

private const val WAIT_MILLIS = 5_000L

@OptIn(ExperimentalTestApi::class)
class WaterRootUiTest {
    private val store = FakeEntryStore()
    private val prefs = FakeWaterPrefs()

    private fun ComposeUiTest.show() {
        val dependencies =
            MonoWaterDependencies(
                store,
                prefs,
                FakeTodaySource(),
                RecordingWaterHaptics(),
                RefreshReminders(store, prefs, FakeReminderScheduler()),
            )
        setContent {
            ProvideMonoWaterTheme(useDark = false, reduceMotion = true) {
                Box(modifier = Modifier.requiredSize(390.dp, 844.dp)) {
                    WaterStoreHost(dependencies, permissionAnswers = ReminderPermissionAnswers(), onAskPermission = {})
                }
            }
        }
        waitForIdle()
    }

    private fun ComposeUiTest.awaitText(text: String) {
        waitUntil(timeoutMillis = WAIT_MILLIS) { onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.awaitLabel(label: String) {
        waitUntil(
            timeoutMillis = WAIT_MILLIS,
        ) { onAllNodes(hasContentDescription(label)).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun `a tap logs and undo removes it`() =
        runComposeUiTest {
            show()
            onNodeWithContentDescription("Add 250 ml").performTouchInput { click() }
            awaitText("Added 250 ml")
            assertThat(store.entries.map { it.amountMl to it.source }).containsExactly(250 to EntrySource.Tap)
            onNodeWithText("Undo").performClick()
            waitUntil(timeoutMillis = WAIT_MILLIS) { store.entries.isEmpty() }
            assertThat(store.entries).isEmpty()
        }

    @Test
    fun `swiping up changes the amount and logs nothing`() =
        runComposeUiTest {
            show()
            onNodeWithContentDescription("Add 250 ml").performTouchInput {
                down(center)
                moveBy(
                    androidx.compose.ui.geometry
                        .Offset(0f, -32.dp.toPx()),
                )
            }
            awaitText("Release to set")
            awaitLabel("Add 350 ml")
            onNodeWithContentDescription("Add 350 ml").performTouchInput { up() }
            waitUntil(timeoutMillis = WAIT_MILLIS) { prefs.selectedAmountMl.value == 350 }
            assertThat(store.entries).isEmpty()
        }

    @Test
    fun `holding pours and release logs it`() =
        runComposeUiTest {
            show()
            onNodeWithContentDescription("Add 250 ml").performTouchInput { down(center) }
            awaitText("Release to add")
            onNodeWithContentDescription("Add 250 ml").performTouchInput { up() }
            waitUntil(timeoutMillis = WAIT_MILLIS) { store.entries.isNotEmpty() }
            assertThat(store.entries.map { it.source }).containsExactly(EntrySource.Pour)
        }

    @Test
    fun `arrows step the amount`() =
        runComposeUiTest {
            show()
            onNodeWithContentDescription("Increase by 50 ml").performClick()
            awaitLabel("Add 300 ml")
            onNodeWithContentDescription("Decrease by 50 ml").performClick()
            onNodeWithContentDescription("Decrease by 50 ml").performClick()
            awaitLabel("Add 200 ml")
            onNodeWithContentDescription("Add 200 ml").assertIsDisplayed()
            assertThat(store.entries).isEmpty()
        }
}
