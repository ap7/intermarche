package com.intermarche.moninter.data.network.loyalty.voucher

import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.FilterType
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.Instant
import org.threeten.bp.ZonedDateTime

fun List<VoucherJson>.toVouchers(): List<DownloadableVoucher> = this.map { it.toVoucher() }

fun VoucherJson.toVoucher(): DownloadableVoucher = DownloadableVoucher(
        id = this.id,
        itmId = this.itmCode,
        imageUrl = this.imageUrl,
        uri = this.uri,
        headline = this.headline,
        description = this.description,
        amount = this.amount,
        label = this.name,
        thumbnailUrl = this.thumbUrl,
        endAvailability = this.end.unixToZonedFR(),
        startAvailability = this.start.unixToZonedFR(),
        brands = this.brands.orEmpty(),
        categories = this.categories.orEmpty()
)

fun List<VoucherFilterJson>.toVoucherFilters(type: FilterType): List<VoucherFilter> = this.map { it.toVoucherFilter(type) }

fun VoucherFilterJson.toVoucherFilter(type: FilterType): VoucherFilter = VoucherFilter(
        id = this.id,
        name = this.name,
        type = type
)

internal fun Long.unixToZonedFR(): ZonedDateTime = Instant.ofEpochSecond(this).atZone(ZONE_ID_PARIS)

internal fun createVoucherOrderRequest(loyaltyId: String, email: String?, storeId: String, encrypter: CatalinaEncrypter): VoucherOrderRequestJson =
        VoucherOrderRequestJson(
                cryptedLoyaltyId = encrypter.encrypt(loyaltyId),
                cryptedEmail = email?.let { encrypter.encrypt(it) },
                cryptedStoreId = encrypter.encrypt(storeId)
        )

internal fun createVoucherSubmitRequest(loyaltyId: String, email: String, vouchers: Collection<String>, encrypter: CatalinaEncrypter) =
        VoucherSubmitRequestJson(
                cryptedLoyaltyId = encrypter.encrypt(loyaltyId),
                cryptedEmail = encrypter.encrypt(email),
                voucherIds = vouchers
        )