package com.intermarche.moninter.ui.product.families.view

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.AddToCartFrom.END_CAP
import com.intermarche.moninter.databinding.ProductFamiliesActivityBinding
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.families.endcaps.EndCapBottomSheetContent
import com.intermarche.moninter.ui.product.families.endcaps.RoundModalBottomSheetCompose
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragmentListener
import com.intermarche.moninter.ui.store.shop.defaultList.ProductDefaultListViewModel
import com.intermarche.moninter.ui.store.shop.defaultList.ProductListData
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

class ProductFamiliesActivity :
    BaseProductFamiliesActivity(R.layout.product_families_activity),
    FiltersFragmentListener {

    companion object {
        private const val ARG_SHELF_CATEGORY = "x-shelf-category"
        private const val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private const val ARG_FAMILY_ID = "x-family-id"
        private const val ARG_SUB_FAMILY_ID = "x-sub-family-id"

        fun createIntent(
            source: Activity,
            category: ProductCategory,
            universe: ProductCategory,
            familyId: Int? = null,
            subFamilyId: Int? = null,
        ) = source.intentFor<ProductFamiliesActivity>().apply {
            putExtra(ARG_SHELF_CATEGORY, category)
            putExtra(ARG_UNIVERSE_CATEGORY, universe)
            familyId?.let {
                putExtra(ARG_FAMILY_ID, familyId)
            }
            subFamilyId?.let {
                putExtra(ARG_SUB_FAMILY_ID, subFamilyId)
            }
        }
    }

    @Inject
    override lateinit var viewModel: ProductFamiliesViewModel

    @Inject
    lateinit var userSession: UserSession

    private val endCapProductListListener: (CellProductActions, CellProductModel) -> Unit =
        { action, productCell ->
            when (action) {
                CellProductActions.PRODUCT -> {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val product = productCell.product
                        val index = viewModel.currentEndCapProducts.value.indexOfFirst {
                            val key = it.itemId ?: it.idProduit
                            key == (product.itemId ?: product.idProduit)
                        }.takeUnless { it == -1 } ?: 0
                        tagManager.tagEcommerceEndCapProductSelection(product, index)
                    }
                    goTo(
                        ProductDetailsActivity.createIntent(
                            context = this,
                            product = productCell.product,
                        ),
                    )
                }

                CellProductActions.SHOPPING_LIST -> {
                    addToShoppingCartList(
                        product = productCell.product,
                    )
                }

                CellProductActions.ADD_CART -> {
                    addToShoppingCart(
                        product = productCell.product,
                        tagManager = tagManager,
                        from = END_CAP,
                        action = { quantity ->
                            viewModel.updateItemQuantity(
                                productCell.product,
                                quantity,
                            )
                        },
                    )
                }

                CellProductActions.ADD_CART_QUANTITY -> {
                    showQuantityPicker(
                        productCell.product,
                        productCell.offerId,
                        null,
                    )
                }

                CellProductActions.ALTERNATIVES -> {
                    goTo(
                        RecommendationActivity.createIntent(
                            this,
                            productCell.product,
                            screenName = RecommendationScreenTag.SHOP,
                        ),
                    )
                }

                CellProductActions.DELETE -> {
                    // Nothing to do
                }

                CellProductActions.COMMENT -> {
                    // Nothing to do
                }
            }
        }

    override fun getCurrentFragment(): BaseListProductFragment<*>? {
        return viewManager.currentFragment
    }

    // TO0DO(ANIS) create an injectable factory for this ViewModel.
    private val endCapsListViewModel by viewModels<ProductDefaultListViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProductDefaultListViewModel(
                    productList = viewModel.currentEndCapProducts,
                    application = application,
                    userSession = userSession,
                    shoppingCart = viewModel.shoppingCart,
                ) as T
            }
        }
    }

    val bindings by bind<ProductFamiliesActivityBinding>(R.id.root_families)

    private val viewManager by unsafeLazy {
        ProductFamiliesViewManager(
            view = rootView,
            supportFragmentManager = supportFragmentManager,
            tagManager = tagManager,
            shelf = shelf,
            universe = universe,
            tagContext = tagContext,
        )
    }

    private val disposables = CompositeDisposable()
    private lateinit var shelf: ProductCategory
    private lateinit var universe: ProductCategory

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        shelf = intent.extras?.getParcelable(ARG_SHELF_CATEGORY)!!
        universe = intent.extras?.getParcelable(ARG_UNIVERSE_CATEGORY)!!

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = shelf.name
        tagManager.sendShelfVisited(shelf.name)
        tagContext.updateListName(shelf.name)

        viewModel.currentCategoryProductsCount.observe(this) { (categotyId, productsCount) ->
            viewManager.setTabTitle(categotyId, productsCount)
        }

        findViewById<ComposeView>(R.id.end_caps_bottom_sheet)?.let { composeView ->
            composeView.setContent {
                MonInterTheme {
                    val listProductCell =
                        endCapsListViewModel.productListData.collectAsStateWithLifecycle(
                            initialValue = ProductListData(emptyList(), false),
                        )
                    RoundModalBottomSheetCompose(
                        sheetOpeningState = viewModel.endcapsBottomSheetState,
                        onContentVisible = {
                            listProductCell.value.list.map { it.product }
                                .takeUnless { it.isEmpty() }
                                ?.let {
                                    tagManager.tagEcommerceEndCapProductImpression(
                                        products = it,
                                        shoppingCart = viewModel.shoppingCart,
                                    )
                                }
                        },
                    ) {
                        EndCapBottomSheetContent(
                            data = listProductCell.value,
                            listener = endCapProductListListener,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeFamilies(shelf)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                { categories ->
                    if (categories.isNotEmpty()) {
                        val familyId = intent?.extras?.getInt(ARG_FAMILY_ID)?.also {
                            intent.removeExtra(ARG_FAMILY_ID)
                        }
                        val subFamilyId = intent?.extras?.getInt(ARG_SUB_FAMILY_ID)?.also {
                            intent.removeExtra(ARG_SUB_FAMILY_ID)
                        }

                        val uiCategories = if (familyId != null && subFamilyId != null) {
                            categories.map { uiCategory ->
                                if (uiCategory.category.id == familyId) {
                                    uiCategory.copy(
                                        preselectedFiltersIds = listOf(subFamilyId.toString()),
                                    )
                                } else {
                                    uiCategory
                                }
                            }
                        } else {
                            categories
                        }
                        viewManager.setFamilies(uiCategories, familyId)
                    }
                },
                { t ->
                    Timber.e(t)
                },
            )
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

    override fun onDismiss() {
        getCurrentFragment()?.initDisposables()
    }
}
