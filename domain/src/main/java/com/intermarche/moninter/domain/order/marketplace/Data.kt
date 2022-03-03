package com.intermarche.moninter.domain.order.marketplace

import org.threeten.bp.LocalDateTime

data class Discussion(
    val topic: Topic,
    val messages: List<Message> = emptyList(),
    val id: String,
    val creationDate: LocalDateTime,
    val lastUpdateDate: LocalDateTime,
)

data class Message(
    val origin: Origin,
    val id: String,
    val displayLabel: String,
    val body: String,
    val creationDate: LocalDateTime
) {
    enum class Origin {
        STORE, CUSTOMER
    }
}

data class Topic(
    val type: Type = Type.FREE_TEXT,
    val value: String
) {
    enum class Type {
        FREE_TEXT, REASON_CODE
    }
}
