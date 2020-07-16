package com.intermarche.moninter.system

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.batch.android.Batch
import com.batch.android.Batch.Push.setNotificationsType
import com.batch.android.PushNotificationType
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

    /**
     * Our only entry point to decide if the notifications are enabled is the "Notification System" setting
     * If enabled = Batch enabled
     * Otherwise, we disable it
     */
    fun isSystemNotificationEnabled(): Boolean = manager.areNotificationsEnabled()

    /**
     * Check on the system Notification enabled or disabled, and :
     * Store the proper set of notification set (full or none)
     * Store the attribute true or false for the option on the Batch profile
     */
    fun setNotificationOptin() {
        setNotificationsType(getNotificationSetConfigFromSystem())
        BatchTagSender.saveAttribute(BATCH_PUSH_OPTIN, isSystemNotificationEnabled())
    }

    private fun getNotificationSetConfigFromSystem(): EnumSet<PushNotificationType> {
        return if (isSystemNotificationEnabled()) {
            EnumSet.of(ALERT, SOUND, LIGHTS, VIBRATE)
        } else {
            EnumSet.of(NONE)
        }
    }
}
