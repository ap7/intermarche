package com.intermarche.moninter.domain.order.marketplace.rating

interface MkpSellerRatingRepository {
    suspend fun rateSeller(
        orderId: String,
        accountId: String,
        ratingToSend: RatingToSend,
    ): Result<Unit>

    suspend fun fetchRatingForm(): Result<List<RatingSubject>>
}

class RatingAlreadyExistsException : Throwable()
