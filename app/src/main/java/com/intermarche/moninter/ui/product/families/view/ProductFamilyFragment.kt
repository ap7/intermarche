package com.intermarche.moninter.ui.product.families.view

import android.os.Bundle
import android.view.View
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.RetailMediaFromCalled
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.SimplifiedProductCategory
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.retailmedia.DiptyqueV2
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.retailmedia.Marronniers
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.families.ProductListViewModelFamilyFactory
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.productList.ShelfWineConfig
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV2ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueViewModel
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ContributionTileViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EndCapViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.AdsPlacementProvider
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DisplayPlacement
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.FamilyPlacement
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_REPEAT_AFTER
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getXanderUserAgent
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.properties.Delegates

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions")
class ProductFamilyFragment :
    BaseListProductFragment<ProductListViewModelFamilyFactory>(R.layout.product_families_fragment) {

    companion object {
        private const val ARG_FAMILY_CATEGORY = "x-family-category"
        private const val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private const val ARG_SHELF_CATEGORY = "x-shelf-category"
        private const val ARG_UNIVERSE_ID_CATEGORY = "x-shelf-univer-id"
        private const val ARG_PRE_SELECTED_FILTERS_IDS = "x-shelf-preselected-filters-ids"

        fun newInstance(
            category: SimplifiedProductCategory,
            shelf: SimplifiedProductCategory,
            universe: String,
            universeId: Int,
            preselectFiltersIds: List<String> = emptyList(),
        ) = ProductFamilyFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_FAMILY_CATEGORY, category)
                putParcelable(ARG_SHELF_CATEGORY, shelf)
                putString(ARG_UNIVERSE_CATEGORY, universe)
                putInt(ARG_UNIVERSE_ID_CATEGORY, universeId)
                putStringArrayList(ARG_PRE_SELECTED_FILTERS_IDS, ArrayList(preselectFiltersIds))
            }
        }
    }

    private lateinit var family: SimplifiedProductCategory
    private lateinit var shelf: SimplifiedProductCategory
    private lateinit var universeName: String
    private var universeId by Delegates.notNull<Int>()

    override val luckyCartPosition: Int = LUCKY_CART_BANNER_POSITION
    override val luckyCartRepeatAfter: Int = LUCKY_CART_REPEAT_AFTER
    private val retailMediaFromCalled: RetailMediaFromCalled =
        RetailMediaFromCalled.RAYON

    private val activityViewModel: ProductFamiliesViewModel? by lazy {
        (activity as? ProductFamiliesActivity)?.viewModel
    }
    private var diptyqueViewModel: DiptyqueViewModel? = null

    private val compositeDisposable = CompositeDisposable()

    private val endCapsProductListener: FavouriteProductsViewModel.ProductRegularListener by lazy {
        object : FavouriteProductsViewModel.ProductRegularListener {

            override fun onShoppingCartClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                (this@ProductFamilyFragment).onShoppingCartClick(
                    model = model,
                    adTrackingMetaData = adTrackingMetaData,
                )
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                this@ProductFamilyFragment.onShoppingCartQuantityClick(
                    model,
                    adTrackingMetaData,
                )
            }

            override fun onAddToShoppingListClick(
                product: Product,
            ) {
                this@ProductFamilyFragment.onAddToFavouriteListClick(product)
            }

            override fun onRecommendationClick(product: Product) {
                // NOTHING TO DO
            }

            override fun onShowDetails(
                product: Product,
            ) {
                showAllEndCapProducts()
            }
        }
    }

    private val adsPlacementProvider: AdsPlacementProvider by lazy { AdsPlacementProvider() }

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            family = getParcelable(ARG_FAMILY_CATEGORY)!!
            shelf = getParcelable(ARG_SHELF_CATEGORY)!!
            universeName = getString(ARG_UNIVERSE_CATEGORY)!!
            universeId = getInt(ARG_UNIVERSE_ID_CATEGORY)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.updateWineProposalConfiguration(
            config = ShelfWineConfig(
                idFamille = family.id.toString(),
                idCategory = shelf.id.toString(),
            ),
        )
        viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
            viewLifecycleOwner.repeatOnLifecycle(State.RESUMED) {
                viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
                    viewModel.endCapProductsFlow.collectLatest { products ->
                        activityViewModel?.let { parentViewModel ->
                            parentViewModel.updateEndCapProduct(products)
                            products.firstOrNull()?.let { product ->
                                handleEndCapBloc(product, parentViewModel)
                            } ?: run {
                                withContext(uiDispatcher) {
                                    productListViewManager.updateEndCap(null)
                                }
                            }
                        }
                    }
                }
                viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
                    viewModel.contributionTilesStateFlow.collectLatest { editorialTiles ->
                        val contributionTileViewModels = editorialTiles.map { tile ->
                            ContributionTileViewModel(
                                contributionTile = tile,
                                tagManager = tagManager,
                                redirectHandler = { uri ->
                                    (activity as? BaseActivity)?.redirect(uri)
                                },
                            )
                        }
                        withContext(uiDispatcher) {
                            productListViewManager.updateEditorialTiles(contributionTileViewModels)
                        }
                    }
                }
            }
        }
    }

    private suspend fun handleEndCapBloc(
        product: Product,
        parentViewModel: ProductFamiliesViewModel,
    ) {
        val endCapHolder = withContext(backgroundDispatcher) {
            val holder = EndCapViewModel(
                shoppingCart = parentViewModel.shoppingCart,
                onlinePreferences = parentViewModel.onlinePreferences,
                androidResources = AndroidResources(requireContext()),
                tagManager = tagManager,
                product = product,
                productListener = endCapsProductListener,
                showAllEndCapProducts = ::showAllEndCapProducts,
            )
            tagManager.tagEcommerceEndCapProductImpression(
                products = listOf(product),
                shoppingCart = parentViewModel.shoppingCart,
            )
            holder
        }
        withContext(uiDispatcher) {
            productListViewManager.updateEndCap(endCapHolder)
        }
    }

    private fun showAllEndCapProducts() {
        activityViewModel?.showAllEndCapProducts()
    }

    private fun buildRetailMediaRequest(selectedFilters: List<Query.Filter>): RetailMediaRequest {
        val userAgent = activity?.getXanderUserAgent()
        return RetailMediaRequest(
            firstCategoryId = universeId.toString(),
            secondCategoryId = shelf.id.toString(),
            thirdCategoryId = family.id.toString(),
            filterId = selectedFilters.firstOrNull()?.id,
            userAgent = userAgent,
            placementID = adsPlacementProvider.resolvePlacementId(FamilyPlacement),
        )
    }

    override fun manageRetailMedia(selectedFilters: List<Query.Filter>) {
        super.manageRetailMedia(selectedFilters)
        if (diptyqueViewModel != null) return
        activityViewModel?.let { safeActivityViewModel ->
            val diptyqueRequest = buildRetailMediaRequest(selectedFilters)
            val displayRequest =
                diptyqueRequest.copy(
                    placementID = adsPlacementProvider.resolvePlacementId(DisplayPlacement),
                )
            compositeDisposable += safeActivityViewModel.fetchRetailMedia(
                if (FeatureFlippingConfig.isDisplayHelenaEnabled()) {
                    listOf(
                        diptyqueRequest,
                        displayRequest,
                    )
                } else {
                    listOf(diptyqueRequest)
                },
            )
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ retailAdFormat ->
                    handleRetailMediaResponse(retailAdFormat, safeActivityViewModel)
                }, {
                })
        }
    }

    private val retailMediaAdProductListener: FavouriteProductsViewModel.ProductRegularListener by lazy {
        object : FavouriteProductsViewModel.ProductRegularListener {

            override fun onShoppingCartClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                (this@ProductFamilyFragment).onShoppingCartClick(model, adTrackingMetaData)
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                this@ProductFamilyFragment.onShoppingCartQuantityClick(
                    model = model,
                    adTrackingMetaData = adTrackingMetaData,
                )
            }

            override fun onAddToShoppingListClick(
                product: Product,
            ) {
                this@ProductFamilyFragment.onAddToFavouriteListClick(product)
            }

            override fun onRecommendationClick(product: Product) {
                // NOTHING TO DO
            }

            override fun onShowDetails(
                product: Product,
            ) {
                activity?.goTo(
                    ProductDetailsActivity.createIntent(
                        requireContext(),
                        product,
                        null,
                    ),
                )
            }
        }
    }

    private fun handleRetailMediaResponse(
        retailAdFormat: RetailMediaAdFormat,
        activityViewModel: ProductFamiliesViewModel,
    ) {
        when (retailAdFormat) {
            is DisplayFormat -> {
                productListViewManager.setDisplay(retailAdFormat)
                activity?.let {
                    tagManager.sendRetailMediaImpression(
                        retailAdFormat.retailMediaAd,
                        from = retailMediaFromCalled,
                    )
                }
            }

            is DiptyqueV2 -> {
                diptyqueViewModel = DiptyqueV2ViewModel(
                    shoppingCart = activityViewModel.shoppingCart,
                    androidResources = AndroidResources(requireContext()),
                    onlinePreferences = activityViewModel.onlinePreferences,
                    diptyqueV2 = retailAdFormat,
                    productListener = retailMediaAdProductListener,
                    tagManager = tagManager,
                ).also {
                    productListViewManager.setDiptyque(it)
                    activity?.let { _ ->
                        tagManager.sendRetailMediaImpression(
                            retailAdFormat.retailMediaAd,
                            from = retailMediaFromCalled,
                        )
                    }
                }
            }

            is Quadriptique, is Marronniers -> {
                // Nothing to Do
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activityViewModel?.let { activityViewModel ->
            activityViewModel.currentCategoryProductsCount.addSource(viewModel.totalProductsCount) {
                activityViewModel.currentCategoryProductsCount.value = family.id to it
            }
        }
    }

    override fun onPause() {
        super.onPause()
        activityViewModel?.currentCategoryProductsCount?.removeSource(viewModel.totalProductsCount)
    }

    override fun onDestroy() {
        (diptyqueViewModel as? RetailFormatViewModel)?.dispose()
        compositeDisposable.clear()
        super.onDestroy()
    }

    override fun getIdLuckyCart(): String = shelf.id.toString()

    @Inject
    override lateinit var viewModelFactory: ProductListViewModelFamilyFactory
    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override suspend fun shouldAddLuckyCart(): Boolean {
        return withContext(backgroundDispatcher) {
            FeatureFlippingConfig.isLuckyCartProductListEnabled()
        }
    }

    override fun setCategory() {
        val autoSelectedFilterIds =
            arguments?.getStringArrayList(ARG_PRE_SELECTED_FILTERS_IDS) ?: emptyList<String>()
        viewModel.setCategory(family.id, autoSelectedFilterIds)
    }

    override val recommendationScreenTag: RecommendationScreenTag = RecommendationScreenTag.RAYON
}
