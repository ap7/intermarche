package com.intermarche.moninter.domain.notification

import io.reactivex.Observable

interface NotificationRepository {

    fun fetchNotifications() : Observable<List<NotificationModel>>
    fun getAvailableNotifications() : List<NotificationModel>
    fun markNotificationAsRead(notificationModel: NotificationModel)
    fun markAllNotificationsAsRead()
}
