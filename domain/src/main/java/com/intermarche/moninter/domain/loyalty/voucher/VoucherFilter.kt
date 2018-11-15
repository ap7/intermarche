package com.intermarche.moninter.domain.loyalty.voucher

data class VoucherFilter(val id: String,
                         val name: String,
                         val type: FilterType)


enum class FilterType {
    BRAND,
    CATEGORY
}