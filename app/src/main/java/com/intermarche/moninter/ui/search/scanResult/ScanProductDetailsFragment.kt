package com.intermarche.moninter.ui.search.scanResult

import android.content.Context
import android.os.Bundle
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FAVOURITE
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SCAN
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SEARCH
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModelFactory
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ScanProductDetailsFragment : ProductDetailsFragment() {
    @Inject
    lateinit var productDetailsViewModelFactory: ProductDetailsViewModelFactory

    companion object {
        const val PRODUCT_DETAILS_EXTRA = "product_details"
        fun newInstance(productDetails: ProductDetails): ScanProductDetailsFragment {
            val bundle = Bundle()
            bundle.putParcelable(PRODUCT_DETAILS_EXTRA, productDetails)
            return ScanProductDetailsFragment().apply {
                arguments = bundle
            }
        }
    }

    override lateinit var viewModel: ProductDetailsViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        arguments?.getParcelable<ProductDetails>(PRODUCT_DETAILS_EXTRA)?.let {
            viewModel = getViewModel {
                productDetailsViewModelFactory.supply(productDetails = it, tagManager = tagManager, tagContext = tagContext, product = it.product, stoFormat = null)
            }
        }

    }


}