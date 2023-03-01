package com.intermarche.moninter.ui.cart.view

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.product.families.ProductListViewModelFamilyFactory
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ProductReplacementLegacyFragment : BaseListProductFragment<ProductListViewModelFamilyFactory>(
    R.layout.product_replace_legacy_fragment,
    isReplace = true
) {
    @Inject
    override lateinit var viewModelFactory: ProductListViewModelFamilyFactory

    companion object {
        private const val PRODUCT_TO_REPLACE_KEY = "product_to_replace_key"
        const val ARG_REPLACED_PRODUCT = "x-replaced_product"
        const val ARG_NEW_PRODUCT = "x-new-product"

        @JvmStatic
        fun newInstance(product: Product) =
            ProductReplacementLegacyFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(PRODUCT_TO_REPLACE_KEY, product)
                }
            }
    }

    override val luckyCartPosition: Int = -1
    override val luckyCartRepeatAfter: Int = -1

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun getIdLuckyCart() = ""

    override suspend fun shouldAddLuckyCart() = false

    override fun setCategory() {
        val product = arguments?.getParcelable<Product>(PRODUCT_TO_REPLACE_KEY)
        product?.familyId?.let {
            viewModel.setCategory(it, product.universeId)
        }
    }

    override fun sendAddToCart(product: Product) {
    }

    override val recommendationScreenTag: RecommendationScreenTag? = null
}
