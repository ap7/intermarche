package com.intermarche.moninter.ui.product.families.view

import android.os.Bundle
import android.view.View
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.product.ProductListResultBase
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.SimplifiedProductCategory
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.criteo.ButterflyViewModel
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.families.ProductListViewModelFamilyFactory
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.views.product.filter.BaseParentFiltersViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragment
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

class ProductFamilyFragment : BaseListProductFragment<ProductListViewModelFamilyFactory>(R.layout.product_families_fragment) {

    companion object {
        private const val ARG_FAMILY_CATEGORY = "x-family-category"
        private const val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private const val ARG_SHELF_CATEGORY = "x-shelf-category"

        fun newInstance(category: SimplifiedProductCategory, shelf: SimplifiedProductCategory, universe: String) = ProductFamilyFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_FAMILY_CATEGORY, category)
                putParcelable(ARG_SHELF_CATEGORY, shelf)
                putString(ARG_UNIVERSE_CATEGORY, universe)
            }
        }

    }


    private lateinit var family: SimplifiedProductCategory
    private lateinit var shelf: SimplifiedProductCategory
    private lateinit var universeName: String

    override val luckyCartPosition: Int = 5
    override val luckyCartRepeatAfter: Int = 30

    private val activityViewModel: ProductFamiliesViewModel? by lazy { (activity as ProductFamiliesActivity?)?.viewModel }


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            family = getParcelable(ARG_FAMILY_CATEGORY)!!
            shelf = getParcelable(ARG_SHELF_CATEGORY)!!
            universeName = getString(ARG_UNIVERSE_CATEGORY)!!
        }
    }

    @ExperimentalAnimationApi
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedViewModel.stoFormat.observe(viewLifecycleOwner, Observer { butterFlyModel ->
            productListViewManager.addCriteoButterFly(butterFlyModel)
        })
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

    override fun getIdLuckyCart(): String = shelf.id.toString()
    @Inject override lateinit var viewModelFactory: ProductListViewModelFamilyFactory
    val sharedViewModel by activityViewModels<ButterflyViewModel>()

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun shouldAddLuckyCart() = true

    override fun setCategory() {
        viewModel.setCategory(family.id)
    }

    override fun sendAddToCart(product: Product) {
        tagManager.sendAddToCartFromUniverses(product = product,
                                              familyName = family.name,
                                              shelfName = shelf.name,
                                              universeName = universeName
        )
    }


}
