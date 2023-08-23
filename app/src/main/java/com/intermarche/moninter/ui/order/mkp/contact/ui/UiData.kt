package com.intermarche.moninter.ui.order.mkp.contact.ui

data class UiMessage(
    val id: String,
    val senderLabel: String,
    val date: String,
    val message: String,
)

data class UiDiscussion(
    val id: String,
    val subject: String,
    val messages: List<UiMessage>,
    val lastModificationDate: String,
)

data class UiMkpSellerScreen(
    val isRefreshing: Boolean = false,
    val discussions: List<UiDiscussion> = emptyList(),
)

sealed class MkpSellerContactActionEvent(open val isRoot: Boolean) {
    data class GoToMessageList(val threadId: String, override val isRoot: Boolean = false) :
        MkpSellerContactActionEvent(isRoot)

    data class GoToSendMessage(val threadId: String? = null, override val isRoot: Boolean = false) :
        MkpSellerContactActionEvent(isRoot)
}
