package com.bksd.mono.water.water

import android.os.Build

actual val platformBlurs: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
