package com.intermarche.moninter.ui.product.details

import com.intermarche.moninter.R
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

class AlternativeProductItemViewHolder(cellModel: CellProductModel,
                                       resources: AndroidResources,
                                       listener: FavouriteProductsViewModel.BaseProductsListListener?,
                                       isUserConnected: Boolean = false,
                                       layout: Int = R.layout.alternative_product_item) : ProductItemViewModel(cellModel, resources, listener, expandedViews = hashSetOf(), isUserConnected = isUserConnected, layout = layout) {

    fun isOriginValid(): Boolean {
        cellModel.product.productOrigin?.let {
            return it.isNotBlank() && !it.equals("-", false)
        }
        return false
    }
}