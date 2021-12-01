package com.intermarche.moninter.ui.product.families.view

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductsListPage
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagError
import com.intermarche.moninter.databinding.ProductFamiliesActivityBinding
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.criteo.StoFormatViewModelFactory
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PRODUCT_FAMILY
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import javax.inject.Inject


class ProductFamiliesActivity :
    BaseProductFamiliesActivity(R.layout.product_families_activity, Type.SHELVES) {

    companion object {
        private val ARG_SHELF_CATEGORY = "x-shelf-category"
        private val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private val ARG_FAMILY_ID = "x-family-id"

        fun createIntent(
            source: Activity,
            category: ProductCategory,
            universe: ProductCategory,
            familyId: Int? = null
        ) = source.intentFor<ProductFamiliesActivity>().apply {
            putExtra(ARG_SHELF_CATEGORY, category)
            putExtra(ARG_UNIVERSE_CATEGORY, universe)
            familyId?.let {
                putExtra(ARG_FAMILY_ID, familyId)
            }

        }
    }

    @Inject
    lateinit var stoFormatViewModelFactory: StoFormatViewModelFactory

    @Inject
    override lateinit var viewModel: ProductFamiliesViewModel
    override fun getCurrentFragment(): BaseListProductFragment<*>? {
        return viewManager.currentFragment
    }

    override val bindings by bind<ProductFamiliesActivityBinding>(R.id.root_families)

    private val viewManager by unsafeLazy {
        ProductFamiliesViewManager(
            rootView,
            supportFragmentManager,
            tagManager,
            shelf,
            universe,
            tagContext
        )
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
        val butterFlyViewModelContainer = getViewModel {
            stoFormatViewModelFactory.supply(tagManager)
        }
        lifecycle.addObserver(butterFlyViewModelContainer.butterflyViewModel)
        shelf = intent.extras?.getParcelable(ARG_SHELF_CATEGORY)!!
        universe = intent.extras?.getParcelable(ARG_UNIVERSE_CATEGORY)!!
        if (intent.hasExtra(ARG_FAMILY_ID)) {
            familyId = intent?.extras?.getInt(ARG_FAMILY_ID)
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = shelf.name
        tagManager.sendShelfVisited(shelf.name)
        tagContext.updateListName(shelf.name)

        viewModel.currentCategoryProductsCount.observe(this) { (categotyId, productsCount) ->
            viewManager.setTabTitle(categotyId, productsCount)
        }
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
                           }
                       },
                       { t ->
                           tagManager.sendErrorDisplayProductsByCategory(TagError.ERROR_WS)
                           Timber.e(t)
                       })

        viewManager.getCurrentFamily()?.let {
            tagManager.trackScreenCriteo(
                StoProductsListPage,
                it.category.productCount,
                univers = universe.name,
                shelf = shelf.name,
                family = it.name
            )

        }

    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    override fun handelBack() {
        if (isTaskRoot) {
            goTo(ProductShelvesActivity.createIntent(this, universe))
            finish()
        } else {
            super.onBackPressed()
        }
    }


    override fun onDestroy() {
        tagContext.updatePageSubSubCategory("")
        tagContext.updatePageFilter(null)
        tagContext.updatePageSort(null)
        super.onDestroy()
    }

    override fun onSupportNavigateUp() = handelBack().let { true }

    /* ****************************************
        * Details
        * ****************************************/
    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        view: ViewGroup,
        stoFormat: StoFormat?
    ) {
        val product = productItemViewModel.cellModel.product
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view)
        this.window.applyDefaultTransitions()
        tagManager.sendProductClickECom(
            this,
            product,
            viewModel.getShoppingCartItem(
                product.getIdProduct(product.marketPlace?.offerId),
                product.marketPlace?.offerId
            )?.quantityIncrementCount
                ?: 0
        )
        startActivity(
            ProductDetailsActivity.createIntent(
                this,
                product,
                FROM_PRODUCT_FAMILY,
                universeName = universe.name,
                shelfName = shelf.name,
                familyName = viewManager.getCurrentFamilyName(),
                quantityTextInitial = if (productItemViewModel.isProductInCart.get()) productItemViewModel.quantityLabel.get() else "",
                stoFormat = stoFormat
            ), activityOptions.toBundle()
        )
    }


}

