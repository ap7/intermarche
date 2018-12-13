package com.intermarche.moninter.ui.store.shop.view

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.viewpager.widget.ViewPager
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class ShopActivity : NavigableActivity(R.layout.product_shop_activity, Type.SHELVES, useNavigableCoordinatorLayout = false),
        QuantityPickerDialog.OnDialogInteractionListener,
        ShopCategoryFragment.Delegate {

    companion object {
        private const val ARG_SHOP_ID = "x-shop_id"
        private const val ARG_SHOP_IMAGE_URL = "x-image_url"

        fun createIntent(source: Activity, shopId: String, imageUrl: String?) = source.intentFor<ShopActivity>().apply {
            putExtra(ARG_SHOP_ID, shopId)
            imageUrl?.let { putExtra(ARG_SHOP_IMAGE_URL, it) }
        }
    }

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var viewModel: ShopViewModel
    private val binding by bind<ProductShopActivityBinding>(R.id.product_shop_activity)
    var emptyStateViewModel: EmptyStateViewModel? = null
    private val viewManager by unsafeLazy { ShopViewManager(rootView, supportFragmentManager, tagManager) }
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val searchView by lazy {
        findViewById<View>(R.id.toolbar_search).apply {
            setOnClickListener { goTo(SearchActivity.createIntent(this@ShopActivity)) }
        }
    }
    private val shopImageView by bindView<ImageView>(R.id.shop_image)

    private val viewPager by unsafeLazy { findViewById<ViewPager>(R.id.families_pager) }
    private val filterDrawerManager by unsafeLazy {
        FilterDrawerManager(drawerLayout,
                            navigationDrawerContentView,
                            onFiltersSelectionUpdate = { viewManager.currentFragment?.applyFilters(it) },
                            onFilterClosed = ::onFilterClosed)
    }

    private val sortDrawerManager by unsafeLazy {
        SortOrderDrawerManager(drawerLayout, navigationDrawerContentView).apply {
            onSortChangedListener = { sort -> viewManager.currentFragment?.applySort(sort) }
        }
    }

    private val disposables = CompositeDisposable()
    private lateinit var shopId: String
    private var shopImageUrl: String? = null

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        shopId = intent.extras.getString(ARG_SHOP_ID)
        shopImageUrl = intent.extras.getString(ARG_SHOP_IMAGE_URL)

        when {
            isPromotionsById(shopId) -> {
                shopImageView.setImageResource(R.drawable.bg_shop_promotion)
                shopImageView.show()
            }
            !shopImageUrl.isNullOrBlank() -> {
                shopImageView.loadUrl(shopImageUrl)
                shopImageView.show()
            }
            else -> {
                shopImageView.go()
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeShop(shopId, shopImageUrl)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { state ->
                    when {
                        state.success -> state.asSuccess().data.let { shop ->
                            viewManager.setShop(shop)
                            title = shop.title
                        }
                        state.error -> {
                            if (state.asError().throwable is ServiceNotFoundException) {
                                emptyStateViewModel = EmptyStateViewModel(imageRes = R.drawable.img_no_product,
                                                                          titleRes = R.string.shop_no_product)
                                binding.emptyStateViewModel = emptyStateViewModel

                            } else {
                                emptyStateViewModel = null
                                displaySnackbar(messageResId = state.asError().throwable.toCommonErrorStringRes(),
                                                actionResId = R.string.retry,
                                                duration = Snackbar.LENGTH_INDEFINITE,
                                                snackbarType = SnackbarType.ERROR,
                                                view = viewPager,
                                                action = { viewModel.retry() })
                            }


                        }
                    }
                }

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
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    override fun onBackPressed() {
        if (filterDrawerManager.isOpen()) filterDrawerManager.close()
        else super.onBackPressed()
    }

    override fun onSupportNavigateUp() = finish().let { true }


    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        viewModel.addOrUpdateShoppingCart(product, newQuantity)
    }

    override fun showQuantityPicker(product: Product) {
        QuantityPickerDialog.show(this, product, viewModel.getShoppingCartItem(product.ean13)?.quantityIncrementCount)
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
    override fun onShowDetails(product: Product, view: ProductCellLayout) {
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view, toolbar!!)
        this.window.applyDefaultTransitions()
        startActivity(ProductDetailsActivity.createIntent(this, product), activityOptions.toBundle())
    }
}
