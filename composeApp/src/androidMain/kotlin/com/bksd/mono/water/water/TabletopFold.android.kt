package com.bksd.mono.water.water

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

@Composable
actual fun rememberTabletopFold(): TabletopFold? {
    val activity = LocalContext.current.findActivity() ?: return null
    val density = LocalDensity.current
    val fold by produceState<TabletopFold?>(initialValue = null, activity, density) {
        WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).collect { info ->
            val hinge =
                info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull { feature ->
                    feature.state == FoldingFeature.State.HALF_OPENED &&
                        feature.orientation == FoldingFeature.Orientation.HORIZONTAL
                }
            value =
                hinge?.let { with(density) { TabletopFold(it.bounds.top.toDp(), it.bounds.bottom.toDp()) } }
        }
    }
    return fold
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
