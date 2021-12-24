package com.intermarche.moninter.ui.account.management.preferences

import androidx.databinding.ObservableBoolean

class CheckBoxWithFoldViewModel(
    val optOutText: Int,
    val optOutDescriptionText: Int,
    var onCheckedChanged: (() -> Unit)
) {
    var isChecked = ObservableBoolean(false)

    fun onCheckedChanged(checked: Boolean) {
        isChecked.set(checked)
        onCheckedChanged.invoke()
    }
}
