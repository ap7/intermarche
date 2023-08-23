package com.intermarche.moninter.data.network.order.marketplace.rating

import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.resetPassword.getErrorCode
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.order.marketplace.rating.MkpSellerRatingRepository
import com.intermarche.moninter.domain.order.marketplace.rating.RatingAlreadyExistsException
import com.intermarche.moninter.domain.order.marketplace.rating.RatingSubject
import com.intermarche.moninter.domain.order.marketplace.rating.RatingToSend

class MkpSellerRatingRepositoryImpl(
    private val mkpSellerRatingApi: MkpSellerRatingApi,
    private val gson: Gson,
) : MkpSellerRatingRepository {

    companion object {
        private const val RATING_ALREADY_EXISTS_ERROR_CODE = "RATING_ALREADY_EXISTS"
    }

    override suspend fun rateSeller(
        orderId: String,
        accountId: String,
        ratingToSend: RatingToSend,
    ): Result<Unit> {
        return executeSafeApiCall {
            mkpSellerRatingApi.rateSeller(
                customerId = accountId,
                orderId = orderId,
                ratingToSend,
            )
        }.recoverCatching {
            throw if (it is BadRequestException) {
                val errorCode = it.getErrorCode(gson)
                if (errorCode == RATING_ALREADY_EXISTS_ERROR_CODE) {
                    RatingAlreadyExistsException()
                } else {
                    it
                }
            } else {
                it
            }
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
