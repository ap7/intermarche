package com.intermarche.moninter.system

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.batch.android.Batch
import com.batch.android.Batch.Push.setNotificationsType
import com.batch.android.PushNotificationType.ALERT
import com.batch.android.PushNotificationType.LIGHTS
import com.batch.android.PushNotificationType.NONE
import com.batch.android.PushNotificationType.SOUND
import com.batch.android.PushNotificationType.VIBRATE
import com.intermarche.moninter.analytics.trackers.batch.BatchTagManager
import com.intermarche.moninter.analytics.trackers.batch.BatchTagSender
import com.intermarche.moninter.analytics.trackers.batch.BatchTagSender.Companion.BATCH_PUSH_OPTIN
import java.util.EnumSet

/**
 * [NotificationManagerCompat] Wrapper for unit tests.
 */
class MobileNotificationsManager(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    fun isSystemNotificationEnabled(): Boolean = manager.areNotificationsEnabled()

    fun isNotificationOptin(): Boolean {
        return Batch.Push.getNotificationsType(context) != EnumSet.of(NONE)
    }

    fun isNotificationEnabled() = isNotificationOptin() && isSystemNotificationEnabled()

    fun setNotificationOptin(active: Boolean) {
        if (active) {
            setNotificationsType(EnumSet.of(ALERT, SOUND, LIGHTS, VIBRATE))
        } else {
            setNotificationsType(EnumSet.of(NONE))
        }
        BatchTagSender.saveAttribute(BATCH_PUSH_OPTIN, active)
    }
}