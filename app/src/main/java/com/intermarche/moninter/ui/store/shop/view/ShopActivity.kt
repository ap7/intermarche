package com.intermarche.moninter.ui.store.shop.view

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.*
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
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
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelListener
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.show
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
    private val searchView by lazy {
        findViewById<View>(R.id.toolbar_search).apply {
            setOnClickListener { goTo(SearchActivity.createIntent(this@ShopActivity)) }
        }
    }
    private val noEcommerceView by unsafeLazy {
        findViewById<View>(R.id.not_ecommerce_view).apply {
            findViewById<Button>(R.id.change_store_action).setOnClickListener {
                goTo(StoreLocatorActivity.createIntent(this@ShopActivity))
            }
        }
    }
    private var isEcomAvailable: Boolean = true

    private val shopImageView by bindView<ImageView>(R.id.shop_image)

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

    override fun onCreate(savedInstanceState: Bundle?) {
        // Set nav bar type before super.onCreate, which will actually select the right tab.
        (intent.getSerializableExtra(ARG_CONTEXT_TYPE) as? Type)?.let { type = it }
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        shopId = intent.extras?.getString(ARG_SHOP_ID) ?: ""
        shopImageUrl = intent.extras?.getString(ARG_SHOP_IMAGE_URL)
        viewModel.listener = this
        bindings.model = viewModel
        bindings.notEcommerceView.model = NoEcommerceViewHolder {
            goTo(StoreLocatorActivity.createIntent(this@ShopActivity))
        }
        when {
            isPromotionsById(shopId) -> {
                shopImageView.setImageResource(R.drawable.bg_shop_promotion)
                shopImageView.show()
                tagManager.sendProductListOfFamilyInAllProduct()
            }
            !shopImageUrl.isNullOrBlank() -> {
                shopImageView.loadUrl(shopImageUrl)
                shopImageView.show()
            }
            else -> {
                shopImageView.go()
            }
        }
        noEcommerceView.go()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        observeShop()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()

        disposables += viewModel.isEcommerceAvailable()
                .subscribe({
                               if (isEcomAvailable == false && it) {
                                   bindings.noEcommerceViewHolder?.visible?.set(true)
                                   isEcomAvailable = it
                                   observeShop()
                               } else {
                                   isEcomAvailable = it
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

        disposables += viewModel.observeSearchAvailability()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { isAvailable -> searchView.apply { if (isAvailable) show() else go() } },
                        { error -> Timber.w(error) })

        viewModel.observeSearchAvability()
    }

    fun observeShop() {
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
                                           shopImageView.go()
                                           bindings.emptyStateViewModel = EmptyStateViewModel(imageRes = R.drawable.img_no_product,
                                                                                              titleRes = R.string.shop_no_product)
                                       } else {
                                           viewManager.setShop(shop)
                                           bindings.emptyStateViewModel = null
                                       }

                                       shop.images.headerImageUrl?.let {
                                           shopImageView.loadUrl(it)
                                           shopImageView.show()
                                       } ?: shopImageView.go()

                                   }
                                   state.error -> {
                                       val error = state.asError()
                                       shopImageView.go()
                                       if (!isEcomAvailable) {
                                           bindings.noEcommerceViewHolder?.visible?.set(false)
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
                                           bindings.noEcommerceViewHolder?.visible?.set(false)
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

    override fun showQuantityPicker(product: Product, offerId: String?,stoFormat: StoFormat?) {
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
    override fun onShowDetails(product: Product, view: ProductCellLayout, stoFormat: StoFormat?) {
        tagManager.sendOpenProductCriteo(product, null)
        tagManager.sendProductClickECom(product = product, context = this, quantity = viewModel.getShoppingCartItem(product.getIdProduct())?.quantityIncrementCount
                ?: 0)
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view, toolbar!!)
        this.window.applyDefaultTransitions()
        val openFrom = if (isPromotionsById(shopId)) FROM_PROMOTION else FROM_SHOP
        startActivity(ProductDetailsActivity.createIntent(this, product, openFrom, quantityTextInitial = if (view.quantityTextView.visibility == View.VISIBLE) view.quantityTextView.text.toString() else "", stoFormat = stoFormat), activityOptions.toBundle())
    }

    override fun onSearch() {
        goTo(SearchActivity.createIntent(this))

    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
