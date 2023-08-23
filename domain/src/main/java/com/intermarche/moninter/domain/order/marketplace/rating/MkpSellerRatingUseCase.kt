package com.intermarche.moninter.domain.order.marketplace.rating

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.OnlinePreferences

class MkpSellerRatingUseCase(
    private val mkpSellerRatingRepository: MkpSellerRatingRepository,
    private val onlinePreferences: OnlinePreferences,
) {
    suspend fun rateSeller(
        orderId: String,
        ratingToSend: RatingToSend,
    ) = onlinePreferences.getAuthProfile()?.accountId?.let {
        mkpSellerRatingRepository.rateSeller(
            orderId,
            it,
            ratingToSend,
        )
    } ?: Result.failure(NoAccountFound())

    suspend fun fetchRatingForm(): Result<List<RatingSubject>> =
        mkpSellerRatingRepository.fetchRatingForm()
}
