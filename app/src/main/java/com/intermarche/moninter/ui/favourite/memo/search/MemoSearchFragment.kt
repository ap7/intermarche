package com.intermarche.moninter.ui.favourite.memo.search

import android.os.Bundle
import android.view.View
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.ProductListResultBase
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.shared.views.product.filter.BaseParentFiltersViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragment
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import com.intermarche.moninter.utils.injector
import java.util.*
import javax.inject.Inject


class MemoSearchFragment : BaseListProductFragment<MemoSearchListViewModelFactory>(R.layout.product_families_fragment) {


    companion object {
        const val MEMO_KEY = "memo_key"

        @JvmStatic
        fun newInstance(memoValue: String) =
                MemoSearchFragment().apply {
                    arguments = Bundle().apply {
                        putString(MEMO_KEY, memoValue)
                    }

                }
    }

    @Inject
    override lateinit var viewModelFactory: MemoSearchListViewModelFactory

    override val luckyCartPosition: Int
        get() = -1
    override val luckyCartRepeatAfter: Int
        get() = -1

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    @ExperimentalAnimationApi
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (FeatureFlippingConfig.isFilterButtonEnabled()) {
            val fabFilter = view.findViewById<ComposeView>(R.id.fab_filter)
            fabFilter.setContent {
                FABFiltersComponent(state = viewModel.filtersFabState) {
                    FiltersFragment.show(viewModel as BaseParentFiltersViewModel<ProductListResultBase>, parentFragmentManager)
                }
            }
            fabFilter.visibility = View.VISIBLE
        }
    }

    override fun getIdLuckyCart(): String {
        return ""
    }

    override fun shouldAddLuckyCart(): Boolean {
        return false
    }

    override fun setCategory() {
        arguments?.getString(MEMO_KEY, "")?.let {
            viewModel.setSearchQuery(it)
        }
    }

    override fun sendAddToCart(product: Product) {

    }
}


class MemoSearchListViewModelFactory(private val productSearchRepository: ProductSearchRepository,
                                     val shoppingCart: ShoppingCart,
                                     private val locale: Locale,
                                     private val resources: AndroidResources,
                                     private val exceptionReporter: ExceptionReporter,
                                     private val userSession: UserSession,
                                     private val tagContext: TagContext,
                                     private val storesManager: UserStoresManager) : ProductListViewModelFactory() {
    override fun supply(): BaseViewModelProductList<Any?> {
        return BaseViewModelProductList<Any?>(productSearchRepository, shoppingCart, locale, resources, exceptionReporter, userSession, tagContext, storesManager, null, modeFilter = Mode.SEARCH)
    }
}
