package com.intermarche.moninter.core.analytics.pdm

import android.os.Bundle
import com.intermarche.moninter.core.analytics.ECOM_BUNDLE_KEY
import com.intermarche.moninter.core.analytics.EVENT_LABEL_KEY
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.data.pdm.TagAnalyticsResponseJson
import com.intermarche.moninter.toSlugify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class EComTag(
    override val bundle: Bundle,
    override val type: String,
    override val debugName: String,
) : TAG(bundle = bundle, type = type, debugName = debugName)

internal class EcomTagMapper(
    tagContext: TagContext,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseTagMapper(tagContext) {

    internal suspend fun map(
        eComTag: TagAnalyticsResponseJson.EventTagJson,
        extra: ArrayList<Bundle>?,
        eventLabel: String?,
        singleElement: Boolean = false,
    ): EComTag {
        return withContext(backgroundDispatcher) {
            val type = eComTag.value.name.toSlugify()
            val ecomBundleJson = eComTag.value.params.firstOrNull {
                it.key == ECOM_BUNDLE_KEY
            }
            val eComBundle = Bundle()
            ecomBundleJson?.values?.forEach { json ->
                if (json.key?.uppercase() == EVENT_LABEL_KEY.uppercase()) {
                    if (eventLabel != null) {
                        eComBundle.putString(json.key, eventLabel.toSlugify())
                    } else {
                        eComBundle.putString(json.key, defineValue(json.value))
                    }
                } else {
                    if (json.key == "checkout_step") {
                        eComBundle.putInt(json.key, defineValue(json.value).toIntOrNull() ?: 0)
                    } else {
                        eComBundle.putString(json.key, defineValue(json.value))
                    }
                }
            }
            val extraJson = eComTag.value.params.firstOrNull {
                it.key != ECOM_BUNDLE_KEY
            }
            extraJson?.key?.let { key ->
                extra?.let {
                    if (extra.isNotEmpty()) {
                        if (!singleElement) {
                            eComBundle.putParcelableArrayList(key, extra)
                        } else {
                            eComBundle.putBundle(key, extra.first())
                        }
                    }
                }
            }

            EComTag(bundle = eComBundle, type = type, debugName = eComTag.technicalName)
        }
    }
}
