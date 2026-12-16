package com.example.myapplication.data.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8

object DeviceInfo {
    var hasNotch: Boolean = false
    var isTablet: Boolean = false
    var isLargeTablet: Boolean = false

    /** True while the screen is taller than wide (the phone is held upright). */
    private fun isUpright(): Boolean {
        val m = android.content.res.Resources.getSystem().displayMetrics
        return m.heightPixels > m.widthPixels
    }

    fun screenHorizontalPadding() : Dp {
        // A notch sits at the side only in landscape, so only there can the padding be dropped
        return if (hasNotch && !isUpright()) {
            0.dp
        } else {
            Dimens16
        }
    }

    fun screenTopPadding() : Dp {
        return if (isTablet) {
            0.dp
        } else {
            Dimens8
        }
    }
}