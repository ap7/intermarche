package com.intermarche.moninter.domain.loyalty.voucher

import com.intermarche.moninter.domain.UserProfile
import io.reactivex.Single

class GetUserVouchersInteractor(private val voucherRepository: VoucherRepository, private val userProfile: UserProfile) {

    fun getUserVouchers(): Single<DownloadableVouchers> {
        val loyaltyCard = userProfile.getAccount()?.loyaltyCard
                ?: return Single.error(IllegalStateException("A loyalty card should be present at that step !"))
        val storeId = loyaltyCard.storeId
                ?: return Single.error(IllegalStateException("Loyalty card should be attached to a store !"))
        val cardNumber = loyaltyCard.cardNumber
        return voucherRepository.getAvailableVouchers(storeId, cardNumber)
    }
}