package com.bksd.mono.water.water

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.orb_decrease
import com.bksd.mono.water.resources.orb_increase
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import org.jetbrains.compose.resources.stringResource

private const val ICON_VIEW = 20f

@Composable
fun OrbArrow(
    up: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val color = Tokens.colors.onBackground
    val label = stringResource(if (up) Res.string.orb_increase else Res.string.orb_decrease)
    Canvas(
        modifier =
            modifier
                .size(MonoWaterDimens.arrowTarget)
                .focusRing(CircleShape)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).semantics { contentDescription = label },
    ) {
        val unit = MonoWaterDimens.arrowIcon.toPx() / ICON_VIEW
        val origin = Offset(center.x - ICON_VIEW * unit / 2, center.y - ICON_VIEW * unit / 2)
        val tipY = if (up) 7.5f else 12.5f
        val endY = if (up) 12.5f else 7.5f
        val chevron =
            Path().apply {
                moveTo(origin.x + 5f * unit, origin.y + endY * unit)
                lineTo(origin.x + 10f * unit, origin.y + tipY * unit)
                lineTo(origin.x + 15f * unit, origin.y + endY * unit)
            }
        drawPath(
            path = chevron,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Preview
@Composable
private fun OrbArrowPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        OrbArrow(up = true, onClick = {})
    }
}
