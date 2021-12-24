package com.intermarche.moninter.domain.loyalty.voucher

import io.reactivex.Completable
import io.reactivex.Single

interface VoucherRepository {

    /**
     * Get the list of all available vouchers for the given (user, store)
     * @param storeId the user's loyalty store identifier
     * @param loyaltyCardId the user's loyalty card identifier
     * @param force set to true in order to bypass cache and load data from server
     */
    fun getAvailableVouchers(
        storeId: String,
        loyaltyCardId: String,
        force: Boolean = false
    ): Single<DownloadableVouchers>

    /**
     * Submit vouchers to be loaded.
     * @param storeId the user's loyalty store identifier
     * @param loyaltyCardId the user's loyalty card identifier
     * @param email the user's email address
     * @param vouchers the list of voucher ids to be added to user's selection
     */
    fun submitVouchers(
        storeId: String,
        loyaltyCardId: String,
        email: String,
        vouchers: Collection<String>
    ): Completable
}

/**
 * Convenience class to report what vouchers are available or loaded, also brands and categories for filters
 */
data class DownloadableVouchers(
    val available: List<DownloadableVoucher>,
    val loaded: List<DownloadableVoucher>,
    val brands: List<VoucherFilter>,
    val categories: List<VoucherFilter>
)

/**
 * Exception when a partial load happened.
 */
class PartialLoadException(val notLoaded: List<String>, val wsMessage: String?) :
    Exception("$wsMessage : Some vouchers could not be loaded : $notLoaded.")
