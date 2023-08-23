package com.intermarche.moninter.data.network.order.marketplace.contact.entity

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.cart.CatalogType

@Keep
data class MessageRequestJson(
    @SerializedName("threadId")
    val threadId: String? = null,
    @SerializedName("sellerId")
    val sellerId: String,
    @SerializedName("catalog")
    val catalog: CatalogType = CatalogType.MKP,
    @SerializedName("topic")
    val topic: TopicJson? = null,
    @SerializedName("type")
    val type: Type = Type.NEW_THREAD,
    @SerializedName("body")
    val body: String,
) {

    enum class Type {
        NEW_THREAD, REPLY_THREAD
    }
}
