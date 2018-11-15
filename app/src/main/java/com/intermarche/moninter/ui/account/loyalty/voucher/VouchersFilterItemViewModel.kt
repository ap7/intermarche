package com.intermarche.moninter.ui.account.loyalty.voucher

import android.view.View
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.FilterType
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class VouchersFilterItemViewModel(val item: VoucherFilter,
                                  val count: Int,
                                  val type: FilterType,
                                  private val onItemClick: ((VoucherFilter, Boolean) -> Unit)? = null,
                                  override val layout: Int = R.layout.vouchers_filter_item,
                                  override val variable: Int = BR.model) : AutobindedViewModel, BaseObservable() {


    val filterName = item.name
    val itemCount = "($count)"

    var isSelected: Boolean = false
        @Bindable get
        set(value) {
            field = value
            notifyChange()
        }

    fun onItemClick(view: View) {
        isSelected = !isSelected
        onItemClick?.invoke(item, isSelected)
    }
}