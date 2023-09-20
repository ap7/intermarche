package com.intermarche.moninter.core.analytics.pdm

import android.os.Bundle
import com.intermarche.moninter.core.analytics.PAGE_NAME_KEY
import com.intermarche.moninter.core.analytics.PAGE_TYPE_KEY
import com.intermarche.moninter.core.analytics.PREFIX_GA
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.UNDEFINED
import com.intermarche.moninter.core.analytics.data.pdm.TagAnalyticsResponseJson
import com.intermarche.moninter.toSlugify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal sealed class TAG(
    open val type: String,
    open val bundle: Bundle,
    open val debugName: String,
)

internal data class ScreenTag(
    override val debugName: String,
    val technicalName: String,
    override val type: String,
    override val bundle: Bundle,
) : TAG(type, bundle, debugName)

internal class ScreenTagMapper(
    private val tagContext: TagContext,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun map(
        screenTAGJson: TagAnalyticsResponseJson.ScreenTAGJson,
        overrideTagName: String? = null,
    ): ScreenTag {
        return withContext(backgroundDispatcher) {
            val pageName =
                overrideTagName ?: screenTAGJson.value.params.firstOrNull {
                    it.key == PAGE_NAME_KEY
                }?.value?.toString() ?: screenTAGJson.name

            updateTagContext(screenTAGJson, pageName)
            mapJob(screenTAGJson, pageName)
        }
    }

    suspend fun mapScreenBloc(
        screenTAGJson: TagAnalyticsResponseJson.ScreenTAGJson,
        overrideTagName: String? = null,
    ): ScreenTag {
        return withContext(backgroundDispatcher) {
            val pageName = overrideTagName.takeIf { !it.isNullOrBlank() }
                ?: screenTAGJson.value.params.firstOrNull {
                    it.key == PAGE_NAME_KEY
                }?.value?.toString()
                ?: screenTAGJson.name
            mapJob(screenTAGJson, pageName)
        }
    }

    @Suppress("NestedBlockDepth")
    private fun mapJob(
        screenTAGJson: TagAnalyticsResponseJson.ScreenTAGJson,
        pageName: String,
    ): ScreenTag {
        val variables = Bundle()
        screenTAGJson.value.params.forEach { (key, value, _) ->
            if (key == PAGE_NAME_KEY) {
                variables.putString(key, pageName)
            } else {
                mapVariable(key, value)?.let {
                    when (it) {
                        is String -> variables.putString(key, it)
                        is Double -> variables.putDouble(key, it)
                        is Int -> variables.putInt(key, it)
                        is Float -> variables.putFloat(key, it)
                        else -> variables.putString(key, it.toString())
                    }
                }
            }
        }
        return ScreenTag(
            bundle = variables,
            type = screenTAGJson.value.name,
            debugName = pageName,
            technicalName = screenTAGJson.technicalName,
        )
    }

    private fun updateTagContext(
        screenTAGJson: TagAnalyticsResponseJson.ScreenTAGJson,
        pageName: String,
    ) {
        tagContext.updatePageName(pageName)
        tagContext.updateEventScreen(pageName)
        screenTAGJson.value.params.find {
            it.key == PAGE_TYPE_KEY
        }?.let {
            tagContext.updatePageType(it.value.toString())
        }
    }

    private fun mapVariable(key: String, valueFromJson: Any?): Any? {
        return if (valueFromJson is String && valueFromJson.startsWith(PREFIX_GA)) {
            resolveVariablesFromTagContext(key)
        } else {
            valueFromJson ?: UNDEFINED
        }
    }

    private fun resolveVariablesFromTagContext(key: String): String? {
        val screenVariable = tagContext.getScreenVariable(key)
        // check for nonNull values before sending them
        // if they are null, don't send the tag -> they should never be null
        // reproductible in edge cases such as doing a search, doing something else and doing another search
        return if (tagContext.nonNullKeys.contains(key) && screenVariable == null) {
            null
        } else {
            screenVariable.toString().toSlugify()
        }
    }
}
