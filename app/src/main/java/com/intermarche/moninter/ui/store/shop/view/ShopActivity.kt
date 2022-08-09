package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.NoEcommerceViewHolder
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROMOTION
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SHOP
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragment
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelFactory
import com.intermarche.moninter.ui.store.shop.ShopViewModelListener
import com.intermarche.moninter.ui.store.shop.defaultList.ShopProductDefaultListFragment
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

class ShopActivity :
    NavigableShoppingCartToolbarActivity(
        R.layout.product_shop_activity,
        Type.SHELVES,
        useNavigableCoordinatorLayout = false
    ),
    QuantityPickerDialog.OnDialogInteractionListener,
    BaseListProductFragment.Delegate,
    ShopViewModelListener,
    ChooseBetweenShoppingListsDialogFragmentCallback {

    companion object {
        private const val ARG_SHOP_ID = "x-shop_id"
        private const val ARG_SHOP_IMAGE_URL = "x-image_url"
        private const val ARG_CONTEXT_TYPE = "x-context-type"
        private const val ARG_AUCTION_ID = "x-auction-id"
        private const val DISPLAY_HOME = "showHomeAsUp"

        fun createIntent(
            source: Context,
            shopId: String,
            imageUrl: String? = null,
            contextType: Type = Type.SHELVES,
            auctionId: String? = null,
            displayHome: Boolean? = null
        ) = source.intentFor<ShopActivity>().apply {
            putExtra(ARG_SHOP_ID, shopId)
            putExtra(ARG_CONTEXT_TYPE, contextType)
            putExtra(ARG_AUCTION_ID, auctionId)
            imageUrl?.let { putExtra(ARG_SHOP_IMAGE_URL, it) }
            putExtra(DISPLAY_HOME, displayHome)
        }
    }

    @Inject
    lateinit var viewModelFactory: ShopViewModelFactory
    val viewModel by viewModels<ShopViewModel> { viewModelFactory }

    override val bindings by bind<ProductShopActivityBinding>(R.id.product_shop_activity)
    private val viewManager by unsafeLazy {
        ShopViewManager(
            rootView,
            supportFragmentManager,
            tagManager
        )
    }
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val noEcommerceViewHolder = NoEcommerceViewHolder {
        goTo(StoreLocatorActivityResultContract().createIntent(this@ShopActivity, StoreType.DRIVE))
    }

    private var isEcomAvailable: Boolean = true

    private val disposables = CompositeDisposable()
    private lateinit var shopId: String
    private var shopImageUrl: String? = null
    private var showHomeAsUp: Boolean? = null
    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        // Set nav bar type before super.onCreate, which will actually select the right tab.
        (intent.getSerializableExtra(ARG_CONTEXT_TYPE) as? Type)?.let { type = it }
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        shopId = intent.extras?.getString(ARG_SHOP_ID) ?: ""
        shopImageUrl = intent.extras?.getString(ARG_SHOP_IMAGE_URL)
        showHomeAsUp = intent.extras?.getBoolean(DISPLAY_HOME)
        viewModel.listener = this
        bindings.model = viewModel
        bindings.noEcommerceViewHolder = noEcommerceViewHolder

        when (showHomeAsUp) {
            true -> {
                setDisplayHomeAsUpEnabled(false)
            }
            else -> {
                setDisplayHomeAsUpEnabled(true)
            }
        }

        bindings.fabFilter.setContent {
            FABFiltersComponent(state = viewModel.filtersFabState) {
                viewManager.currentFragment?.viewModel?.let {
                    FiltersFragment.show(it.getFiltersViewModelFactory(), supportFragmentManager)
                }
            }
        }

        viewModel.currentCategoryProductsCount.observe(this) { (categotyId, productsCount) ->
            viewManager.setTabTitle(categotyId, productsCount)
        }

        viewModel.bannerImageRedirectionUrlObserver.observe(
            this,
            Observer {
                openCustomTab(it)
            }
        )
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.expandToolbar.collectLatest {
                    Timber.e("collapseToolbar $it")
                    bindings.familiesAppBar.setExpanded(it, true)
                }
            }
        }
    }

    fun setDisplayHomeAsUpEnabled(booleanValue: Boolean) =
        supportActionBar?.setDisplayHomeAsUpEnabled(booleanValue)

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
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.isEcommerceAvailable()"
                )
            })

        disposables += viewModel.observeShoppingCart()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                { shoppingCartInfo -> shoppingCartView.update(shoppingCartInfo) },
                { error -> Timber.w(error) }
            )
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
                        if (shop.categories.isNotEmpty()) {
                            if (!bindings.familiesContainer.isVisible) {
                                bindings.familiesContainer.show(true)
                            }
                            viewManager.setShop(shop)
                            bindings.emptyStateViewModel = null
                        } else {
                            if (shop.defaultCategoryProducts.isNullOrEmpty()) {
                                bindings.emptyStateViewModel = EmptyStateViewModel(
                                    imageRes = R.drawable.img_no_product,
                                    titleRes = R.string.shop_no_product
                                )
                            } else {
                                if (!bindings.defaultList.isVisible) {
                                    bindings.familiesContainer.hide()
                                    bindings.defaultList.show(true)
                                    supportFragmentManager.beginTransaction()
                                        .replace(
                                            R.id.default_list,
                                            ShopProductDefaultListFragment()
                                        )
                                        .commit()
                                }
                            }
                        }
                        viewModel.getBannerImage(
                            shopId = shopId,
                            imageUrl = shop.images.headerImageUrl
                                ?: shopImageUrl
                        )
                    }
                    state.error -> {
                        val error = state.asError()
                        if (!isEcomAvailable) {
                            bindings.noEcommerceViewHolder?.visible?.set(true)
                        } else {
                            val emptyStateViewModel =
                                if (error.throwable is ServiceNotFoundException) {
                                    EmptyStateViewModel(
                                        imageRes = R.drawable.img_no_product,
                                        titleRes = R.string.shop_no_product
                                    )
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
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeShop()"
                )
            })
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    override fun onBackPressed() {
        handleBack()
    }

    override fun onDestroy() {
        tagContext.updateBoutiquePageName(null)
        tagContext.updateBoutiquePageCategory(null)
        tagContext.updateBoutiquePageId(null)
        super.onDestroy()
    }

    override fun onSupportNavigateUp() = finish().let { true }

    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.tagAddToCart(product, 1, 0, auctionId = intent.getStringExtra(ARG_AUCTION_ID))
    }

    override fun showQuantityPicker(product: Product, offerId: String?, auctionId: String?) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.shoppingCart.getShoppingCartItemQuantity(
                productId = product.getIdProduct(offerId), offerId = offerId
            ),
            offerId = offerId,
            auctionId = intent.getStringExtra(ARG_AUCTION_ID)
        )
    }

    /* ****************************************
     * Details
     * ****************************************/
    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        view: ViewGroup
    ) {
        tagManager.sendProductClickECom(
            product = productItemViewModel.cellModel.product,
            quantity = viewModel.getShoppingCartItem(productItemViewModel.cellModel.product.getIdProduct())?.quantityIncrementCount
                ?: 0
        )
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view)
        this.window.applyDefaultTransitions()
        val openFrom = if (isPromotionsById(shopId)) FROM_PROMOTION else FROM_SHOP
        startActivity(
            ProductDetailsActivity.createIntent(
                this,
                productItemViewModel.cellModel.product,
                openFrom,
                quantityTextInitial = if (productItemViewModel.isProductInCart.get())
                    productItemViewModel.quantityLabel.get() else ""
            ),
            activityOptions.toBundle()
        )
    }

    override fun onSearch() {
        goTo(SearchActivity.createIntent(this))
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
