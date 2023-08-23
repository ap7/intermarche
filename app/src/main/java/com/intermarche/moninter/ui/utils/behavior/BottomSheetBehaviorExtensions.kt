package com.intermarche.moninter.ui.utils.behavior

import com.google.android.material.bottomsheet.BottomSheetBehavior

fun BottomSheetBehavior<*>.toggleExpand(expanded: Boolean) {
    this.state = if (expanded) {
        BottomSheetBehavior.STATE_EXPANDED
    } else {
        BottomSheetBehavior.STATE_COLLAPSED
    }
}
