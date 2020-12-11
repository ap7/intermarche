package com.intermarche.moninter.ui.product.families.view

import android.app.Activity
import android.os.Bundle
import android.view.View
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductsListPage
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagError
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.criteo.StoFormatViewModelFactory
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PRODUCT_FAMILY
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class ProductFamiliesActivity : NavigableActivity(R.layout.product_families_activity, Type.SHELVES),
        QuantityPickerDialog.OnDialogInteractionListener,
        BaseListProductFragment.Delegate,
        ChooseBetweenShoppingListsDialogFragmentCallback {

    companion object {
        private val ARG_SHELF_CATEGORY = "x-shelf-category"
        private val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private val ARG_FAMILY_ID = "x-family-id"

        fun createIntent(source: Activity, category: ProductCategory, universe: ProductCategory, familyId: Int? = null) = source.intentFor<ProductFamiliesActivity>().apply {
            putExtra(ARG_SHELF_CATEGORY, category)
            putExtra(ARG_UNIVERSE_CATEGORY, universe)
            familyId?.let {
                putExtra(ARG_FAMILY_ID, familyId)
            }

        }
    }

    @Inject lateinit var stoFormatViewModelFactory: StoFormatViewModelFactory
    @Inject lateinit var viewModel: ProductFamiliesViewModel
    private val viewManager by unsafeLazy { ProductFamiliesViewManager(rootView, supportFragmentManager, tagManager, shelf, universe, tagContext) }
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val searchView by lazy {
        findViewById<View>(R.id.toolbar_search).apply {
            setOnClickListener { goTo(SearchActivity.createIntent(this@ProductFamiliesActivity)) }
        }
    }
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
                tagManager.tagScreenView(this@ProductFamiliesActivity, screenName)
                viewManager.currentFragment?.applySort(sort)
            }
        }
    }

    private val disposables = CompositeDisposable()
    private lateinit var shelf: ProductCategory
    private lateinit var universe: ProductCategory
    private var familyId: Int? = null

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        getViewModel {
            stoFormatViewModelFactory.supply(tagManager)
        }
        shelf = intent.extras?.getParcelable(ARG_SHELF_CATEGORY)!!
        universe = intent.extras?.getParcelable(ARG_UNIVERSE_CATEGORY)!!
        if (intent.hasExtra(ARG_FAMILY_ID)) {
            familyId = intent?.extras?.getInt(ARG_FAMILY_ID)
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = shelf.name
        tagManager.sendShelfVisited(shelf.name)
        tagContext.updateListName(shelf.name)
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeFamilies(shelf)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ categories ->
                               if (categories.isNotEmpty()) {
                                   viewManager.setFamilies(categories, familyId)
                                   if (familyId != null) {
                                       intent.removeExtra(ARG_FAMILY_ID)
                                       familyId = null
                                   }
                                   tagManager.sendFinishDisplayProductsByCategory()
                               } else {
                                   tagManager.sendErrorDisplayProductsByCategory(TagError.ERROR_NO_CATEGORY)
                                   //TODO empty state
                               }
                           },
                           { t ->
                               tagManager.sendErrorDisplayProductsByCategory(TagError.ERROR_WS)
                               Timber.e(t)
                           })

        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ shoppingCartInfos -> shoppingCartView.update(shoppingCartInfos) },
                           { error -> Timber.w(error) })

        disposables += viewModel.observeSearchAvailability()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ isAvailable -> searchView.apply { if (isAvailable) show() else go() } },
                           { error -> Timber.w(error) })
        viewManager.getCurrentFamily()?.let {
            tagManager.trackScreenCriteo(StoProductsListPage, it.category.productCount, univers = universe.name, shelf = shelf.name, family = it.name)

        }

    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    private fun handelBack() {
        if (isTaskRoot) {
            goTo(ProductShelvesActivity.createIntent(this, universe))
            finish()
        } else {
            super.onBackPressed()
        }
    }

    override fun onBackPressed() {
        if (filterDrawerManager.isOpen()) filterDrawerManager.close()
        else {
            handelBack()
        }
    }

    override fun onDestroy() {
        tagContext.updatePageSubSubCategory("")
        tagContext.updatePageFilter(null)
        tagContext.updatePageSort(null)
        super.onDestroy()
    }

    override fun onSupportNavigateUp() = handelBack().let { true }


    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.sendAddToCartECom(product, this, newQuantity, oldQuantity)
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
    }

    override fun showQuantityPicker(product: Product, offerId: String?) {
        QuantityPickerDialog.show(this, product, viewModel.shoppingCart.getShoppingCartItemQuantity(productId = product.getIdProduct(offerId), offerId = offerId), offerId = offerId)
    }

    /* ***************** */
    /*       Filters     */
    /* ***************** */

    override fun showFilters(data: Observable<State<Pair<List<UiFilterGroup>, Int>>>) {
        filterDrawerManager.bind(data.map { state -> state.map { SearchFilterViewManager.Model(it.first, it.second) } })
    }

    private fun onFilterClosed() = tagManager.sendFilterButtonPressed()

    override fun showSort() {
        sortDrawerManager.openDrawer()
    }

    /* ****************************************
     * Details
     * ****************************************/
    override fun onShowDetails(product: Product, view: ProductCellLayout) {
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view, toolbar!!)
        this.window.applyDefaultTransitions()
        tagManager.sendProductClickECom(this, product, viewModel.getShoppingCartItem(product.getIdProduct(product.marketPlace?.offerId), product.marketPlace?.offerId)?.quantityIncrementCount
                ?: 0)
        startActivity(ProductDetailsActivity.createIntent(this, product, FROM_PRODUCT_FAMILY, universeName = universe.name, shelfName = shelf.name, familyName = viewManager.getCurrentFamilyName()), activityOptions.toBundle())
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }


}
