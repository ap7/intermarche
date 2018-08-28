package com.intermarche.moninter.domain.loyalty.voucher

import io.reactivex.Single

interface VoucherRepository {

    /**
     * Get the list of all available vouchers for the given (user, store)
     * @param storeId the user's loyalty store identifier
     * @param loyaltyCardId the user's loyalty card identifier
     * @param force set to true in order to bypass cache and load data from server
     */
    fun getAvailableVouchers(storeId: String, loyaltyCardId: String, force: Boolean = false): Single<DownloadableVouchers>

}

/**
 * Convenience class to report what vouchers are available or loaded
 */
data class DownloadableVouchers(val available: List<DownloadableVoucher>, val loaded: List<DownloadableVoucher>)