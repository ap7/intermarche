package com.intermarche.moninter.domain.loyalty.voucher

/**
 * Max items that can be loaded into loyalty
 */
val maxLoadedVouchers: Int
    get() = 30

val DownloadableVouchers.isFull: Boolean
    get() = loaded.size >= maxLoadedVouchers
