package com.intermarche.moninter.domain.loyalty.voucher

import com.intermarche.moninter.domain.UserProfile
import io.reactivex.Completable
import io.reactivex.Single

class GetUserVouchersInteractor(
    private val voucherRepository: VoucherRepository,
    private val userProfile: UserProfile
) {

    fun getUserVouchers(force: Boolean = false): Single<DownloadableVouchers> {
        val loyaltyCard = userProfile.getAccount()?.loyaltyCard
            ?: return Single.error(IllegalStateException("A loyalty card should be present at that step !"))
        val storeId = loyaltyCard.storeId
            ?: return Single.error(IllegalStateException("Loyalty card should be attached to a store !"))
        val cardNumber = loyaltyCard.cardNumber
        return voucherRepository.getAvailableVouchers(storeId, cardNumber, force)
    }
}

class SubmitUserVouchersInteractor(
    private val voucherRepository: VoucherRepository,
    private val userProfile: UserProfile
) {

    fun loadVouchers(vouchers: Collection<DownloadableVoucher>): Completable {
        val account = userProfile.getAccount()
            ?: return Completable.error(IllegalStateException("An account should be present at that step !"))
        val loyaltyCard = account.loyaltyCard
            ?: return Completable.error(IllegalStateException("A loyalty card should be present at that step !"))
        val storeId = loyaltyCard.storeId
            ?: return Completable.error(IllegalStateException("Loyalty card should be attached to a store !"))

        val email = account.email
            ?: return Completable.error(IllegalStateException("An email should be present at that step !"))

        return voucherRepository.submitVouchers(
            storeId,
            loyaltyCard.cardNumber,
            email,
            vouchers.map { it.itmId }
        )
    }
}
