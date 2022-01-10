package com.intermarche.moninter.ui.prospectus

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

class ProspectusProductViewModel(
    product: ProspectusProduct,
    override val layout: Int = R.layout.prospectus_product_item,
    override val variable: Int = BR.model
) : AutobindedViewModel {

    val imageUrl: String? = product.thumbnailUrl

    val title = product.label
    val description = product.fullDescription

    val oldPrice =
        product.oldPrice?.let { PriceFormatter.format(countryLocale, currency, it, false) }
    val price =
        product.price?.let { PriceFormatter.format(countryLocale, currency, it, false) }
    val conditioning = product.conditioning

    val benefit = product.advantage

    /* *********************************************
     * QuickView management
     * *********************************************/

    val isQuickView = ObservableBoolean(false)

    fun setQuickView(active: Boolean) {
        isQuickView.set(active)
    }
}
