package com.intermarche.moninter.ui.account.loyalty.voucher

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.maxLoadedVouchers
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.ObservableViewModel

class VoucherCountAvailableAndFiltersViewModel(override val layout: Int = R.layout.voucher_count_available_and_filters, override val variable: Int = BR.model) : BaseObservable(), AutobindedViewModel {
    var available: List<DownloadableVoucher> = emptyList()
        set(value) {
            field = value
            notifyChange()
        }

    val availableCount
        @Bindable
        get() = available.size

    val visible: Boolean
        @Bindable
        get() = available.isNotEmpty()

}