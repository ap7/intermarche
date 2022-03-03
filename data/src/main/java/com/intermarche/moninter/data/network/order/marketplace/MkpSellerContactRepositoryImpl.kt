package com.intermarche.moninter.data.network.order.marketplace

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.order.marketplace.entity.MessageRequestJson
import com.intermarche.moninter.data.network.order.marketplace.entity.TopicJson
import com.intermarche.moninter.data.network.order.marketplace.entity.toListDiscussion
import com.intermarche.moninter.domain.order.marketplace.Discussion
import com.intermarche.moninter.domain.order.marketplace.MkpSellerContactRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MkpSellerContactRepositoryImpl(
    private val mkpSellerContactApi: MkpSellerContactApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : MkpSellerContactRepository {
    override suspend fun fetchUserDiscussionForCommand(
        customerId: String,
        orderId: String
    ): Result<List<Discussion>> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            mkpSellerContactApi.getMkpSellerContactMessages(customerId, orderId)
        }.mapCatching { it.toListDiscussion() }
    }

    override suspend fun sendNewMessage(
        customerId: String,
        orderId: String,
        sellerId: String,
        subject: String,
        message: String
    ): Result<String> = withContext(backgroundDispatcher) {
        val messageRequest = MessageRequestJson(
            sellerId = sellerId,
            topic = TopicJson(value = subject),
            body = message
        )
        executeSafeApiCall {
            mkpSellerContactApi.sendMkpSellerMessage(customerId, orderId, messageRequest)
        }.mapCatching { it.threadId }
    }

    override suspend fun sendReplayMessage(
        customerId: String,
        orderId: String,
        sellerId: String,
        threadId: String,
        message: String
    ): Result<String> = withContext(backgroundDispatcher) {
        val messageRequest = MessageRequestJson(
            threadId = threadId,
            type = MessageRequestJson.Type.REPLY_THREAD,
            sellerId = sellerId,
            body = message
        )
        executeSafeApiCall {
            mkpSellerContactApi.sendMkpSellerMessage(customerId, orderId, messageRequest)
        }.mapCatching { it.threadId }
    }
}
