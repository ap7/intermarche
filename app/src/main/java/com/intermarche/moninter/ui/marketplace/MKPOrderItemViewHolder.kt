package com.intermarche.moninter.ui.marketplace

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class MKPOrderItemViewHolder(val item: ProductDisplayForRecyclerViewMkp,
                             override val layout: Int = R.layout.product_mkp_list_details,
                             override val variable: Int = BR.model) : AutobindedViewModel {
    fun getTitle(): String {
        return item.description.toString()
    }
}
