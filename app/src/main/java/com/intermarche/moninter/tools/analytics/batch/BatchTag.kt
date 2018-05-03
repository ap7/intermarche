package com.intermarche.moninter.tools.analytics.batch

import com.intermarche.moninter.tools.analytics.TagParam
import kotlin.reflect.KClass

sealed class BatchTag {

    /**
     * An event (tradition tag event as seen in multiple tracker implementations)
     */
    data class BatchEvent(
            val id: String,
            val data: Map<String, TagParam>? = null,
            val labelParam: TagParam? = null,
            val rawLabel: String? = null
    ) : BatchTag()

    /**
     * A typed attribute that can be stored into a key-value store
     */
    data class BatchAttribute(
            val attributeId: String,
            val tagParam: TagParam,
            val valueType: KClass<*>
    ) : BatchTag()

    /**
     * Request user's location and log it.
     */
    object BatchGeolocation : BatchTag()

    /**
     * Send multiple [BatchTag]s for 1 event
     */
    class BatchAggregate(vararg val attributes: BatchTag) : BatchTag()

    /**
     * A typed attribute that can be stored into a String MultiMap (redis-like SET)
     */
    data class BatchAttributeSet(
            val attributeId: String,
            val tagParam: TagParam
    ) : BatchTag()
}