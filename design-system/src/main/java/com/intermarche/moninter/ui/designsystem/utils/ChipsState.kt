package com.intermarche.moninter.ui.designsystem.utils

enum class ChipsState(val isSelected: Boolean, val isEnabled: Boolean) {
    ENABLED(isSelected = false, isEnabled = true),
    DISABLED(
        false,
        false,
    ),
    SELECTED(isSelected = true, isEnabled = true),
}
