package com.intermarche.moninter.ui.account.management.preferences

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.ui.shared.views.toOpt

class CheckBoxWithFoldViewModel(
    val optOutText: Int,
    val optOutDescriptionText: Int,
    var onCheckedChanged: (() -> Unit),
    val tagManager: TagManager,
    val eventName: String,
) {
    var isChecked = ObservableBoolean(false)

    fun onCheckedChanged(checked: Boolean) {
        tagManager.tagEvent(eventName, checked.toOpt())
        isChecked.set(checked)
        onCheckedChanged.invoke()
    }
}
