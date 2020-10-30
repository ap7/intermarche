package com.intermarche.moninter.ui.product.families.view

import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.criteo.ButterflyViewModel
import com.intermarche.moninter.ui.product.families.ProductListViewModelFamilyFactory
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

class ProductFamilyFragment : BaseListProductFragment<ProductListViewModelFamilyFactory>(R.layout.product_families_fragment) {


    companion object {
        private const val ARG_FAMILY_CATEGORY = "x-family-category"
        private const val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private const val ARG_SHELF_CATEGORY = "x-shelf-category"

        fun newInstance(category: ProductCategory, shelf: ProductCategory, universe: ProductCategory) = ProductFamilyFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_FAMILY_CATEGORY, category)
                putParcelable(ARG_SHELF_CATEGORY, shelf)
                putParcelable(ARG_UNIVERSE_CATEGORY, universe)
            }
        }

    }


    private lateinit var family: ProductCategory
    private lateinit var shelf: ProductCategory
    private lateinit var universe: ProductCategory

    override val luckyCartPosition: Int = 5
    override val luckyCartRepeatAfter: Int = 30


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            family = getParcelable(ARG_FAMILY_CATEGORY)!!
            shelf = getParcelable(ARG_SHELF_CATEGORY)!!
            universe = getParcelable(ARG_UNIVERSE_CATEGORY)!!
        }

    }




    override fun getIdLuckyCart(): String =shelf.id.toString()


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        try {
            activity?.let {
                val sharedViewModel = ViewModelProviders.of(it).get(ButterflyViewModel::class.java)
                sharedViewModel.stoFormat.observe(it, Observer { butterFlyModel ->
                    productListViewManager.addCriteoButterFly(butterFlyModel)
                })


            }

        } catch (e: Exception) {
            Timber.e(e)
            CrashlyticsExceptionReporter.reportNotFatalException(e, "ProductFamilyFragment init criteo")
        }
    }

    @Inject override lateinit var viewModelFactory: ProductListViewModelFamilyFactory


    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun shouldAddLuckyCart()=true

    override fun setCategory() {
        viewModel.setCategory(family.id)
    }

    override fun sendAddToCart(product: Product) {
        tagManager.sendAddToCartFromUniverses(product = product,
                                              familyName = family.name,
                                              shelfName = shelf.name,
                                              universeName = universe.name
        )
    }


}
