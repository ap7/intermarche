package com.intermarche.moninter.ui.store.shop.view

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.ui.platform.ComposeView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.lifecycle.Observer
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.product.ProductListResultBase
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.rxkotlin.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.*
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROMOTION
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SHOP
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.filter.*
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelListener
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class ShopActivity : NavigableShoppingCartToolbarActivity(R.layout.product_shop_activity, Type.SHELVES, useNavigableCoordinatorLayout = false),
        QuantityPickerDialog.OnDialogInteractionListener,
        BaseListProductFragment.Delegate,
        ShopViewModelListener,
        ChooseBetweenShoppingListsDialogFragmentCallback {


    companion object {
        private const val ARG_SHOP_ID = "x-shop_id"
        private const val ARG_SHOP_IMAGE_URL = "x-image_url"
        private const val ARG_CONTEXT_TYPE = "x-context-type"

        fun createIntent(source: Activity, shopId: String, imageUrl: String? = null, contextType: Type = Type.SHELVES) = source.intentFor<ShopActivity>().apply {
            putExtra(ARG_SHOP_ID, shopId)
            putExtra(ARG_CONTEXT_TYPE, contextType)
            imageUrl?.let { putExtra(ARG_SHOP_IMAGE_URL, it) }

        }
    }

    @Inject
    lateinit var viewModel: ShopViewModel
    override val bindings by bind<ProductShopActivityBinding>(R.id.product_shop_activity)
    private val viewManager by unsafeLazy { ShopViewManager(rootView, supportFragmentManager, tagManager) }
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val noEcommerceViewHolder = NoEcommerceViewHolder {
        goTo(StoreLocatorActivity.createIntent(this@ShopActivity))
    }

    private var isEcomAvailable: Boolean = true

    private val filterDrawerManager by unsafeLazy {
        FilterDrawerManager(drawerLayout,
                            navigationDrawerContentView,
                            onFiltersSelectionUpdate = {
                                tagContext.updatePageFilter(it)
                                tagManager.tagScreenView(this, screenName)
                                viewManager.currentFragment?.applyFilters(it)
                            },
                            onFilterClosed = ::onFilterClosed)
    }

    private val sortDrawerManager by unsafeLazy {
        SortOrderDrawerManager(drawerLayout, navigationDrawerContentView).apply {
            onSortChangedListener = { sort ->
                tagContext.updatePageSort(sort)
                tagManager.tagScreenView(this@ShopActivity, screenName)
                viewManager.currentFragment?.applySort(sort)
            }
        }
    }

    private val disposables = CompositeDisposable()
    private lateinit var shopId: String
    private var shopImageUrl: String? = null
    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    @ExperimentalAnimationApi
    override fun onCreate(savedInstanceState: Bundle?) {
        // Set nav bar type before super.onCreate, which will actually select the right tab.
        (intent.getSerializableExtra(ARG_CONTEXT_TYPE) as? Type)?.let { type = it }
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        shopId = intent.extras?.getString(ARG_SHOP_ID) ?: ""
        shopImageUrl = intent.extras?.getString(ARG_SHOP_IMAGE_URL)
        viewModel.listener = this
        bindings.model = viewModel
        bindings.noEcommerceViewHolder = noEcommerceViewHolder
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (FeatureFlippingConfig.isFilterButtonEnabled()) {
            bindings.fabFilter.setContent {
                FABFiltersComponent(
                    state = viewModel.filtersFabState
                ) {
                    viewManager.currentFragment?.viewModel?.let {
                        FiltersFragment.show(it as BaseParentFiltersViewModel<ProductListResultBase>, supportFragmentManager)
                    }
                }
            }
            bindings.fabFilter.visibility = View.VISIBLE

            viewModel.currentCategoryProductsCount.observe(this) { (categotyId, productsCount) ->
                viewManager.setTabTitle(categotyId, productsCount)
            }
        }

        viewModel.bannerImageRedirectionUrlObserver.observe(this, Observer {
            openCustomTab(it)
        })
        viewModel.alertUserToConnect.observe(this, Observer {
            if (it == true) {
                displaySnackbar(string.alert_to_connect_add_to_cart)
            }
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()

        disposables += viewModel.isEcommerceAvailable()
                .subscribe({
                               isEcomAvailable = it
                               if (!isEcomAvailable) {
                                   bindings.noEcommerceViewHolder?.visible?.set(true)
                               } else {
                                   bindings.noEcommerceViewHolder?.visible?.set(false)
                                   observeShop()
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.isEcommerceAvailable()")
                           })

        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { shoppingCartInfo -> shoppingCartView.update(shoppingCartInfo) },
                        { error -> Timber.w(error) })
    }

    private fun observeShop() {
        disposables += viewModel.observeShop(shopId, shopImageUrl)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                               when {
                                   state.success -> state.asSuccess().data.let { shop ->
                                       title = shop.title
                                       tagContext.updatePageShopName(shop.title)
                                       bindings.isGlobalLoading = false
                                       if (shop.defaultCategoryProducts.isNullOrEmpty()) {
                                           bindings.emptyStateViewModel = EmptyStateViewModel(imageRes = R.drawable.img_no_product, titleRes = R.string.shop_no_product)
                                       } else {
                                           viewManager.setShop(shop)
                                           bindings.emptyStateViewModel = null
                                       }
                                       viewModel.getBannerImage(shopId = shopId, imageUrl = shop.images.headerImageUrl
                                               ?: shopImageUrl)
                                   }
                                   state.error -> {
                                       val error = state.asError()
                                       if (!isEcomAvailable) {
                                           bindings.noEcommerceViewHolder?.visible?.set(true)
                                       } else {
                                           val emptyStateViewModel =
                                                   if (error.throwable is ServiceNotFoundException) {
                                                       EmptyStateViewModel(imageRes = R.drawable.img_no_product,
                                                                           titleRes = R.string.shop_no_product)
                                                   } else {
                                                       EmptyStateViewModel(
                                                               titleRes = error.throwable.toCommonErrorStringRes(),
                                                               actions = listOf(
                                                                       ActionViewModel(
                                                                               actionRes = R.string.retry,
                                                                               onClick = { viewModel.retry() }
                                                                       )
                                                               )
                                                       )
                                                   }
                                           bindings.emptyStateViewModel = emptyStateViewModel
                                       }
                                       bindings.isGlobalLoading = false
                                   }
                                   else -> {
                                       if (!isEcomAvailable) {
                                           bindings.noEcommerceViewHolder?.visible?.set(true)
                                       } else {
                                           bindings.emptyStateViewModel = null
                                           bindings.isGlobalLoading = true
                                       }
                                   }

                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeShop()")
                           })
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    override fun onBackPressed() {
        if (filterDrawerManager.isOpen()) filterDrawerManager.close()
        else handleBack()
    }

    override fun onSupportNavigateUp() = finish().let { true }


    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
        tagManager.sendAddToCartECom(product, this, 1, 0)

    }

    override fun showQuantityPicker(product: Product, offerId: String?, stoFormat: StoFormat?) {
        QuantityPickerDialog.show(this, product, viewModel.shoppingCart.getShoppingCartItemQuantity(productId = product.getIdProduct(offerId), offerId = offerId), offerId = offerId, stoFormat = stoFormat)
    }


    /* ***************** */
    /*   Filters & Sort  */
    /* ***************** */

    override fun showFilters(data: Observable<State<Pair<List<UiFilterGroup>, Int>>>) {
        filterDrawerManager.bind(data.map { state -> state.map { SearchFilterViewManager.Model(it.first, it.second) } })
    }

    override fun showSort() {
        sortDrawerManager.openDrawer()
    }

    private fun onFilterClosed() = tagManager.sendFilterButtonPressed()

    /* ****************************************
     * Details
     * ****************************************/
    override fun onShowDetails(productItemViewModel: ProductItemViewModel, view: ViewGroup, stoFormat: StoFormat?) {
        tagManager.sendOpenProductCriteo(productItemViewModel.cellModel.product, null)
        tagManager.sendProductClickECom(product = productItemViewModel.cellModel.product, context = this, quantity = viewModel.getShoppingCartItem(productItemViewModel.cellModel.product.getIdProduct())?.quantityIncrementCount
                ?: 0)
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view)
        this.window.applyDefaultTransitions()
        val openFrom = if (isPromotionsById(shopId)) FROM_PROMOTION else FROM_SHOP
        startActivity(ProductDetailsActivity.createIntent(this, productItemViewModel.cellModel.product, openFrom,
                quantityTextInitial = if (productItemViewModel.isProductInCart.get()) productItemViewModel.quantityLabel.get() else "", stoFormat = stoFormat), activityOptions.toBundle())
    }

    override fun onSearch() {
        goTo(SearchActivity.createIntent(this))

    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

    //override fun updateFilterInfo(familyId: Int, productsCount: Int, filtersCount: Int) {
    //    if (viewManager.isSelectedFamily(familyId)) {
    //        viewModel.filtersCount.value = filtersCount
    //    }
    //}
}
