package com.intermarche.moninter.data.network.order.marketplace.contact

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.MessageRequestJson
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.TopicJson
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.toListDiscussion
import com.intermarche.moninter.domain.order.marketplace.contact.Discussion
import com.intermarche.moninter.domain.order.marketplace.contact.MkpSellerContactRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MkpSellerContactRepositoryImpl(
    private val mkpSellerContactApi: MkpSellerContactApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MkpSellerContactRepository {
    override suspend fun fetchUserDiscussionForCommand(
        customerId: String,
        orderId: String,
    ): Result<List<Discussion>> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            mkpSellerContactApi.getMkpSellerContactMessages(customerId, orderId)
        }.mapCatching { it.toListDiscussion() }
    }

    override suspend fun sendMessage(
        customerId: String,
        orderId: String,
        sellerId: String,
        subject: String,
        message: String,
        threadId: String?,
        isReply: Boolean,
    ): Result<String> = withContext(backgroundDispatcher) {
        val messageRequest = MessageRequestJson(
            sellerId = sellerId,
            topic = TopicJson(value = subject),
            body = message,
            type = if (isReply) {
                MessageRequestJson.Type.REPLY_THREAD
            } else {
                MessageRequestJson.Type.NEW_THREAD
            },
            threadId = threadId,
        )
        executeSafeApiCall {
            mkpSellerContactApi.sendMkpSellerMessage(customerId, orderId, messageRequest)
        }.mapCatching { it.threadId }
    }
}
