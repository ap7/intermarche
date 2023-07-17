package com.intermarche.moninter.ui.product.families.view

import android.os.Bundle
import android.view.View
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.SimplifiedProductCategory
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.DiptyqueV1
import com.intermarche.moninter.domain.retailmedia.DiptyqueV2
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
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
import com.intermarche.moninter.ui.product.families.view.wine.WineProposalActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV1ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV2ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueViewModel
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatInteractionListener
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ContributionTileViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EndCapViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.viewmodel.WineProposalViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_REPEAT_AFTER
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.clickhandler.handleShopRedirection
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.intermarche.moninter.utils.getXanderUserAgent
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlin.properties.Delegates
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions")
class ProductFamilyFragment :
    BaseListProductFragment<ProductListViewModelFamilyFactory>(R.layout.product_families_fragment) {

    companion object {
        private const val ARG_FAMILY_CATEGORY = "x-family-category"
        private const val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private const val ARG_SHELF_CATEGORY = "x-shelf-category"
        private const val ARG_UNIVERSE_ID_CATEGORY = "x-shelf-univer-id"

        fun newInstance(
            category: SimplifiedProductCategory,
            shelf: SimplifiedProductCategory,
            universe: String,
            universeId: Int
        ) = ProductFamilyFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_FAMILY_CATEGORY, category)
                putParcelable(ARG_SHELF_CATEGORY, shelf)
                putString(ARG_UNIVERSE_CATEGORY, universe)
                putInt(ARG_UNIVERSE_ID_CATEGORY, universeId)
            }
        }
    }

    private lateinit var family: SimplifiedProductCategory
    private lateinit var shelf: SimplifiedProductCategory
    private lateinit var universeName: String
    private var universeId by Delegates.notNull<Int>()

    override val luckyCartPosition: Int = LUCKY_CART_BANNER_POSITION
    override val luckyCartRepeatAfter: Int = LUCKY_CART_REPEAT_AFTER
    val retailMediaFromCalled: TagManager.RetailMediaFromCalled =
        TagManager.RetailMediaFromCalled.RAYON

    private val activityViewModel: ProductFamiliesViewModel? by lazy {
        (activity as ProductFamiliesActivity?)?.viewModel
    }
    private var diptyqueViewModel: DiptyqueViewModel? = null

    private val compositeDisposable = CompositeDisposable()

    @Inject
    lateinit var wineProvider: WinePartnerProvider

    private val endCapsProductListener: FavouriteProductsViewModel.ProductRegularListener by lazy {
        object : FavouriteProductsViewModel.ProductRegularListener {

            override fun onShoppingCartClick(
                model: CellProductModel,
                auctionId: String?
            ) {
                (this@ProductFamilyFragment).onShoppingCartClick(model, auctionId)
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                auctionId: String?
            ) {
                this@ProductFamilyFragment.onShoppingCartQuantityClick(
                    model,
                    auctionId
                )
            }

            override fun onAddToFavouriteListClick(
                product: Product
            ) {
                this@ProductFamilyFragment.onAddToFavouriteListClick(product)
            }

            override fun onRecommendationClick(product: Product) {
                // NOTHING TO DO
            }

            override fun onShowDetails(
                productItemViewModel: ProductItemViewModel
            ) {
                showAllEndCapProducts()
            }
        }
    }

    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
    private val uiDispatcher: CoroutineDispatcher = Dispatchers.Main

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
            idFamille = family.id.toString(),
            idCategory = shelf.id.toString()
        )
        viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
            viewLifecycleOwner.repeatOnLifecycle(State.RESUMED) {
                viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
                    viewModel.endCapProductsFlow.collectLatest { products ->
                        activityViewModel?.let { parentViewModel ->
                            parentViewModel.updateEndCapProduct(products)
                            products.firstOrNull()?.let { product ->
                                handleEndCapBloc(product, parentViewModel)
                            }
                        }
                    }
                }
                viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
                    viewModel.contributionTilesStateFlow.collectLatest { editorialTiles ->
                        val contributionTileViewModels = editorialTiles.map { tile ->
                            ContributionTileViewModel(
                                contributionTile = tile,
                                redirectHandler = { uri ->
                                    (activity as? BaseActivity)?.redirect(uri)
                                }
                            )
                        }
                        withContext(uiDispatcher) {
                            productListViewManager.updateEditorialTiles(contributionTileViewModels)
                        }
                    }
                }
                viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
                    viewModel.wineProposalState.collectLatest { wineUiData ->
                        val wineProposalViewModel = wineUiData?.let {
                            WineProposalViewModel(
                                wineProposalUiData = it,
                                redirectHandler = { wineItem ->
                                    goTo(
                                        WineProposalActivity.createIntent(
                                            requireContext(),
                                            wineItem
                                        )
                                    )
                                }
                            )
                        }

                        withContext(uiDispatcher) {
                            if (wineProposalViewModel != null) {
                                wineProvider.trackWineProposalImpression()
                            }
                            productListViewManager.updateWineProposal(wineProposalViewModel)
                        }
                    }
                }
            }
        }
    }

    private suspend fun handleEndCapBloc(
        product: Product,
        parentViewModel: ProductFamiliesViewModel
    ) {
        val endCapHolder = withContext(Dispatchers.IO) {
            val holder = EndCapViewModel(
                shoppingCart = parentViewModel.shoppingCart,
                onlinePreferences = parentViewModel.onlinePreferences,
                androidResources = AndroidResources(requireContext()),
                tagManager = tagManager,
                product = product,
                productListener = endCapsProductListener,
                showAllEndCapProducts = ::showAllEndCapProducts
            )
            tagManager.tagEcommerceEndCapProductImpression(
                products = listOf(product), shoppingCart = parentViewModel.shoppingCart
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
            placementID = if (BuildConfig.DEBUG) {
                BannerConfig.FAMILY_PLACEMENT_ID_DEBUG
            } else BannerConfig.FAMILY_PLACEMENT_ID_RELEASE
        )
    }

    override fun manageRetailMedia(selectedFilters: List<Query.Filter>) {
        super.manageRetailMedia(selectedFilters)
        if (diptyqueViewModel != null) return
        activityViewModel?.let { safeActivityViewModel ->
            val diptyqueRequest = buildRetailMediaRequest(selectedFilters)
            val displayRequest =
                diptyqueRequest.copy(
                    placementID = if (BuildConfig.DEBUG) {
                        BannerConfig.DISPLAY_PLACEMENT_ID_DEBUG
                    } else BannerConfig.DISPLAY_PLACEMENT_ID_RELEASE
                )
            compositeDisposable += safeActivityViewModel.fetchRetailMedia(
                if (FeatureFlippingConfig.isDisplayHelenaEnabled()) listOf(
                    diptyqueRequest,
                    displayRequest
                ) else listOf(diptyqueRequest)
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
                auctionId: String?
            ) {
                (this@ProductFamilyFragment).onShoppingCartClick(model, auctionId)
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                auctionId: String?
            ) {
                this@ProductFamilyFragment.onShoppingCartQuantityClick(
                    model,
                    auctionId
                )
            }

            override fun onAddToFavouriteListClick(
                product: Product
            ) {
                this@ProductFamilyFragment.onAddToFavouriteListClick(product)
            }

            override fun onRecommendationClick(product: Product) {
                // NOTHING TO DO
            }

            override fun onShowDetails(
                productItemViewModel: ProductItemViewModel
            ) {
                activity?.goTo(
                    ProductDetailsActivity.createIntent(
                        requireContext(),
                        productItemViewModel.cellModel.product,
                        null
                    )
                )
            }
        }
    }

    private fun handleRetailMediaResponse(
        retailAdFormat: RetailMediaAdFormat,
        activityViewModel: ProductFamiliesViewModel
    ) {
        when (retailAdFormat) {
            is DiptyqueV1 -> {
                diptyqueViewModel = DiptyqueV1ViewModel(
                    diptyque = retailAdFormat,
                    shoppingCart = activityViewModel.shoppingCart,
                    androidResources = AndroidResources(requireContext()),
                    onlinePreferences = activityViewModel.onlinePreferences,
                    retailFormatInteractionListener = object :
                        RetailFormatInteractionListener {
                        override fun onRedirectionClicked(shopId: String) {
                            activity?.handleShopRedirection(shopId, null)
                        }
                    },
                    productListener = retailMediaAdProductListener,
                    tagManager = tagManager,
                    fromCalled = retailMediaFromCalled
                ).also {
                    productListViewManager.setDiptyque(it)
                    activity?.let { _ ->
                        tagManager.sendRetailMediaImpression(
                            retailAdFormat.retailMediaAd,
                            from = retailMediaFromCalled
                        )
                    }
                }
            }
            is DisplayFormat -> {
                productListViewManager.setDisplay(retailAdFormat)
                activity?.let {
                    tagManager.sendRetailMediaImpression(
                        retailAdFormat.retailMediaAd,
                        from = retailMediaFromCalled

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
                    tagManager = tagManager
                ).also {
                    productListViewManager.setDiptyque(it)
                    activity?.let { _ ->
                        tagManager.sendRetailMediaImpression(
                            retailAdFormat.retailMediaAd,
                            from = retailMediaFromCalled
                        )
                    }
                }
            }
            is Quadriptique -> {
                // Nothing to Do
            }
            else -> {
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
        viewModel.setCategory(family.id, universeId)
    }

    override fun sendAddToCart(product: Product) {
        tagManager.sendAddToCartFromUniverses(
            product = product,
            familyName = family.name,
            shelfName = shelf.name,
            universeName = universeName
        )
    }

    override val recommendationScreenTag: RecommendationScreenTag? = RecommendationScreenTag.RAYON
}
