package com.bksd.mono.water.water

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThan
import assertk.assertions.isLessThanOrEqualTo
import com.bksd.mono.water.theme.MonoWaterDimens
import kotlin.test.Test

class WaterLayoutTest {
    private fun layout(
        width: Int,
        height: Int,
        insets: WaterInsets = WaterInsets(),
    ) = waterLayout(DpSize(width.dp, height.dp), insets)

    @Test
    fun `reference frame matches the artboard`() {
        val result = layout(390, 844)
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Tall)
        assertThat(result.bottleScale).isEqualTo(1f)
        assertThat(result.bottleBaseCenter.x).isEqualTo(195.dp)
        assertThat(result.bottleBaseCenter.y).isEqualTo(600.dp)
        assertThat(result.floorY).isEqualTo(548.dp)
        assertThat(result.orbTopLeft.x).isEqualTo(117.dp)
        assertThat(result.orbTopLeft.y).isEqualTo(632.dp)
        assertThat(result.counterTopLeft.x).isEqualTo(322.dp)
        assertThat(result.counterTopLeft.y).isEqualTo(56.dp)
        assertThat(result.privacyTopLeft.x).isEqualTo(24.dp)
        assertThat(result.privacyTopLeft.y).isEqualTo(56.dp)
    }

    @Test
    fun `taller phone keeps the drawn bottle`() {
        val result = layout(412, 915)
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Tall)
        assertThat(result.bottleScale).isEqualTo(1f)
        assertThat(result.orbTopLeft.y).isEqualTo(703.dp)
    }

    @Test
    fun `shorter phone shrinks the bottle to keep the gap`() {
        val result = layout(360, 740)
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Tall)
        assertThat(result.bottleScale).isLessThan(1f)
        assertThat((result.orbTopLeft.y - result.bottleBaseCenter.y).value).isBetween(15.99f, 16.01f)
    }

    @Test
    fun `landscape phone is short with bottle and orb side by side`() {
        val result = layout(844, 390)
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Short)
        val bottleRight = result.bottleBaseCenter.x + MonoWaterDimens.bottleWidth * result.bottleScale / 2
        assertThat(bottleRight).isLessThanOrEqualTo(result.orbTopLeft.x)
        assertOrbInside(result, 844, 390)
    }

    @Test
    fun `flip cover keeps the whole orb and the counter apart`() {
        val result = layout(300, 310)
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Short)
        assertOrbInside(result, 300, 310)
        assertThat(result.orbTopLeft.y).isGreaterThanOrEqualTo(result.counterTopLeft.y + MonoWaterDimens.counterSize)
        val bottleLeft = result.bottleBaseCenter.x - MonoWaterDimens.bottleWidth * result.bottleScale / 2
        assertThat(bottleLeft).isGreaterThanOrEqualTo(0.dp)
    }

    @Test
    fun `unfolded phone centres the drawn composition`() {
        val result = layout(840, 900)
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Tall)
        assertThat(result.bottleScale).isEqualTo(1f)
        assertThat(result.bottleBaseCenter.x).isEqualTo(420.dp)
        assertThat(result.orbTopLeft.x).isEqualTo(342.dp)
    }

    @Test
    fun `large insets push the counter and the orb inward`() {
        val result = layout(390, 844, WaterInsets(top = 59.dp, bottom = 34.dp))
        assertThat(result.counterTopLeft.y).isEqualTo(71.dp)
        assertThat(result.privacyTopLeft.y).isEqualTo(71.dp)
        assertThat(result.orbTopLeft.y).isEqualTo(616.dp)
        assertThat(result.orbTopLeft.y - result.bottleBaseCenter.y).isGreaterThanOrEqualTo(15.9.dp)
    }

    private fun assertOrbInside(
        result: WaterLayout,
        width: Int,
        height: Int,
    ) {
        assertThat(result.orbTopLeft.x).isGreaterThanOrEqualTo(0.dp)
        assertThat(result.orbTopLeft.y).isGreaterThanOrEqualTo(0.dp)
        assertThat(result.orbTopLeft.x + MonoWaterDimens.orbSize).isLessThanOrEqualTo(width.dp)
        assertThat(result.orbTopLeft.y + MonoWaterDimens.orbSize).isLessThanOrEqualTo(height.dp)
    }

    @Test
    fun `two bottles in the reference frame sit 84 either side at 0_72`() {
        val result = layout(390, 844)
        assertThat(result.pairFirst.scale).isEqualTo(0.72f)
        assertThat(result.pairFirst.baseCenter.x).isEqualTo(111.dp)
        assertThat(result.pairSecond.baseCenter.x).isEqualTo(279.dp)
        assertThat(result.pairSecond.baseCenter.y).isEqualTo(600.dp)
        assertThat(result.pairOffstage.baseCenter.x).isEqualTo(455.dp)
    }

    @Test
    fun `two bottles stay inside the bottle area of a short window`() {
        val result = layout(844, 390)
        val half = MonoWaterDimens.bottleWidth * result.pairFirst.scale / 2
        assertThat(result.pairFirst.baseCenter.x - half).isGreaterThanOrEqualTo(0.dp)
        assertThat(result.pairSecond.baseCenter.x + half).isLessThanOrEqualTo(result.orbTopLeft.x)
        assertThat(result.pairFirst.scale).isLessThanOrEqualTo(result.bottleScale * 0.72f + 0.0001f)
    }

    @Test
    fun `two bottles shrink to fit a flip cover`() {
        val result = layout(300, 310)
        val half = MonoWaterDimens.bottleWidth * result.pairSecond.scale / 2
        assertThat(result.pairSecond.baseCenter.x + half).isLessThanOrEqualTo(result.orbTopLeft.x)
        assertThat(result.pairFirst.baseCenter.x - half).isGreaterThanOrEqualTo(0.dp)
    }

    @Test
    fun `two bottles on an unfolded phone keep the drawn spacing`() {
        val result = layout(840, 900)
        assertThat(result.pairFirst.baseCenter.x).isEqualTo(336.dp)
        assertThat(result.pairSecond.baseCenter.x).isEqualTo(504.dp)
    }

    @Test
    fun `marker text may reach the window edge when tall and stops before the orb when short`() {
        assertThat(layout(390, 844).scaleEndLimit).isEqualTo(382.dp)
        val short = layout(844, 390)
        assertThat(short.arrangement).isEqualTo(WaterArrangement.Short)
        assertThat(short.scaleEndLimit).isEqualTo(short.orbTopLeft.x - 8.dp)
    }

    @Test
    fun `half-folded phone puts the bottle above the hinge and the orb below it`() {
        val result = waterLayout(DpSize(841.dp, 673.dp), WaterInsets(), TabletopFold(336.dp, 337.dp))
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Tabletop)
        assertThat(result.bottleBaseCenter.x).isEqualTo(420.5.dp)
        val bottleBottom =
            result.bottleBaseCenter.y +
                (MonoWaterDimens.bottleHeight - MonoWaterDimens.bottleBaseY) * result.bottleScale
        assertThat(bottleBottom).isEqualTo(320.dp)
        assertThat(result.bottleScale).isEqualTo(0.608f)
        assertThat(result.orbTopLeft.x).isEqualTo(342.5.dp)
        assertThat(result.orbTopLeft.y).isGreaterThanOrEqualTo(353.dp)
        val orbBlockBottom =
            result.orbTopLeft.y + MonoWaterDimens.orbSize + MonoWaterDimens.orbFeedbackGap +
                MonoWaterDimens.feedbackHeight
        assertThat(orbBlockBottom).isLessThanOrEqualTo(657.dp)
    }

    @Test
    fun `half-folded flip phone keeps both halves`() {
        val result = waterLayout(DpSize(412.dp, 1_005.dp), WaterInsets(top = 30.dp), TabletopFold(502.dp, 503.dp))
        assertThat(result.arrangement).isEqualTo(WaterArrangement.Tabletop)
        assertThat(result.orbTopLeft.y).isGreaterThanOrEqualTo(519.dp)
        assertThat(result.bottleBaseCenter.y).isLessThan(486.dp)
    }

    @Test
    fun `a hinge too close to an edge is ignored`() {
        val result = waterLayout(DpSize(390.dp, 844.dp), WaterInsets(), TabletopFold(700.dp, 701.dp))
        assertThat(result).isEqualTo(layout(390, 844))
    }

    @Test
    fun `no fold leaves the layout as it was`() {
        assertThat(waterLayout(DpSize(841.dp, 673.dp), WaterInsets(), null)).isEqualTo(layout(841, 673))
    }
}
