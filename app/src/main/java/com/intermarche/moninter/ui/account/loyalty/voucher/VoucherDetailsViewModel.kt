package com.intermarche.moninter.ui.account.loyalty.voucher

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

class VoucherDetailsViewModelFactory() {
    fun supply(voucher: DownloadableVoucher) = VoucherDetailsViewModel(voucher)
}

class VoucherDetailsViewModel(private val voucher: DownloadableVoucher) : ViewModel() {

    val imageUrl = voucher.thumbnailUrl
    val label = voucher.label
    val description = voucher.description
    val amount = PriceFormatter.format(countryLocale, currency, voucher.amount, true)
}
