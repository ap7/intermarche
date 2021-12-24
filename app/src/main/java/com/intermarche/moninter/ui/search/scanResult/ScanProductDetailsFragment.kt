package com.intermarche.moninter.ui.search.scanResult

import android.os.Bundle
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.ui.product.details.ProductDetailsFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModelFactory
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ScanProductDetailsFragment : ProductDetailsFragment() {
    @Inject
    lateinit var productDetailsViewModelFactory: ProductDetailsViewModelFactory

    companion object {
        const val PRODUCT_DETAILS_EXTRA = "product_details"
        const val TAG = "scan_product_detail_tag"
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
                productDetailsViewModelFactory.supply(
                    productDetails = it,
                    tagManager = tagManager,
                    tagContext = tagContext,
                    product = it.product,
                    stoFormat = null
                )
            }
        }
    }
}
