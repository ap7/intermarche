package com.intermarche.moninter.data.network.order.marketplace.rating

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.order.marketplace.rating.MkpSellerRatingRepository
import com.intermarche.moninter.domain.order.marketplace.rating.RatingSubject
import com.intermarche.moninter.domain.order.marketplace.rating.RatingToSend

class MkpSellerRatingRepositoryImpl(
    private val mkpSellerRatingApi: MkpSellerRatingApi
) : MkpSellerRatingRepository {
    override suspend fun rateSeller(
        orderId: String,
        accountId: String,
        ratingToSend: RatingToSend
    ): Result<Unit> {
        return executeSafeApiCall {
            mkpSellerRatingApi.rateSeller(
                customerId = accountId,
                orderId = orderId,
                ratingToSend
            )
        }
    }

    override suspend fun fetchRatingForm(): Result<List<RatingSubject>> {
        return executeSafeApiCall {
            mkpSellerRatingApi.fetchRatingForm()
        }.mapCatching {
            it.ratingSubjects?.map { subjectJson ->
                subjectJson.toDomain()
            } ?: emptyList()
        }
    }
}
