package com.intermarche.moninter.ui.notification

import android.content.res.Resources
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import java.util.*

class NotificationItemViewModel(val resources: Resources, val notificationId: String, val title: String?, val body: String?, val source: String? = null, val notificationDate: Date, var unread: Boolean, override val layout: Int = R.layout.item_notification_center,
                                override val variable: Int = BR.model, val clickAction: (NotificationItemViewModel) -> Unit) : AutobindedViewModel {

    companion object {
        private const val ONE_MINUTE = 60L * 1000L
        private const val ONE_HOUR = ONE_MINUTE * 60L
        private const val ONE_DAY = ONE_HOUR * 24L
        private const val ONE_WEEK = ONE_DAY * 7L
    }

    fun getDate(): String {
        val diff = System.currentTimeMillis() - notificationDate.time
        when {
            diff <= ONE_HOUR -> {
                val minutes = (diff / ONE_MINUTE).toInt() + if (diff % ONE_MINUTE > 0) 1 else 0
                return if (minutes == 1) {
                    resources.getString(R.string.notification_date_minute)
                } else {
                    resources.getString(R.string.notification_date_minutes, minutes)

                }
            }
            diff <= ONE_DAY -> {
                val hours = (diff / ONE_HOUR).toInt() + if (diff % ONE_HOUR > 0) 1 else 0
                return if (hours == 1) {
                    resources.getString(R.string.notification_date_hour)
                } else {
                    resources.getString(R.string.notification_date_hours, hours)

                }
            }
            diff <= ONE_WEEK -> {
                val days = (diff / ONE_DAY).toInt() + if (diff % ONE_DAY > 0) 1 else 0
                return if (days == 1) {
                    resources.getString(R.string.notification_date_day)
                } else {
                    resources.getString(R.string.notification_date_days, days)

                }
            }
            else -> {
                val weeks = (diff / ONE_WEEK).toInt() + if (diff % ONE_WEEK > 0) 1 else 0
                return if (weeks == 1) {
                    resources.getString(R.string.notification_date_week)
                } else {
                    resources.getString(R.string.notification_date_weeks, weeks)

                }
            }
        }
    }

    fun onClick() {
        clickAction.invoke(this)
    }

    override fun equals(other: Any?): Boolean {
        return (other is NotificationItemViewModel) && other.notificationId == notificationId && other.unread == unread
    }
}
