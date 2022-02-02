package com.intermarche.moninter.ui.shared.views.product

import com.criteo.storetailsdk.view.models.StoButterfly
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.ui.criteo.StoButtonContentModel
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit

sealed class ItemListModels(val viewType: ProductListAdapter.ViewType)
object AlcoholBannerModel : ItemListModels(viewType = ProductListAdapter.ViewType.ALCOHOL_BANNER)
object LuckyCartBannerModel : ItemListModels(viewType = ProductListAdapter.ViewType.LUCKY_CART)
data class DisplayViewModel(val displayFormat: DisplayFormat) :
    ItemListModels(ProductListAdapter.ViewType.DISPLAY)

data class ButterFlyModel(
    val stoButterfly: StoButterfly,
    val buttonsButterfly: List<StoButtonContentModel>
) : ItemListModels(ProductListAdapter.ViewType.BUTTERFLY)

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
    val pictogramsToQuickView: List<Product.Pictogram>,
    val productOrigin: String,
    val marketPlaceSeller: String?,
    val offerId: String? = null,
    val marketPlaceDelivery: String?
) : ItemListModels(ProductListAdapter.ViewType.PRODUCT) {

    override fun equals(other: Any?): Boolean {
        if (other == null || other !is CellProductModel) return false
        return other.product == product && other.quantity == quantity
    }

    override fun hashCode(): Int {
        return product.hashCode() + quantity.hashCode()
    }
}
