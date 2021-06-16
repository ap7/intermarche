package com.intermarche.moninter.data.tag

import android.location.Location
import com.batch.android.Batch
import com.intermarche.moninter.data.BuildConfig
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.utils.toDate
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Date

class BatchTagSender(val isNotificationEnabled: Boolean) {
    companion object {
        const val BATCH_PUSH_OPTIN = "is_optin_push"
        const val BATCH_ECOM_ATTRIBUTE_NAME = "magasin_ecommerce"
        const val BATCH_SMART_CONSO_IN = "consentement_smartconso"
        const val BATCH_RC_ID = "rc_id"
        fun saveAttribute(attributeId: String,
                          value: Any) {

            if (BuildConfig.DEBUG) {
                Timber.d("Saving Batch attribute [$attributeId]=[$value]")
            }

            try {
                Batch.User.editor().apply {
                    when (value) {
                        is Boolean -> setAttribute(attributeId, value)
                        is String -> setAttribute(attributeId, value)
                        is Int -> setAttribute(attributeId, value.toLong())
                        is Long -> setAttribute(attributeId, value)
                        is Date -> setAttribute(attributeId, value)
                        is LocalDate -> setAttribute(attributeId, value.toDate())
                        is ZonedDateTime -> setAttribute(attributeId, value.toDate())
                    }
                }.save()
            } catch (e: Exception) {
                Timber.e(e, "Error while parsing tagParam value for Batch")
            }

        }

        fun removeAttribute(attributeId: String) {
            Batch.User.editor().removeAttribute(attributeId).save()
        }
    }



    fun resetAppData() {
        Batch.User.editor().clearAttributes()
    }

    fun sendUserPushOptin() {
        saveAttribute(BATCH_PUSH_OPTIN, isNotificationEnabled)
    }

    fun sendSmartConsoOptin(isOptin: Boolean?) {
        isOptin?.let {
            saveAttribute(BATCH_SMART_CONSO_IN, isOptin)
        } ?: Batch.User.editor().removeAttribute(BATCH_SMART_CONSO_IN).save()

    }

    fun sendRcId(rcId: String) {
        saveAttribute(BATCH_RC_ID, rcId)
    }

    fun sendRcuId(rcuId: String) {
        Batch.User.editor().setIdentifier(rcuId).save()
    }

    fun resetOnSignOut() {
        Batch.User.editor().removeAttribute(BATCH_RC_ID)
        Batch.User.editor().setIdentifier(null).save()
    }


    /**
     * Save a tag (a string attribute to be saved into a collection)
     */
    fun saveTag(attributeId: String, value: String) {
        if (BuildConfig.DEBUG) {
            Timber.d("Adding Batch tag attr [$attributeId]=[$value]")
        }

        Batch.User.editor()
                .addTag(attributeId, value)
                .save()
    }


    /**
     * Log an event
     */
    fun logEvent(id: String, tagLabel: String? = null) {

        val label = tagLabel?.toSlugify()

        if (BuildConfig.DEBUG) {
            Timber.d("Logging Batch event [$id] with label='$label'")
        }

        Batch.User.trackEvent(id, label)
    }

    fun tagGeolocation(location: Location) {
        Timber.d("Logging batch location $location")
        Batch.User.trackLocation(location)
    }
}
