package com.intermarche.moninter.data.network.discount

import com.google.gson.Gson
import com.intermarche.moninter.domain.ApiException
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import io.reactivex.Single
import io.reactivex.SingleSource
import timber.log.Timber

class NetworkDiscountCodeRepository(private val discountCodeApi: DiscountCodeApi) :
    DiscountCodeRepository {
    // TODO : to test
    override fun validateDiscountCode(
        accountId: String,
        discountCode: String,
        deliveryType: DeliveryType?,
    ): Single<BenefitCode> {
        return discountCodeApi.validateDiscountCode(accountId, discountCode, deliveryType)
            .map { it.toDiscountCode() }
            .onErrorResumeNext { t: Throwable -> handleInvalidDiscount(t) }
    }

    override fun getCodes(accountId: String): Single<List<BenefitCode>> {
        return discountCodeApi.getDiscountCodes(accountId)
            .map { response ->
                response.mapNotNull {
                    try {
                        it.toDiscountCode()
                    } catch (e: Exception) {
                        Timber.w(e)
                        null
                    }
                }
            }
    }

    /**
     * Intercept 400, 404 service errors and map them to [com.intermarche.moninter.domain.discount.InvalidBenefitCodeException]
     */
    private fun handleInvalidDiscount(exception: Throwable): SingleSource<out BenefitCode> {
        val body: String = when (exception) {
            is ApiException -> exception.errorBody
            else -> throw exception
        } ?: throw exception

        return try {
            val invalidDiscountCodeJson = Gson().fromJson(body, InvalidDiscountCodeJson::class.java)
            Single.error(invalidDiscountCodeJson.toInvalidDiscountCodeException())
        } catch (e: Exception) {
            throw e
        }
    }
}
