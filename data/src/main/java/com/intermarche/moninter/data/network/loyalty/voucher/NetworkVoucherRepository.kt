package com.intermarche.moninter.data.network.loyalty.voucher

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.BRAND
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.CATEGORY
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.domain.loyalty.voucher.VoucherRepository
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.functions.Function4
import timber.log.Timber

class NetworkVoucherRepository(
    private val voucherApi: VoucherApi,
    private val voucherCache: Cache<Array<DownloadableVoucher>>,
    private val voucherStatusCache: Cache<UserVouchersStatus>,
    private val voucherFiltersCache: Cache<Array<VoucherFilter>>,
    private val catalinaEncrypter: CatalinaEncrypter
) : VoucherRepository {

    companion object {
        const val VOUCHERS_CACHE_KEY = "VOUCHERS_CACHE_KEY"
        const val VOUCHER_BRANDS_CACHE_KEY = "VOUCHER_BRANDS_CACHE_KEY"
        const val VOUCHER_CATEGORIES_CACHE_KEY = "VOUCHER_CATEGORIES_CACHE_KEY"
    }

    override fun getAvailableVouchers(
        storeId: String,
        loyaltyCardId: String,
        force: Boolean
    ): Single<DownloadableVouchers> {

        val vouchersFromCache = if (force) null else voucherCache.get(VOUCHERS_CACHE_KEY)
        val statusFromCache =
            if (force) null else voucherStatusCache.get(statusCacheKey(storeId, loyaltyCardId))
        val voucherBrandFromCache =
            if (force) null else voucherFiltersCache.get(VOUCHER_BRANDS_CACHE_KEY)
        val voucherCategoriesFromCache =
            if (force) null else voucherFiltersCache.get(VOUCHER_CATEGORIES_CACHE_KEY)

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
            voucherApi.getOrder(
                createVoucherOrderRequest(
                    loyaltyCardId,
                    null,
                    storeId,
                    catalinaEncrypter
                )
            )
                .map { it.toUserVoucherStatus() }
                .doOnSuccess { voucherStatusCache.put(statusCacheKey(storeId, loyaltyCardId), it) }
        }

        // Get brands from API or cache
        val getBrands = if (voucherBrandFromCache != null) {
            Single.just(voucherBrandFromCache.toList())
        } else {
            voucherApi.getBrands()
                .map { it.toVoucherFilters(BRAND) }
                .doOnSuccess {
                    voucherFiltersCache.put(
                        VOUCHER_BRANDS_CACHE_KEY,
                        it.toTypedArray()
                    )
                }
                .doOnError(Timber::w)
                .onErrorReturn { emptyList() }
        }

        val getCategories = if (voucherCategoriesFromCache != null) {
            Single.just(voucherCategoriesFromCache.toList())
        } else {
            voucherApi.getCategories()
                .map { it.toVoucherFilters(CATEGORY) }
                .doOnSuccess {
                    voucherFiltersCache.put(
                        VOUCHER_CATEGORIES_CACHE_KEY,
                        it.toTypedArray()
                    )
                }
                .doOnError(Timber::w)
                .onErrorReturn { emptyList() }
        }

        // Combine those Singles to obtain a complete result
        return Single.zip(
            getVouchers, getStatus, getBrands, getCategories,
            Function4<List<DownloadableVoucher>, UserVouchersStatus, List<VoucherFilter>, List<VoucherFilter>, DownloadableVouchers> { allVouchers, order, brands, categories ->
                combineAPIResults(allVouchers, order, brands, categories)
            }
        )
    }

    private fun statusCacheKey(storeId: String, loyaltyCardId: String): String =
        "$storeId:$loyaltyCardId"

    private fun combineAPIResults(
        allVouchers: List<DownloadableVoucher>,
        status: UserVouchersStatus,
        brands: List<VoucherFilter>,
        categories: List<VoucherFilter>
    ): DownloadableVouchers {
        val vouchersById = allVouchers.associateBy { it.id }

        val availableVouchers = status.available.mapNotNull { id -> vouchersById[id] }
        val loadedVouchers = status.loaded.mapNotNull { id -> vouchersById[id] }

        return DownloadableVouchers(availableVouchers, loadedVouchers, brands, categories)
    }

    override fun submitVouchers(
        storeId: String,
        loyaltyCardId: String,
        email: String,
        vouchers: Collection<String>
    ): Completable {
        // Then we can call submission
        return voucherApi.submitUserVouchers(
            createVoucherSubmitRequest(
                loyaltyCardId,
                email,
                vouchers,
                catalinaEncrypter
            )
        )
            .flatMapCompletable {
                if (it.failed.isNullOrEmpty()) {
                    Completable.complete()
                } else {
                    Completable.error(PartialLoadException(it.failed.orEmpty(), it.message))
                }
            }
            .doOnSubscribe {
                // Whatever happens, this cache MUST be dropped before any operation happens
                // because even a network failure may result into a successful write on server
                voucherStatusCache.drop(statusCacheKey(storeId, loyaltyCardId))
            }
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
