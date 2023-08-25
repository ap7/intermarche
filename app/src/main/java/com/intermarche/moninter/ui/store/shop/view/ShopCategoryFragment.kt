package com.intermarche.moninter.ui.store.shop.view

import android.os.Bundle
import androidx.fragment.app.activityViewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.AddToCartFrom
import com.intermarche.moninter.analytics.RetailMediaFromCalled
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.PROMO_SHOP_ID
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.retailmedia.DiptyqueV2
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.retailmedia.Marronniers
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.productList.ShopWineConfig
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.retailmedia.MarronniersViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.AdsPlacementProvider
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_BANNER_SHOP
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_REPEAT_AFTER
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.ShopPlacement
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.store.shop.ProductListViewModelShopFactory
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelFactory
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getXanderUserAgent
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ShopCategoryFragment :
    BaseListProductFragment<ProductListViewModelShopFactory>(
        R.layout.product_shop_categories_fragment,
    ),
    ProductListViewManager.Callbacks {

    @Inject
    override lateinit var viewModelFactory: ProductListViewModelShopFactory

    @Inject
    lateinit var shopViewModelFactory: ShopViewModelFactory

    @Inject
    lateinit var shoppingCart: ShoppingCart

    @Inject
    lateinit var onlinePreferences: OnlinePreferences
    val retailMediaFromCalled: RetailMediaFromCalled =
        RetailMediaFromCalled.SHOP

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

    private var marronniersViewModel: MarronniersViewModel? = null
    private val retailMediaAdProductListener: FavouriteProductsViewModel.ProductRegularListener by lazy {
        object : FavouriteProductsViewModel.ProductRegularListener {

            override fun onShoppingCartClick(
                model: CellProductModel,
                auctionId: String?,
            ) {
                (this@ShopCategoryFragment).onShoppingCartClick(model, auctionId)
                tagManager.tagAddToCart(
                    product = model.product,
                    newQuantity = 1,
                    oldQuantity = 0,
                    from = AddToCartFrom.ADS_MARRONNIERS,
                )
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                auctionId: String?,
            ) {
                this@ShopCategoryFragment.onShoppingCartQuantityClick(
                    model,
                    auctionId,
                )
            }

            override fun onAddToFavouriteListClick(
                product: Product,
            ) {
                this@ShopCategoryFragment.onAddToFavouriteListClick(product)
            }

            override fun onRecommendationClick(product: Product) {
                // NOTHING TO DO
            }

            override fun onShowDetails(
                productItemViewModel: ProductItemViewModel,
            ) {
                val product = productItemViewModel.cellModel.product
                activity?.goTo(
                    ProductDetailsActivity.createIntent(
                        context = requireContext(),
                        product = product,
                        from = null,
                    ),
                )
                marronniersViewModel?.resolveProductPosition(productItemViewModel)?.let {
                    tagManager.tagEcommerceMarronniersProductSelection(product, it)
                }
            }
        }
    }
    private val adsPlacementProvider: AdsPlacementProvider by lazy { AdsPlacementProvider() }

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun getIdLuckyCart(): String {
        return parentShopId
    }

    override suspend fun shouldAddLuckyCart(): Boolean {
        withContext(Dispatchers.IO) {
        }
        return parentShopId == PROMO_SHOP_ID &&
            FeatureFlippingConfig.isLuckyCartProductListEnabled()
    }

    override fun setCategory() {
        viewModel.setCategory(parentShopId, parentCategoryId)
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
        viewModel.updateWineProposalConfiguration(config = ShopWineConfig(parentShopId))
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

    override fun manageRetailMedia(selectedFilters: List<Filter>) {
        super.manageRetailMedia(selectedFilters)
        if (FeatureFlippingConfig.isLameMarronniersEnabled()) {
            val marroniersAdsRequest = buildRetailMediaRequest(selectedFilters)
            disposables += activityViewModel.fetchRetailMedia(listOf(marroniersAdsRequest))
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ retailAdFormat ->
                    handleRetailMediaResponse(retailAdFormat)
                }, {
                })
        }
    }

    private fun handleRetailMediaResponse(
        retailAdFormat: RetailMediaAdFormat,
    ) {
        when (retailAdFormat) {
            is Marronniers -> {
                marronniersViewModel = MarronniersViewModel(
                    shoppingCart = shoppingCart,
                    androidResources = AndroidResources(requireContext()),
                    onlinePreferences = onlinePreferences,
                    marronniers = retailAdFormat,
                    productListener = retailMediaAdProductListener,
                    tagManager = tagManager,
                ).also {
                    productListViewManager.updateMarroniersAds(it)
                    activity?.let { context ->
                        tagManager.sendRetailMediaImpression(
                            retailAdFormat.retailMediaAd, from = retailMediaFromCalled,
                        )
                        tagManager.tagEcommerceMarronniersProductImpression(
                            products = retailAdFormat.products, shoppingCart = shoppingCart,
                        )
                    }
                }
            }

            is DisplayFormat, is DiptyqueV2, is Quadriptique -> Unit
        }
    }

    private fun buildRetailMediaRequest(selectedFilters: List<Query.Filter>): RetailMediaRequest {
        val userAgent = activity?.getXanderUserAgent()
        return RetailMediaRequest(
            searchKeyword = parentShopId,
            filterId = selectedFilters.firstOrNull()?.id,
            userAgent = userAgent,
            placementID = adsPlacementProvider.resolvePlacementId(ShopPlacement),
        )
    }
}
