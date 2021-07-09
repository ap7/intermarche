package com.intermarche.moninter.ui.cart.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.product.families.ProductListViewModelFamilyFactory
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.openRedirectCriteo
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import kotlinx.android.synthetic.main.product_replacement_activity.*
import timber.log.Timber
import javax.inject.Inject

class ProductReplacementActivity : BaseActivity(R.layout.product_replacement_activity), ProductListViewManager.Callbacks, QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        const val ARG_REPLACED_PRODUCT = "x-replaced_product"
        const val ARG_NEW_PRODUCT = "x-new-product"

        fun createIntent(source: Activity, product: Product): Intent {
            return source.intentFor<ProductReplacementActivity>().apply {
                putExtra(ARG_REPLACED_PRODUCT, product)
            }
        }
    }

    @Inject
    lateinit var viewModelFactory:ProductListViewModelFamilyFactory
    val viewModel by lazy {
        viewModelFactory.supply()
    }

    private val disposables = CompositeDisposable()

    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()

    private lateinit var replacedProduct: Product

    private val recyclerView by bindView<RecyclerView>(R.id.product_list_recyclerview)

    private lateinit var productListViewManager: ProductListViewManager
    private val filterManager by unsafeLazy {
        FilterDrawerManager(navigable_drawer_layout, product_replacement_drawer, ::applyFilters, ::onFilterClosed)
    }

    private val sortManager by unsafeLazy {
        SortOrderDrawerManager(navigable_drawer_layout, product_replacement_drawer).apply {
            onSortChangedListener = ::applySort
        }
    }

    private var dialog: AlertDialog? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        replacedProduct = intent.getParcelableExtra(ARG_REPLACED_PRODUCT)

        productListViewManager = ProductListViewManager(recyclerView,
                                                        findViewById(R.id.product_list_emptyview),
                                                        findViewById(R.id.product_list_header),
                                                        findViewById(R.id.product_list_progressbar),
                                                        this,
                                                        isProductReplace = true,
                                                        isUserConnected = viewModel.userSession.isSignedIn(),
                                                        tagContext = tagContext,
                                                        tagManager = tagManager).apply { onLoading() }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.productList
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                               filterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })
                               when {
                                   state.success -> state.asSuccess().data.let { productList ->
                                       val selectedFilters = productList.filters.toSelectedFilters()
                                       tagSelectedFilters(selectedFilters)
                                       productListViewManager.setData(totalItemCount = productList.totalProductCount,
                                                                      filterCount = productList.filters.size,
                                                                      selectedFilters = selectedFilters,
                                                                      items = productList.products,
//                                                                        Add alcohol banner to replacement screen
//                                                                      containsAlcoholBanner = productList.containsAlcohol ?: false)
                                                                      containsAlcoholBanner = false)
                                   }
                                   state.error -> state.asError().throwable.let { error -> productListViewManager.onError(error.toCommonErrorString(resources)) }
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.viewModel.productList()")
                           })
        replacedProduct.familyId?.let {
            viewModel.setCategory(it)

        }
    }

    override fun onPause() {
        disposables.clear()
        dialog?.dismiss()
        dialog = null
        if (isFinishing && ::productListViewManager.isInitialized) {
            productListViewManager.clearTimersFlashSale()
        }
        super.onPause()
    }


    /* ***************** */
    /*    View Manager   */
    /* ***************** */

    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        QuantityPickerDialog.show(this, model.product, model.quantity, true, offerId = null, stoFormat = null)
        tagManager.sendAdjustAddToCartEvent(isMarketPlace = model.product.isMarketPlace)
        tagManager.sendAddToCartECom(model.product, this, 1, 0)

    }

    override fun onShoppingCartQuantityClick(model: CellProductModel,stoFormat: StoFormat?) {
        QuantityPickerDialog.show(this, model.product, model.quantity, true, offerId = null, stoFormat = null)
        tagManager.sendUsedQuantityPicker()
    }

    override fun onQuickViewOpened(product: Product) {}

    override fun onAddToFavouriteListClick(product: Product) {
        //Nothing to do. Button will be gone.
    }

    override fun onFlashSaleFinished(productId: String) {
        viewModel.removeFlashSaleFromShoppingCart(productId)
    }

    override fun openRedirectCriteoButterfly(stoFormatOptionValue: String, stoFormatOptionType: StoFormatOptionType) {
        openRedirectCriteo(stoFormatOptionValue,stoFormatOptionType)
    }

    override fun onRecommendationClick(product: Product) {
        //Nothing to do. Button will be gone.

    }

    /* *********************************************
             * Quantity picker callbacks
             * *********************************************/
    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.replaceProduct(newProduct = product, oldProduct = replacedProduct, newQuantity = newQuantity) {
            setResult(Activity.RESULT_OK, intent.apply {
                putExtra(ARG_NEW_PRODUCT, product)
            })
            tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
            finish()
        }


    }

    /* ***************** */
    /*       Filters     */
    /* ***************** */

    override fun onSortClick() {
        sortManager.openDrawer()
    }

    override fun onFilterClick() {
        filterManager.bind(filterData.map { state -> state.map { SearchFilterViewManager.Model(it.first, it.second) } })
    }

    override fun onNextPageRequested() {
        viewModel.nextPage()
    }

    override fun onRetryRequested() {
        viewModel.retry()
    }

    override fun onFilterDelete(filter: Query.Filter) {
        viewModel.removeFilter(filter)
    }

    override fun onShowDetails(productItemViewModel: ProductItemViewModel, view: ViewGroup, stoFormat: StoFormat?) {
        // No. Do not go to details.
    }

    private fun onFilterClosed() = tagManager.sendFilterButtonPressed()

    /* ***************** */
    /*      Filters      */
    /* ***************** */

    private fun applyFilters(filters: List<UiFilterGroup>) {
        productListViewManager.onLoading()
        viewModel.setFilters(filters)
    }

    private fun tagSelectedFilters(selectedFilters: List<Filter>) {
        val filters = selectedFilters.toSet()
        tagManager.sendFilterTypesUsage(filters)
    }


    /* *********************************************
     * Sort
     * *********************************************/

    private fun applySort(sort: Sort) {
        productListViewManager.onLoading()
        productListViewManager.shouldResetRecyclerPosition.set(true)
        viewModel.setSort(sort)
    }


}
