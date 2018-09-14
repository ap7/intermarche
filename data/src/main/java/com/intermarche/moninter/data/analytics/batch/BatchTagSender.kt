package com.intermarche.moninter.data.analytics.batch

import com.batch.android.Batch
import com.batch.android.json.JSONObject
import com.imangazaliev.slugify.Slugify
import com.intermarche.moninter.data.BuildConfig
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.utils.toDate
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Date

class BatchTagSender(private val locationSource: LocationSource) {

    private val slugifier by lazy {
        Slugify().apply {
            withLowerCase(true)
            withUnderscoreSeparator(true)
            withCustomReplacement("'", "")
        }
    }

    fun String.toSlugify(): String = slugifier.slugify(this)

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

}
