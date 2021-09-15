package com.intermarche.moninter.ui.shared.views.product

import com.criteo.storetailsdk.view.models.StoButterfly
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.criteo.StoButtonContentModel
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit

sealed class ItemListModels
object AlcoholBannerModel : ItemListModels()
object LuckyCartBannerModel : ItemListModels()

data class ButterFlyModel(val stoButterfly: StoButterfly, val buttonsButterfly: List<StoButtonContentModel>) : ItemListModels()
data class CellProductModel(val product: Product,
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
                            val marketPlaceDelivery: String?) : ItemListModels() {

    override fun equals(other: Any?): Boolean {
        if (other == null || other !is CellProductModel) return false
        return other.product == product && other.quantity == quantity
    }

    override fun hashCode(): Int {
        return product.hashCode() + quantity.hashCode()
    }

}
