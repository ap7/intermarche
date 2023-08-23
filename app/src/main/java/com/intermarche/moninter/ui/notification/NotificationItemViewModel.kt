package com.intermarche.moninter.ui.notification

import android.content.res.Resources
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.showPopupMenu
import java.util.Date

class NotificationItemViewModel(
    val resources: Resources,
    val notificationId: String,
    val title: String?,
    val body: String?,
    val source: String? = null,
    val notificationDate: Date,
    var unread: Boolean,
    override val layout: Int = R.layout.item_notification_center,
    val shouldShowIndicator: Boolean,
    override val variable: Int = BR.model,
    val clickAction: (NotificationItemViewModel) -> Unit,
    val deleteAction: (NotificationItemViewModel) -> Unit,
    val markAsReadAction: (NotificationItemViewModel) -> Unit,
) : AutobindedViewModel {

    var didShowIndicator = false
    val showIndicator: Boolean
        get() = shouldShowIndicator && !didShowIndicator.also { didShowIndicator = true }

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

    fun onMoreMenuClicked(view: View) {
        view.showPopupMenu(R.menu.notification_item_menu) {
            when (it.itemId) {
                R.id.delete_notification -> deleteAction.invoke(this)
                R.id.mark_notification_as_read -> markAsReadAction.invoke(this)
            }
        }
    }

    override fun equals(other: Any?): Boolean {
        return (other is NotificationItemViewModel) && other.notificationId == notificationId && other.unread == unread
    }

    override fun hashCode(): Int {
        var result = notificationId.hashCode()
        result = 31 * result + (title?.hashCode() ?: 0)
        result = 31 * result + (body?.hashCode() ?: 0)
        result = 31 * result + (source?.hashCode() ?: 0)
        result = 31 * result + notificationDate.hashCode()
        result = 31 * result + unread.hashCode()
        result = 31 * result + layout
        result = 31 * result + shouldShowIndicator.hashCode()
        result = 31 * result + variable
        result = 31 * result + didShowIndicator.hashCode()
        result = 31 * result + showIndicator.hashCode()
        return result
    }
}
