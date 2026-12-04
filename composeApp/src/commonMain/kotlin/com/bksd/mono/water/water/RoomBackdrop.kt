package com.bksd.mono.water.water

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import kotlin.math.PI
import kotlin.math.tan

private const val BEAM_SKEW_DEGREES = 12.0

@Composable
fun RoomBackdrop(
    single: BottlePlacement,
    floorY: Dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMonoWaterColors.current.scene
    val dimens = MonoWaterDimens
    val overdraw = dimens.sceneOverdraw
    Canvas(modifier = modifier.fillMaxSize()) {
        val extra = overdraw.toPx()
        val floorTop = floorY.toPx() + extra
        val wallHeight = floorTop + 12.dp.toPx()
        drawRect(
            brush =
                Brush.verticalGradient(
                    listOf(palette.wallTop, palette.wallBottom),
                    startY = 0f,
                    endY = wallHeight,
                ),
            size = Size(size.width, wallHeight),
        )
        val unit = single.scale * density
        val originX = (single.baseCenter.x - dimens.bottleWidth * single.scale / 2).toPx() + extra
        val originY = (single.baseCenter.y - dimens.bottleBaseY * single.scale).toPx() + extra
        val beamLeft = originX + 85f * unit
        val beamTop = originY - 102f * unit
        val beamWidth = 190f * unit
        val beamHeight = 520f * unit
        val shift = (tan(BEAM_SKEW_DEGREES * PI / 180.0) * beamHeight / 2).toFloat()
        val beam =
            Path().apply {
                moveTo(beamLeft + shift, beamTop)
                lineTo(beamLeft + beamWidth + shift, beamTop)
                lineTo(beamLeft + beamWidth - shift, beamTop + beamHeight)
                lineTo(beamLeft - shift, beamTop + beamHeight)
                close()
            }
        drawPath(
            path = beam,
            brush =
                Brush.verticalGradient(
                    listOf(palette.beamTop, palette.beamBottom),
                    startY = beamTop,
                    endY = beamTop + beamHeight,
                ),
        )
        drawRect(
            brush =
                Brush.verticalGradient(
                    0f to palette.floorTop,
                    0.3f to palette.floorMiddle,
                    1f to palette.floorBottom,
                    startY = floorTop,
                    endY = size.height,
                ),
            topLeft = Offset(0f, floorTop),
            size = Size(size.width, size.height - floorTop),
        )
        drawRect(color = palette.floorEdge, topLeft = Offset(0f, floorTop), size = Size(size.width, 1.dp.toPx()))
    }
}

@Preview
@Composable
private fun RoomBackdropPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(modifier = Modifier.size(390.dp, 844.dp)) {
            RoomBackdrop(single = BottlePlacement(1f, DpOffset(195.dp, 600.dp)), floorY = 548.dp)
        }
    }
}
