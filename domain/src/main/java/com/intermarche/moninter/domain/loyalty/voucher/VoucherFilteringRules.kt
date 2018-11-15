package com.intermarche.moninter.domain.loyalty.voucher

import com.intermarche.moninter.domain.loyalty.voucher.FilterType.BRAND
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.CATEGORY

class VoucherFilteringRules {
    fun filter(availableVouchers: List<DownloadableVoucher>, filters: List<VoucherFilter>): List<DownloadableVoucher> {
        return if (filters.isEmpty())
            availableVouchers
        else {
            val brandIds = filters.filter { it.type == BRAND }.map { it.id }
            val categoryIds = filters.filter { it.type == CATEGORY }.map { it.id }
            availableVouchers.filter { voucher ->
                voucher.isFiltered(brandIds, categoryIds)
            }
        }
    }

    private fun DownloadableVoucher.isFiltered(brandIds: List<String>, categoryIds: List<String>): Boolean =
            when {
                brandIds.isEmpty() -> categories.intersect(categoryIds).isNotEmpty()
                categoryIds.isEmpty() -> brands.intersect(brandIds).isNotEmpty()
                else -> categories.intersect(categoryIds).isNotEmpty() && brands.intersect(brandIds).isNotEmpty()
            }

    fun getRelevantFilters(available: List<DownloadableVoucher>,
                           addedFilters: List<VoucherFilter>,
                           allFilters: List<VoucherFilter>,
                           type: FilterType): List<Pair<VoucherFilter, Int>> {

        // First reapply all filters that are not of the current filtering type
        val remainingVouchers = filter(available, addedFilters.filter { it.type != type })

        // Then keep only filters that will match a positive amount of products, and count how much products match
        return allFilters.mapNotNull { filter ->
            val countMatchingVouchers = filter.countMatching(remainingVouchers)

            when {
                // Amount of matching products match => KEEP
                countMatchingVouchers > 0 -> filter to countMatchingVouchers
                // Filter was already checked => KEEP
                addedFilters.contains(filter) -> filter to 0
                // Filter has 0 matches and is not checked => DROP
                else -> null
            }
        }
    }

    private fun VoucherFilter.countMatching(available: List<DownloadableVoucher>): Int {
        return available.count { it.matches(this) }
    }

    private fun DownloadableVoucher.matches(filter: VoucherFilter): Boolean = when (filter.type) {
        BRAND -> this.brands.contains(filter.id)
        CATEGORY -> this.categories.contains(filter.id)
    }

}
