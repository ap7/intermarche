package com.intermarche.moninter.data.network.loyalty.voucher

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.VoucherRepository
import io.reactivex.Single
import io.reactivex.functions.BiFunction

class NetworkVoucherRepository(private val voucherApi: VoucherApi,
                               private val voucherCache: Cache<Array<DownloadableVoucher>>,
                               private val voucherStatusCache: Cache<UserVouchersStatus>,
                               private val catalinaEncrypter: CatalinaEncrypter) : VoucherRepository {

    companion object {
        const val VOUCHERS_CACHE_KEY = "VOUCHERS_CACHE_KEY"
    }

    override fun getAvailableVouchers(storeId: String, loyaltyCardId: String, force: Boolean): Single<DownloadableVouchers> {
        val statusCacheKey = "$storeId:$loyaltyCardId"

        val vouchersFromCache = if (force) null else voucherCache.get(VOUCHERS_CACHE_KEY)
        val statusFromCache = if (force) null else voucherStatusCache.get(statusCacheKey)

        // Get vouchers from API or from cache
        val getVouchers = if (vouchersFromCache != null) {
            Single.just(vouchersFromCache.toList())
        } else {
            voucherApi.getAllVouchers()
                    .map { it.toVouchers() }
                    .doOnSuccess { voucherCache.put(VOUCHERS_CACHE_KEY, it.toTypedArray()) }
        }

        // Get order from API or cache
        val getStatus = if (statusFromCache != null) {
            Single.just(statusFromCache)
        } else {
            voucherApi.getOrder(createVoucherOrderRequest(loyaltyCardId, null, storeId, catalinaEncrypter))
                    .map { it.toUserVoucherStatus() }
                    .doOnSuccess { voucherStatusCache.put(statusCacheKey, it) }
        }

        // Combine those Singles to obtain a complete result
        return Single.zip(getVouchers, getStatus,
                          BiFunction<List<DownloadableVoucher>, UserVouchersStatus, DownloadableVouchers> { allVouchers, order ->
                              combineAPIResults(allVouchers, order)
                          })
    }


    private fun combineAPIResults(allVouchers: List<DownloadableVoucher>, status: UserVouchersStatus): DownloadableVouchers {
        val vouchersById = allVouchers.associateBy { it.id }

        val availableVouchers = status.available.mapNotNull { id -> vouchersById[id] }
        val loadedVouchers = status.loaded.mapNotNull { id -> vouchersById[id] }

        return DownloadableVouchers(availableVouchers, loadedVouchers)
    }
}

/**
 * Extract the elements that are already loaded and what is available, keeping the order.
 *
 * Example :
 * ```
 *     order = ["000001", "000002", "000003", "000004", 2]
 * ```
 * means
 * ```
 *     user_vouchers = ["000003", "000004"] // 2 elements from the tail of the list, order kept
 *     available = ["000001", "000002"] // head of the list, dropping user_vouchers
 * ```
 */
private fun List<String>.toUserVoucherStatus(): UserVouchersStatus {
    val countLoadedVouchers = last().toInt()
    val availableVouchers = dropLast(countLoadedVouchers + 1)
    val loadedVouchers = subList(size - countLoadedVouchers - 1, size - 1)
    return UserVouchersStatus(availableVouchers, loadedVouchers)
}

/**
 * Convenience class to hold the state of user vouchers in cache.
 */
data class UserVouchersStatus(val available: List<String>, val loaded: List<String>)