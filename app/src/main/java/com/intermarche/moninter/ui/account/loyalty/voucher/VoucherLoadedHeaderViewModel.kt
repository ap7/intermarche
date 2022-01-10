package com.intermarche.moninter.ui.account.loyalty.voucher

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.countryLocale
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.TextStyle.FULL

class VoucherLoadedHeaderViewModel(
    override val layout: Int = R.layout.voucher_loaded_amount,
    override val variable: Int = BR.model
) : AutobindedViewModel, BaseObservable() {

    var loaded: List<DownloadableVoucher> = emptyList()
        set(value) {
            field = value
            notifyChange()
        }

    val countOffers: Int
        @Bindable
        get() = loaded.size

    val totalAmount: Double
        get() = loaded.sumOf { it.amount }

    val displayedAmount: String
        @Bindable
        get() = PriceFormatter.format(countryLocale, currency, totalAmount, true)

    val ongoingMonth: String
        @Bindable
        get() = ZonedDateTime.now(ZONE_ID_PARIS).month.getDisplayName(FULL, countryLocale)
}
