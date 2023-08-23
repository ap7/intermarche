package com.intermarche.moninter.data.network.order.marketplace.contact.entity

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.order.marketplace.contact.Discussion
import com.intermarche.moninter.domain.order.marketplace.contact.Message
import com.intermarche.moninter.domain.order.marketplace.contact.Topic
import com.intermarche.moninter.utils.parseInstantDate

@Keep
data class ThreadJson(
    @SerializedName("topic")
    val topic: TopicJson,
    @SerializedName("messages")
    val messages: List<MessagesJson>?,
    @SerializedName("id")
    val id: String,
    @SerializedName("creationDate")
    val creationDate: String,
    @SerializedName("lastUpdateDate")
    val lastUpdateDate: String,
)

@Keep
data class MessagesJson(
    @SerializedName("origin")
    val origin: Origin,
    @SerializedName("id")
    val id: String,
    @SerializedName("body")
    val body: String,
    @SerializedName("creationDate")
    val creationDate: String,
)

@Keep
data class Origin(
    @SerializedName("displayLabel")
    val displayLabel: String,
    @SerializedName("type")
    val type: Type,
) {
    @Keep
    enum class Type {
        SHOP, CUSTOMER
    }
}

@Keep
data class TopicJson(
    @SerializedName("type")
    val type: Type = Type.FREE_TEXT,
    @SerializedName("value")
    val value: String,
) {
    @Keep
    enum class Type {
        FREE_TEXT, REASON_CODE
    }
}

@Keep
data class MessageResponse(
    @SerializedName("threads")
    val threads: List<ThreadJson>?,
)

@Keep
data class SendMessageResponse(
    @SerializedName("threadId")
    val threadId: String,
)

fun TopicJson.toTopic(): Topic {
    val type = when (type) {
        TopicJson.Type.FREE_TEXT -> Topic.Type.FREE_TEXT
        TopicJson.Type.REASON_CODE -> Topic.Type.REASON_CODE
    }
    return Topic(type = type, value = value)
}

fun MessagesJson.toMessage() = Message(
    origin = when (origin.type) {
        Origin.Type.SHOP -> Message.Origin.SHOP
        Origin.Type.CUSTOMER -> Message.Origin.CUSTOMER
    },
    displayLabel = origin.displayLabel,
    id = id,
    body = body,
    creationDate = creationDate.parseInstantDate(),
)

fun ThreadJson.toDiscussion() =
    Discussion(
        id = id,
        topic = topic.toTopic(),
        messages = messages?.map { it.toMessage() } ?: emptyList(),
        creationDate = creationDate.parseInstantDate(),
        lastUpdateDate = lastUpdateDate.parseInstantDate(),
    )

fun MessageResponse.toListDiscussion(): List<Discussion> =
    threads?.map { it.toDiscussion() } ?: emptyList()
