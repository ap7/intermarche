package com.intermarche.moninter.ui.product.families.view

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.SimplifiedProductCategory
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.retailmedia.Dyptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.criteo.ButterFlyViewModelContainer
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.families.ProductListViewModelFamilyFactory
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.LUCKY_CART_REPEAT_AFTER
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.DyptiqueViewModel
import com.intermarche.moninter.ui.shared.views.product.RetailFormatInteractionListener
import com.intermarche.moninter.ui.utils.clickhandler.handleShopRedirection
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.getXanderUserAgent
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.safeGet
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlin.properties.Delegates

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
    private var dyptiqueViewModel: DyptiqueViewModel? = null

    val compositeDisposable = CompositeDisposable()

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
        sharedViewModel.butterflyViewModel.stoFormat.observe(viewLifecycleOwner, { butterFlyModel ->
            productListViewManager.addCriteoButterFly(butterFlyModel)
        })
    }

    private fun buildRetailMediaRequest(selectedFilters: List<Query.Filter>): RetailMediaRequest {
        val userAgent = activity?.getXanderUserAgent()
        return RetailMediaRequest(
            firstCategoryId = universeId.toString(),
            secondCategoryId = shelf.id.toString(),
            thirdCategoryId = family.id.toString(),
            filterId = selectedFilters.firstOrNull()?.id,
            userAgent = userAgent,
            placementID = if (BuildConfig.DEBUG)
                BannerConfig.FAMILY_PLACEMENT_ID_DEBUG
            else BannerConfig.FAMILY_PLACEMENT_ID_RELEASE
        )
    }

    override fun manageRetailMedia(selectedFilters: List<Query.Filter>) {
        super.manageRetailMedia(selectedFilters)
        if (dyptiqueViewModel != null) return
        activityViewModel?.let { safeActivityViewModel ->
            val dyptiqueRequest = buildRetailMediaRequest(selectedFilters)
            val displayRequest =
                dyptiqueRequest.copy(
                    placementID = if (BuildConfig.DEBUG)
                        BannerConfig.DISPLAY_PLACEMENT_ID_DEBUG
                    else BannerConfig.DISPLAY_PLACEMENT_ID_RELEASE
                )
            compositeDisposable += safeActivityViewModel.fetchRetailMedia(
                if (FeatureFlippingConfig.isDisplayHelenaEnabled()) listOf(
                    dyptiqueRequest,
                    displayRequest
                ) else listOf(dyptiqueRequest)
            )
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ retailAdFormatOp ->
                    handleRetailMediaResponse(retailAdFormatOp, safeActivityViewModel)
                }, {
                })
        }
    }

    private fun handleRetailMediaResponse(
        retailAdFormatOp: Optional<RetailMediaAdFormat>,
        activityViewModel: ProductFamiliesViewModel
    ) {
        when (val retailAdFormat = retailAdFormatOp.safeGet()) {
            is Dyptique -> {
                dyptiqueViewModel = DyptiqueViewModel(
                    dyptique = retailAdFormat,
                    shoppingCart = activityViewModel.shoppingCart,
                    androidResources = AndroidResources(requireContext()),
                    onlinePreferences = activityViewModel.onlinePreferences,
                    retailFormatInteractionListener = object :
                        RetailFormatInteractionListener {
                        override fun onRedirectionClicked(shopId: String) {
                            activity?.handleShopRedirection(shopId)
                        }
                    },
                    productListener = object :
                        FavouriteProductsViewModel.ProductRegularListener {

                        override fun onShoppingCartClick(
                            model: CellProductModel,
                            stoFormat: StoFormat?
                        ) {
                            (this@ProductFamilyFragment).onShoppingCartClick(model)
                        }

                        override fun onShoppingCartQuantityClick(
                            model: CellProductModel,
                            stoFormat: StoFormat?
                        ) {
                            this@ProductFamilyFragment.onShoppingCartQuantityClick(
                                model,
                                stoFormat
                            )
                        }

                        override fun onAddToFavouriteListClick(
                            product: Product,
                            stoFormat: StoFormat?
                        ) {
                            this@ProductFamilyFragment.onAddToFavouriteListClick(product)
                        }

                        override fun onRecommendationClick(product: Product) {
                            // NOTHING TO DO
                        }

                        override fun onShowDetails(
                            productItemViewModel: ProductItemViewModel,
                            productCellLayout: ViewGroup,
                            stoFormat: StoFormat?
                        ) {
                            this@ProductFamilyFragment.onShowDetails(
                                productItemViewModel,
                                productCellLayout,
                                null
                            )
                        }
                    },
                    tagManager = tagManager,
                    fromCalled = retailMediaFromCalled
                ).also {
                    productListViewManager.setDyptique(it)
                    activity?.let { context ->
                        tagManager.sendRetailMediaImpression(
                            context,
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
                        it,
                        retailAdFormat.retailMediaAd,
                        from = retailMediaFromCalled

                    )
                }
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
        dyptiqueViewModel?.dispose()
        compositeDisposable.clear()
        super.onDestroy()
    }

    override fun getIdLuckyCart(): String = shelf.id.toString()

    @Inject
    override lateinit var viewModelFactory: ProductListViewModelFamilyFactory
    val sharedViewModel by activityViewModels<ButterFlyViewModelContainer>()

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun shouldAddLuckyCart() = true

    override fun setCategory() {
        viewModel.setCategory(family.id)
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
