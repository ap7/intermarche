package com.intermarche.moninter.domain.order.marketplace.contact

import androidx.annotation.Keep
import org.threeten.bp.LocalDateTime

@Keep
data class Discussion(
    val topic: Topic,
    val messages: List<Message> = emptyList(),
    val id: String,
    val creationDate: LocalDateTime,
    val lastUpdateDate: LocalDateTime,
)

@Keep
data class Message(
    val origin: Origin,
    val id: String,
    val displayLabel: String,
    val body: String,
    val creationDate: LocalDateTime,
) {
    enum class Origin {
        SHOP, CUSTOMER
    }
}

@Keep
data class Topic(
    val type: Type = Type.FREE_TEXT,
    val value: String,
) {
    enum class Type {
        FREE_TEXT, REASON_CODE
    }
}
