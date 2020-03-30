package com.intermarche.moninter.ui.notification

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.system.MobileNotificationsManager

class NotificationCenterHeaderViewModel(val enableNotification: (() -> Unit)?) {
    val visible: ObservableBoolean = ObservableBoolean(true)
    fun onEnableClicked() {
        enableNotification?.invoke()
        visible.set(false)
    }

    fun onCloseClicked() {
        visible.set(false)
    }

}