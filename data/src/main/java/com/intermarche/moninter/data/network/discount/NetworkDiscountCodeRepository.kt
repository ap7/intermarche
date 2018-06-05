package com.intermarche.moninter.data.network.discount

import com.google.gson.Gson
import com.intermarche.moninter.data.network.BadRequestException
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import io.reactivex.Single
import io.reactivex.SingleSource
import okhttp3.ResponseBody


class NetworkDiscountCodeRepository(private val discountCodeApi: DiscountCodeApi) : DiscountCodeRepository {
    //TODO : to test
    override fun validateDiscountCode(accountId: String, discountCode: String, deliveryType: String?): Single<BenefitCode> {
        return discountCodeApi.validateDiscountCode(accountId, discountCode, deliveryType)
                .map { it.toDiscountCode() }
                .onErrorResumeNext { t: Throwable -> handleInvalidDiscount(t) }

    }
    /**
     * Intercept 400, 404 service errors and map them to [com.intermarche.moninter.domain.discount.InvalidBenefitCodeException]
     */
    private fun handleInvalidDiscount(exception: Throwable): SingleSource<out BenefitCode> {

        val body: ResponseBody = (exception as? BadRequestException)?.body
                ?: if (exception is ServiceNotFoundException) {
                    exception.body!!
                } else throw exception

        return try {
            val invalidDiscountCodeJson = Gson().fromJson(body.charStream(), InvalidDiscountCodeJson::class.java)
            Single.error(invalidDiscountCodeJson!!.toInvalidDiscountCodeException())
        } catch (e: Exception) {
            throw e
        }

    }
}
