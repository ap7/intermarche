package com.intermarche.moninter.domain.coupon

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.coupon.CouponStatus.ACTIVE
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.utils.now
import io.reactivex.Single

class ComputeAvailableCouponsAmountInteractor(private val userProfile: UserProfile) {

    /**
     * Filter coupons that are available now for the current selected store, and compute the
     */
    fun getAvailableAmount(deliveryMode: AccessMode, allCoupons: List<StoreCoupons>): Double {
        if (allCoupons.isEmpty()) return 0.0

        val userStoreId = userProfile.getAccount()?.storeId
            ?: throw IllegalStateException("A store should be set at that time")

        return allCoupons
            .filter { it.storeId == userStoreId }
            .flatMap { it.coupons }
            .filter {
                it.status == ACTIVE && it.deliveryModes.contains(deliveryMode) && it.endDate.isAfter(
                    now(),
                )
            }
            .sumOf { it.amount }
    }
}

/**
 * Interactor that will fetch user coupons
 */
class GetUserCouponsInteractor(
    private val couponRepository: CouponRepository,
    private val userProfile: UserProfile,
) {

    fun getAllCoupons(): Single<List<StoreCoupons>> {
        val accountId = userProfile.getAuthProfile()?.accountId
            ?: return Single.error(java.lang.IllegalStateException("An account should exist at that point !"))

        // No filter needed, all coupons are filtered by backend service
        // -> only AVAILABLE
        // -> only with expiration date in the future
        return couponRepository.getCoupons(accountId)
    }
}
