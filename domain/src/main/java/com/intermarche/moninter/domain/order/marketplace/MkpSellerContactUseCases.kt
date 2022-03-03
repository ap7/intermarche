package com.intermarche.moninter.domain.order.marketplace

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile

class MkpSellerContactUseCases(
    private val repository: MkpSellerContactRepository,
    private val userProfile: UserProfile
) {

    suspend fun fetchUserDiscussionForOrder(orderId: String): Result<List<Discussion>> =
        userProfile.getAuthProfile()?.accountId?.let {
            repository.fetchUserDiscussionForCommand(customerId = it, orderId = orderId)
        } ?: Result.failure(NoAccountFound())

    suspend fun sendNewMessage(
        orderId: String,
        sellerId: String,
        subject: String,
        message: String
    ): Result<String> {
        return userProfile.getAuthProfile()?.accountId?.let {
            repository.sendNewMessage(
                customerId = it,
                orderId = orderId,
                sellerId = sellerId,
                subject = subject,
                message = message
            )
        } ?: Result.failure(NoAccountFound())
    }

    suspend fun sendReplayMessage(
        orderId: String,
        sellerId: String,
        threadId: String,
        message: String
    ): Result<String> {
        return userProfile.getAuthProfile()?.accountId?.let {
            repository.sendReplayMessage(
                customerId = it,
                orderId = orderId,
                sellerId = sellerId,
                threadId = threadId,
                message = message
            )
        } ?: Result.failure(NoAccountFound())
    }
}
