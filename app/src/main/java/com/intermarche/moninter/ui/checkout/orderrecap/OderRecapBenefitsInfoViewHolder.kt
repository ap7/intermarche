package com.intermarche.moninter.ui.checkout.orderrecap

import android.content.Context
import androidx.databinding.ObservableBoolean
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.cart.ShoppingCartBenefitsViewModel
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.view.generateGlobalBenefitsList
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class OderRecapBenefitsInfoViewHolder(
    private val uiCartBenefits: UiCartBenefits?,
    val isGrayBackground: Boolean = false,
    override val layout: Int = R.layout.order_benefit_view_layout,
    override val variable: Int = BR.viewModel
) : AutobindedViewModel {

    val uiVisibility = ObservableBoolean(false)

    fun getUiBenefit(context: Context): ShoppingCartBenefitsViewModel {
        return uiCartBenefits?.let {
            uiVisibility.set(true)
            val globalBenefitsList = generateGlobalBenefitsList(it, context)
            ShoppingCartBenefitsViewModel(globalBenefitsList)
        } ?: kotlin.run {
            uiVisibility.set(false)
            return ShoppingCartBenefitsViewModel(emptyList())
        }
    }
}
