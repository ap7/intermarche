package com.intermarche.moninter.ui.store.shop.view

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.store.shop.ProductListViewModelShopFactory
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ShopCategoryFragment : BaseListProductFragment<ProductListViewModelShopFactory>(R.layout.product_shop_categories_fragment), ProductListViewManager.Callbacks {

    @Inject override lateinit var viewModelFactory: ProductListViewModelShopFactory

    companion object {
        private const val ARG_SHOP = "x-shop"
        private const val ARG_CATEGORY = "x-category"
        private const val PROMOTIONS_ID = "1332"

        fun newInstance(shop: Shop, category: Shop.Category) = ShopCategoryFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_SHOP, shop)
                putParcelable(ARG_CATEGORY, category)
            }
        }
    }
    private lateinit var parentShop: Shop
    private lateinit var parentCategory: Shop.Category
    override val luckyCartPosition: Int = 2
    override val luckyCartRepeatAfter: Int = 30
    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun getIdLuckyCart(): String {
        return parentShop.shopId
    }


    override fun shouldAddLuckyCart(): Boolean {
        return parentShop.shopId == PROMOTIONS_ID
    }

    override fun setCategory() {
        viewModel.setCategory(parentShop, parentCategory.id)
    }

    override fun sendAddToCart(product: Product) {
        tagManager.sendAddToCartFromShop(product)
    }

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requiredArguments {
            parentShop = getParcelable(ARG_SHOP)!!
            parentCategory = getParcelable(ARG_CATEGORY)!!
        }
    }
}
