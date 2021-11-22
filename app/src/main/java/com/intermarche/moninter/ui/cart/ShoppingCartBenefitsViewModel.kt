package com.intermarche.moninter.ui.cart

import android.app.ActionBar.LayoutParams
import android.content.Context
import android.widget.LinearLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ShoppingCartBenefitViewModel(benefitItemView: BenefitItemView, benefitsCount: Int,
                                   private val onFidelityIncentiveClicked: (() -> Unit)?,
                                   override val layout: Int = R.layout.shopping_cart_bennefit_item,
                                   override val variable: Int = BR.model) : AutobindedViewModel {

    val isInfoAvailable = benefitItemView.isInfoAvailable
    val isEnabled = !benefitItemView.isCardEnabled
    val picto = benefitItemView.picto
    val collectorImageUrl = benefitItemView.collectorPictoUrl
    val collectorImageVisibility = benefitItemView.collectorImageVisibility()
    val pictoColor = benefitItemView.pictoTint()
    val benefitValueColor = benefitItemView.toValueColorRes()
    val benefitLibelle = benefitItemView.libelle
    val benefitLibelleColor = benefitItemView.toLibelleColorRes()
    val benefitValue = benefitItemView.toValueFormat()
    val itemLayoutWidth = if (benefitsCount <= 2) LayoutParams.MATCH_PARENT else LayoutParams.WRAP_CONTENT

    fun onClickCard() {
        if (isInfoAvailable) {
            onFidelityIncentiveClicked?.invoke()
        }
    }

}

class ShoppingCartBenefitsViewModel(benefitsCumulated: List<BenefitItemView>,
                                    private val onFidelityIncentiveClicked: (() -> Unit)? = null,
                                    override val layout: Int = R.layout.shopping_cart_benefits_recycler_layout,
                                    override val variable: Int = BR.model) : AutobindedViewModel {

    private val benefitsCount = benefitsCumulated.count()

    val benefitsCumulated = benefitsCumulated.map {
        ShoppingCartBenefitViewModel(it, benefitsCount, onFidelityIncentiveClicked)
    }

    fun getAvailableLayoutManager(context: Context) = if (benefitsCumulated.count() == 2) GridLayoutManager(context, 2, RecyclerView.VERTICAL, false)
    else LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
}
