package com.intermarche.moninter.ui.marketplace.contact.ui

import android.content.Context
import androidx.annotation.WorkerThread
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.marketplace.Discussion
import com.intermarche.moninter.domain.order.marketplace.Message
import com.intermarche.moninter.domain.store.delivery.formatToSimpleDate
import javax.inject.Inject

interface MkpSellerContactUiMapper {
    fun map(discussion: Discussion): UiDiscussion
}

class MkpSellerContactUiMapperImpl @Inject constructor(private val context: Context) :
    MkpSellerContactUiMapper {

    @WorkerThread
    override fun map(discussion: Discussion): UiDiscussion =
        with(discussion) {
            UiDiscussion(
                id = id,
                subject = topic.value,
                lastModificationDate = lastUpdateDate.toLocalDate().formatToSimpleDate(),
                messages = messages.map { mapMessage(it) }
            )
        }

    private fun mapMessage(message: Message): UiMessage {

        val senderLabel =
            when (message.origin) {
                Message.Origin.STORE -> message.displayLabel
                Message.Origin.CUSTOMER -> context.getString(
                    R.string.order_mkp_contact_seller_message_me
                )
            }
        return UiMessage(
            id = message.id,
            senderLabel = senderLabel,
            date = message.creationDate.toLocalDate().formatToSimpleDate(),
            message = message.body
        )
    }
}
