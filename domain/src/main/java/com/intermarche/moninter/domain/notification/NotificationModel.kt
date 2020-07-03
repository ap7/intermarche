package com.intermarche.moninter.domain.notification

import java.util.*

data class NotificationModel(var isUnread: Boolean,
                             val title: String?,
                             val message: String?,
                             val imageUrl: String? = null,
                             val date: Date,
                             val deepLink: String?,
                             val notificationId: String,
                             val landingMessage: Any? = null)
