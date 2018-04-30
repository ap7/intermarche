package com.intermarche.moninter.tools.analytics.batch

import com.intermarche.moninter.tools.analytics.TagParam

sealed class BatchTag {

    /**
     * An event (tradition tag event as seen in multiple tracker implementations)
     */
    data class BatchEvent(
            val id: String,
            val tagParams: Map<String, TagParam>
    ) : BatchTag()

    /**
     * A typed attribute that can be stored into a key-value store
     */
    data class BatchAttribute(
            val attributeId: String,
            val tagParam: TagParam,
            val valueType: Class<*>
    ) : BatchTag()

    /**
     * A typed attribute that can be stored into a String MultiMap (redis-like SET)
     */
    data class BatchAttributeSet(
            val attributeId: String,
            val tagParam: TagParam
    ) : BatchTag()
}