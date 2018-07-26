package com.intermarche.moninter.tools.analytics.batch

import com.batch.android.Batch
import com.batch.android.json.JSONObject
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.tools.analytics.TagParam
import com.intermarche.moninter.tools.analytics.TagProvider
import com.intermarche.moninter.tools.analytics.TagReference
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchAggregate
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchAttribute
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchAttributeSet
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchEvent
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchGeolocation
import com.intermarche.moninter.ui.store.LocationSource
import com.intermarche.moninter.utils.android.toSlugify
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber
import java.util.Date

class BatchTagProvider(private val tagDateFormatter: DateTimeFormatter, private val locationSource: LocationSource) : TagProvider {

    override fun sendTag(tagReference: TagReference, params: Map<TagParam, String>) {
        BatchTagFactory.tagsMap[tagReference]?.run { applyWith(params) }
    }

    /* *********************************************
     * Internal
     * *********************************************/

    private fun BatchTag.applyWith(params: Map<TagParam, String>) {
        when (this) {
            is BatchAttribute -> saveAttribute(this, params)
            is BatchAggregate -> this.attributes.forEach { it.applyWith(params) }
            is BatchAttributeSet -> saveTag(this, params)
            is BatchEvent -> logEvent(this, params)
            is BatchGeolocation -> tagGeolocation()
        }
    }

    /**
     * Save an attribute
     */
    private fun saveAttribute(tag: BatchAttribute, params: Map<TagParam, String>) {
        val paramValue: String? = params[tag.tagParam]

        if (paramValue == null) {
            Timber.w("No value to save for attribute in $tag.\n" +
                             "Please check this tag has a TagParam or `params` contains the requested TagParam value.")
            return
        }

        if (BuildConfig.DEBUG) {
            Timber.d("Saving Batch attribute [${tag.attributeId}]=[$paramValue]")
        }

        try {
            Batch.User.editor().apply {
                when (tag.valueType) {
                    Boolean::class -> setAttribute(tag.attributeId, paramValue.toBoolean())
                    String::class -> setAttribute(tag.attributeId, paramValue)
                    Int::class -> setAttribute(tag.attributeId, paramValue.toLong())
                    Double::class -> setAttribute(tag.attributeId, paramValue.toDouble())
                    Date::class -> setAttribute(tag.attributeId, paramValue.toDate())
                }

            }.save()
        } catch (e: Exception) {
            Timber.e(e, "Error while parsing tagParam value for Batch")
        }
    }

    /**
     * Save a tag (a string attribute to be saved into a collection)
     */
    private fun saveTag(tag: BatchAttributeSet, params: Map<TagParam, String>) {
        val paramValue: String? = params[tag.tagParam]

        if (paramValue == null) {
            Timber.w("No value to save for tag in $tag.\n" +
                             "Please check this tag has a TagParam or `params` contains the requested TagParam value.")
            return
        }

        if (BuildConfig.DEBUG) {
            Timber.d("Adding Batch tag attr [${tag.attributeId}]=[$paramValue]")
        }

        Batch.User.editor()
                .addTag(tag.attributeId, paramValue)
                .save()
    }

    /**
     * Log an event
     */
    private fun logEvent(tag: BatchEvent, params: Map<TagParam, String>) {
        val data = tag.data?.mapNotNull { (attrName, tagParam) ->
            if (!params.containsKey(tagParam)) {
                Timber.w("Attribute $attrName could not be found in context for param type $tagParam")
                null
            } else {
                attrName to params[tagParam]
            }
        }?.fold(JSONObject()) { acc, (key, value) ->
            acc.put(key, value)
        }

        val label = tag.labelParam?.let { params[it]?.toSlugify() } ?: tag.rawLabel

        if (BuildConfig.DEBUG) {
            Timber.d("Logging Batch event [${tag.id}] with label='$label' and data=${data?.toString(1)}")
        }

        Batch.User.trackEvent(tag.id, label, data)
    }

    private fun tagGeolocation() {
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

