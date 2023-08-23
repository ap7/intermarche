package com.intermarche.moninter.domain.order.marketplace.contact

interface MkpSellerContactRepository {

    suspend fun fetchUserDiscussionForCommand(
        customerId: String,
        orderId: String,
    ): Result<List<Discussion>>

    suspend fun sendMessage(
        customerId: String,
        orderId: String,
        sellerId: String,
        subject: String,
        message: String,
        threadId: String? = null,
        isReply: Boolean = false,
    ): Result<String>
}
