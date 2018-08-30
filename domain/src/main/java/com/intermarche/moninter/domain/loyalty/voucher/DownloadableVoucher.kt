package com.intermarche.moninter.domain.loyalty.voucher

import org.threeten.bp.ZonedDateTime

data class DownloadableVoucher(val id: String,
                               val itmId: String,
                               val label: String,
                               val headline: String?,
                               val description: String?,
                               val startAvailability: ZonedDateTime,
                               val endAvailability: ZonedDateTime,
                               val amount: Double,
                               val uri: String?,
                               val imageUrl: String?,
                               val thumbnailUrl: String?)