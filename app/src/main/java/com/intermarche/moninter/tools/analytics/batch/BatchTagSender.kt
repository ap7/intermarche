package com.intermarche.moninter.tools.analytics.batch

import com.batch.android.Batch
import com.batch.android.json.JSONObject
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.ui.store.LocationSource
import com.intermarche.moninter.utils.android.toSlugify
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber
import java.util.Date
import kotlin.reflect.KClass

class BatchTagSender(private val tagDateFormatter: DateTimeFormatter, private val locationSource: LocationSource) {

    fun saveAttribute(attributeId: String,
                      value: String,
                      valueType: KClass<*>) {

        if (BuildConfig.DEBUG) {
            Timber.d("Saving Batch attribute [$attributeId]=[$value]")
        }

        try {
            Batch.User.editor().apply {
                when (valueType) {
                    Boolean::class -> setAttribute(attributeId, value.toBoolean())
                    String::class -> setAttribute(attributeId, value)
                    Int::class -> setAttribute(attributeId, value.toLong())
                    Double::class -> setAttribute(attributeId, value.toDouble())
                    Date::class -> setAttribute(attributeId, value.toDate())
                }

            }.save()
        } catch (e: Exception) {
            Timber.e(e, "Error while parsing tagParam value for Batch")
        }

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
    fun logEvent(id: String, tagLabel: String? = null, params: Map<String, String> = emptyMap()) {
        val data = params.entries
                .fold(JSONObject()) { acc, (key, value) ->
                    acc.put(key, value)
                }

        val label = tagLabel?.toSlugify()

        if (BuildConfig.DEBUG) {
            Timber.d("Logging Batch event [$id] with label='$label' and data=${data?.toString(1)}")
        }

        Batch.User.trackEvent(id, label, data)
    }

    fun tagGeolocation() {
        locationSource
                .observeRawLocation()
                .subscribe(
                        {
                            Timber.d("Logging batch location $it")
                            Batch.User.trackLocation(it)
                        },
                        Timber::w
                )
    }

    /**
     * Because [Date.from] does not exist at API level 21 :/
     */
    private fun String.toDate(): Date = Date(ZonedDateTime.parse(this, tagDateFormatter).toInstant().toEpochMilli())

}

