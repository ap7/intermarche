package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.toMaybe
import kotlin.math.max
import kotlin.math.min

class UseItmReductionsUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val couponRepository: CouponRepository,
    private val discountCodeRepository: DiscountCodeRepository,
    private val loyaltyRepository: LoyaltyRepository,
    private val userProfile: UserProfile,
) {
    companion object {
        private const val MIN_ITM_AMOUNT = 1.0

        private const val CENTS = 100.0
    }

    class PaymentTotalMustBePositiveException : Exception()

    private val itmCartPrice = checkoutInfosRepository.checkoutData.deliveries.itmDeliveryMethods
        ?.cart?.amount ?: 0.0

    val discountAmount: Double
        get() = checkoutInfosRepository.checkoutData.usedDiscount
            ?.computeImmediateAmount(itmCartPrice) ?: 0.0

    val vouchersAmount: Double get() = checkoutInfosRepository.checkoutData.getVouchersAmount()

    val cashbackAmount: Double get() = checkoutInfosRepository.checkoutData.usedLoyalty

    private fun validateAmounts(
        benefit: Double = discountAmount,
        coupons: Double = vouchersAmount,
        cashback: Double = cashbackAmount,
    ) {
        if (toCents(itmCartPrice - (benefit + coupons + cashback))
            < toCents(MIN_ITM_AMOUNT)
        ) {
            throw PaymentTotalMustBePositiveException()
        }
    }

    @Suppress("SwallowedException")
    fun isValid(): Boolean {
        return try {
            validateAmounts()
            true
        } catch (e: PaymentTotalMustBePositiveException) {
            false
        }
    }

    val enableItmReductions = itmCartPrice > MIN_ITM_AMOUNT

    val maxVoucherAmount: Observable<Double> = checkoutInfosRepository.checkoutDataObservable
        .distinctUntilChanged { d1, d2 ->
            d1.usedDiscount != d2.usedDiscount || d1.usedLoyalty != d2.usedLoyalty
        }.map {
            itmCartPrice - (discountAmount) - MIN_ITM_AMOUNT
        }

    // *********************************************
    // Discount
    // *********************************************

    val discount get() = checkoutInfosRepository.checkoutData.usedDiscount

    @Throws(PaymentTotalMustBePositiveException::class)
    fun setDiscount(discount: BenefitCode?) {
        val amount = discount?.computeImmediateAmount(itmCartPrice) ?: 0.0
        validateAmounts(benefit = amount)
        if (amount != discountAmount) {
            val data = checkoutInfosRepository.checkoutData
            data.usedDiscount = discount
            checkoutInfosRepository.updateData(data)
        }
    }

    fun validateDiscount(discountCode: String): Single<BenefitCode> {
        return userProfile.getAuthProfile().toMaybe()
            .subscribeOn(ItmSchedulers.io())
            .flatMapSingle {
                discountCodeRepository.validateDiscountCode(
                    accountId = it.accountId,
                    discountCode = discountCode,
                    deliveryType = checkoutInfosRepository.checkoutData.getMethod()?.deliveryType,
                )
            }
    }

    // *********************************************
    // Vouchers
    // *********************************************

    /**
     * Filter vouchers that are available now for the current selected store.
     */
    @Suppress("ReturnCount")
    fun getVouchersAvailableAmount(): Single<Double> {
        val deliveryMode: Store.AccessMode = checkoutInfosRepository.checkoutData.chosenAccessMode
            ?: return Single.error(IllegalStateException("A delivery method should have been chosen at this point !"))
        val accountId = userProfile.getAuthProfile()?.accountId
            ?: return Single.error(IllegalStateException("An account should exist at that point !"))
        val userStoreId = userProfile.getAccount()?.storeId
            ?: return Single.error(IllegalStateException("A store should be set at that time"))

        // No filter needed, all coupons are filtered by backend service
        // -> only AVAILABLE
        // -> only with expiration date in the future
        return couponRepository.getCoupons(accountId).map { storeCoupons ->
            storeCoupons.filter { it.storeId == userStoreId }
                .flatMap { it.coupons }
                .filter { it.deliveryModes.contains(deliveryMode) }
                .sumOf { it.amount }
        }
    }

    val isVouchersUsed: Boolean get() =
        checkoutInfosRepository.checkoutData.useVouchers ?: false

    @Throws(PaymentTotalMustBePositiveException::class)
    fun setUseVouchers(value: Double, useVouchers: Boolean) {
        if (useVouchers) {
            validateAmounts(coupons = value)
        }

        val vouchersValue = if (useVouchers) value else 0.0

        if (vouchersAmount != vouchersValue) {
            val data = checkoutInfosRepository.checkoutData
            data.useVouchers = useVouchers
            data.usableVouchersAmount = vouchersValue
            checkoutInfosRepository.updateData(data)
        }
    }

    // *********************************************
    // Loyalty
    // *********************************************

    fun hasLoyaltyCard(): Boolean = requireAccount().loyaltyCard != null

    fun isLoyaltyUsableOnCurrentStore(): Boolean {
        return hasLoyaltyCard()
    }

    fun getLoyaltyStoreName(): String? = userProfile.getLoyaltyStore()?.fullStoreName

    fun getAvailableBalance(): Observable<Pair<Double, Double>> {
        return getLoyaltyCardInfo()
            .map { it.infos?.balance?.let { cents -> centsToPrice(cents) } ?: .0 }
            .onErrorReturn { 0.0 }.flatMapObservable { cashbackBalance ->
                checkoutInfosRepository.checkoutDataObservable
                    .map {
                        val maxCashbackAmount = min(
                            cashbackBalance,
                            max(
                                0.0,
                                itmCartPrice - (discountAmount + vouchersAmount) - MIN_ITM_AMOUNT,
                            ),
                        )

                        cashbackBalance to maxCashbackAmount
                    }.distinctUntilChanged()
            }
    }

    @Throws(PaymentTotalMustBePositiveException::class)
    fun setLoyaltyCashback(amount: Double? = 0.0) {
        val amountNonNull = amount ?: 0.0
        validateAmounts(cashback = amountNonNull)

        if (amount != cashbackAmount) {
            val data = checkoutInfosRepository.checkoutData
            data.usedLoyalty = amountNonNull
            checkoutInfosRepository.updateData(data)
        }
    }

    private fun getLoyaltyCardInfo(): Single<LoyaltyState> {
        val loyaltyIdentifiers = userProfile.getAccount()?.toLoyaltyIdentifiers()
        return if (loyaltyIdentifiers != null) {
            loyaltyRepository.getLoyaltyInfos(
                loyaltyIdentifiers = loyaltyIdentifiers,
                forceLoad = true,
                withCacheFallBack = false,
            )
        } else {
            Single.error(
                IllegalStateException("Loyalty identifiers should be valid at this point !"),
            )
        }
    }

    private fun requireAccount(): Account {
        return userProfile.getAccount()
            ?: throw IllegalStateException("Account should be present at this point !")
    }

    private fun toCents(price: Double): Int {
        return Math.round(price * CENTS).toInt()
    }

    private fun centsToPrice(cents: Long): Double {
        return cents / CENTS
    }

    fun clearItmReductionsPaymentChoices() {
        checkoutInfosRepository.updateData(
            checkoutInfosRepository.checkoutData.copy(
                usedDiscount = null,
                useVouchers = null,
                usableVouchersAmount = 0.0,
                usedLoyalty = 0.0,
            ),
        )
    }
}
