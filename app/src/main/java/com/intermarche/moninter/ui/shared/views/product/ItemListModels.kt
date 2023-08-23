package com.intermarche.moninter.ui.shared.views.product

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.ui.product.productcell.HighlightBenefit
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit

interface ItemListModels
object AlcoholBannerModel : ItemListModels
object LuckyCartBannerModel : ItemListModels
data class DisplayViewModel(val displayFormat: DisplayFormat) :
    ItemListModels

internal object LoaderListItem : ItemListModels
internal data class ErrorListItem(val errorString: String) : ItemListModels

data class CellProductModel(
    val product: Product,
    val quantity: Int,
    val quantityLabel: String,
    val description: CharSequence,
    val price: CharSequence,
    val priceOrigin: CharSequence?,
    val pricePerUnit: CharSequence?,
    val benefit: UiBenefit?,
    val benefitDescription: String?,
    val importantPictoViewModel: ImportantPictoViewModel?,
    val pictogramsToQuickView: List<String>,
    val productOrigin: String,
    val marketPlaceSeller: String?,
    val offerId: String? = null,
    val marketPlaceDelivery: String?,
    val highlightBenefit: HighlightBenefit? = null,
) : ItemListModels {

    override fun equals(other: Any?): Boolean {
        if (other == null || other !is CellProductModel) return false
        return other.product == product && other.quantity == quantity &&
            other.highlightBenefit == highlightBenefit
    }

    override fun hashCode(): Int {
        return product.hashCode() + quantity.hashCode()
    }
}

data class ProductNotFoundViewModel(val fullStoreName: String) : ItemListModels
