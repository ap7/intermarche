package com.intermarche.moninter.ui.notification

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.system.MobileNotificationsManager

class NotificationCenterHeaderViewModel(private val notificationsManager: MobileNotificationsManager) {
    val visible: ObservableBoolean = ObservableBoolean(!notificationsManager.isNotificationOptin())
    fun onEnableClicked() {
        notificationsManager.setNotificationOptin(true)
        visible.set(false)
    }

    fun onCloseClicked() {
        visible.set(false)
    }

}