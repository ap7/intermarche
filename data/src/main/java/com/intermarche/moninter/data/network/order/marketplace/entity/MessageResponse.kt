package com.intermarche.moninter.data.network.order.marketplace.entity

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.order.marketplace.Discussion
import com.intermarche.moninter.domain.order.marketplace.Message
import com.intermarche.moninter.domain.order.marketplace.Topic
import com.intermarche.moninter.utils.parseInstantDate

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

data class MessagesJson(
    @SerializedName("origin")
    val origin: Origin,
    @SerializedName("id")
    val id: String,
    @SerializedName("body")
    val body: String,
    @SerializedName("creationDate")
    val creationDate: String
)

data class Origin(
    @SerializedName("displayLabel")
    val displayLabel: String,
    @SerializedName("type")
    val type: Type
) {
    enum class Type {
        STORE, CUSTOMER
    }
}

data class TopicJson(
    @SerializedName("type")
    val type: Type = Type.FREE_TEXT,
    @SerializedName("value")
    val value: String
) {
    enum class Type {
        FREE_TEXT, REASON_CODE
    }
}

data class MessageResponse(
    @SerializedName("threads")
    val threads: List<ThreadJson>?
)

data class SendMessageResponse(
    @SerializedName("threadId")
    val threadId: String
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
        Origin.Type.STORE -> Message.Origin.STORE
        Origin.Type.CUSTOMER -> Message.Origin.CUSTOMER
    },
    displayLabel = origin.displayLabel,
    id = id,
    body = body,
    creationDate = creationDate.parseInstantDate()
)

fun ThreadJson.toDiscussion() =
    Discussion(
        id = id,
        topic = topic.toTopic(),
        messages = messages?.map { it.toMessage() } ?: emptyList(),
        creationDate = creationDate.parseInstantDate(),
        lastUpdateDate = creationDate.parseInstantDate()
    )

fun MessageResponse.toListDiscussion(): List<Discussion> =
    threads?.map { it.toDiscussion() } ?: emptyList()
