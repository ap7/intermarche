package com.intermarche.moninter.core.analytics.pdm

import android.os.Bundle
import com.intermarche.moninter.core.analytics.EVENT_LABEL_KEY
import com.intermarche.moninter.core.analytics.EVENT_SCREEN_KEY
import com.intermarche.moninter.core.analytics.PREFIX_GA
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.UNDEFINED
import com.intermarche.moninter.core.analytics.data.pdm.TagAnalyticsResponseJson
import com.intermarche.moninter.toSlugify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class EventTag(
    override val type: String,
    override val bundle: Bundle,
    override val debugName: String,
) :
    TAG(type, bundle, debugName)

abstract class BaseTagMapper(
    private val tagContext: TagContext,
) {
    protected fun defineValue(value: String, bundle: Bundle? = null): String {
        return if (value.startsWith(PREFIX_GA) && value.endsWith(PREFIX_GA)) {
            val keyLocal = value.replace(PREFIX_GA, "")
            tagContext.getScreenVariable(keyLocal)?.toString()?.toSlugify() ?: UNDEFINED
        } else {
            if (value.startsWith(PREFIX_GA)) {
                val keyLocal = value.replace(PREFIX_GA, "")
                tagContext.getScreenVariable(keyLocal)?.toString() ?: bundle?.getString(keyLocal)
                    ?: UNDEFINED
            } else {
                value
            }
        }
    }
}

internal class EventTagMapper(
    private val tagContext: TagContext,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseTagMapper(tagContext) {
    suspend fun map(
        eventTag: TagAnalyticsResponseJson.EventTagJson,
        eventLabel: String?,
        eventPageName: String?,
        debugName: String,
    ): EventTag = withContext(backgroundDispatcher) {
        val bundle = Bundle()

        eventTag.value.params.forEach { entry ->
            val key = entry.key
            val value = entry.value.toString()

            bundle.putString(
                key,
                when (key) {
                    EVENT_LABEL_KEY -> {
                        eventLabel?.toSlugify() ?: defineValue(value)
                    }

                    EVENT_SCREEN_KEY -> {
                        val screenValue = if (!eventPageName.isNullOrBlank()) {
                            eventPageName.toSlugify()
                        } else if (value.startsWith(PREFIX_GA)) {
                            tagContext.screensVariables[EVENT_SCREEN_KEY].toString()
                        } else {
                            value
                        }

                        screenValue
                    }

                    else -> {
                        defineValue(value)
                    }
                },
            )
        }

        EventTag(type = eventTag.value.name, bundle = bundle, debugName = debugName)
    }
}
