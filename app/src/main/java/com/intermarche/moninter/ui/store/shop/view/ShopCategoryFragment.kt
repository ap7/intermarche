package com.intermarche.moninter.ui.store.shop.view

import android.os.Bundle
import androidx.fragment.app.activityViewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_BANNER_SHOP
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_REPEAT_AFTER
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.store.shop.ProductListViewModelShopFactory
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelFactory
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ShopCategoryFragment :
    BaseListProductFragment<ProductListViewModelShopFactory>(
        R.layout.product_shop_categories_fragment
    ),
    ProductListViewManager.Callbacks {

    @Inject
    override lateinit var viewModelFactory: ProductListViewModelShopFactory

    @Inject
    lateinit var shopViewModelFactory: ShopViewModelFactory
    private val activityViewModel by activityViewModels<ShopViewModel> { shopViewModelFactory }

    companion object {
        private const val ARG_SHOP = "x-shop"
        private const val ARG_CATEGORY = "x-category"

        fun newInstance(shopId: String, categoryId: String) = ShopCategoryFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_SHOP, shopId)
                putString(ARG_CATEGORY, categoryId)
            }
        }
    }

    private lateinit var parentShopId: String
    private lateinit var parentCategoryId: String
    override val luckyCartPosition: Int = LUCKY_CART_BANNER_SHOP
    override val luckyCartRepeatAfter: Int = LUCKY_CART_REPEAT_AFTER
    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun getIdLuckyCart(): String {
        return parentShopId
    }

    override fun shouldAddLuckyCart(): Boolean {
        return parentShopId == BaseViewModelProductList.PROMOTIONS_ID
    }

    override fun setCategory() {
        viewModel.setCategory(parentShopId, parentCategoryId)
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
            parentShopId = getString(ARG_SHOP)!!
            parentCategoryId = getString(ARG_CATEGORY)!!
        }
    }

    override fun onResume() {
        super.onResume()
        activityViewModel?.let { activityViewModel ->
            activityViewModel.filtersFabState.addSource(viewModel.filtersFabState) {
                activityViewModel.filtersFabState.value = it
            }
            activityViewModel.currentCategoryProductsCount.addSource(viewModel.totalProductsCount) {
                activityViewModel.currentCategoryProductsCount.value = parentCategoryId to it
            }
        }
        viewModel.onFiltersFabExpanded(true)
    }

    override fun onPause() {
        super.onPause()
        activityViewModel?.filtersFabState?.removeSource(viewModel.filtersFabState)
        activityViewModel?.currentCategoryProductsCount?.removeSource(viewModel.totalProductsCount)
    }

    override val recommendationScreenTag: RecommendationScreenTag = RecommendationScreenTag.SHOP
}
