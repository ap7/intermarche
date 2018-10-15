package com.intermarche.moninter.ui.account.loyalty.voucher

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

class VoucherAvailableItemViewModel(val item: DownloadableVoucher,
                                    val canBeAdded: Boolean,
                                    private val onItemSelectionChange: ((DownloadableVoucher, Boolean) -> Boolean)? = null,
                                    private val onItemClick: ((DownloadableVoucher, View) -> Unit)? = null,
                                    override val layout: Int = R.layout.voucher_available_item,
                                    override val variable: Int = BR.model) : AutobindedViewModel, BaseObservable() {
    val imageUrl = item.thumbnailUrl
    val name = item.label
    val price = PriceFormatter.format(Locale.getDefault(), currency, item.amount, true)

    var selected: Boolean = false
        @Bindable get
        set(value) {
            val changeAccepted = onItemSelectionChange?.invoke(item, value) ?: false
            if (changeAccepted) {
                field = value
            }
            notifyChange()
        }

    fun onVoucherDetailOpen(view: View) {

        onItemClick?.invoke(item, view)
    }

    fun transitionName(baseName: String)= "${baseName}_${item.id}"

}