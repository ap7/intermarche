package com.intermarche.moninter.domain.order.marketplace

interface MkpSellerContactRepository {

    suspend fun fetchUserDiscussionForCommand(
        customerId: String,
        orderId: String
    ): Result<List<Discussion>>

    suspend fun sendNewMessage(
        customerId: String,
        orderId: String,
        sellerId: String,
        subject: String,
        message: String
    ): Result<String>

    suspend fun sendReplayMessage(
        customerId: String,
        orderId: String,
        sellerId: String,
        threadId: String,
        message: String
    ): Result<String>
}
