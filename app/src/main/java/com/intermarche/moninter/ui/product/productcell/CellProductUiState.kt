package com.intermarche.moninter.ui.product.productcell

import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductScoreInnit

data class CellProductUiState(
    val renderingMode: CellProductCartRendering,
    val idProduit: String,
    val imageUrl: String?,
    val isAvailable: Boolean,
    val category: String?,
    val volumeLabel: String?,
    val scoreInnit: ProductScoreInnit?,
    val scoreColor: Color?,
    val brand: String?,
    val label: String,
    val conditioning: String?,
    val productOrigin: String,
    val pictoUrl1: String?,
    val pictoUrl2: String?,

    val benefit: Benefit?,
    val isMarketPlace: Boolean,
    val hasAlternatives: Boolean,
    val quantityLabel: String,
    val shoppingListAllowed: Boolean,
    val quantity: Int,

    val price: ProductPriceModel?,
    val customOffer: Boolean,
    val francoScoreUrl: String?,
    val marketPlaceSeller: String?,
    val marketPlaceDelivery: String?,
    val collector: Product.Collector?,
    val unitsPerWeight: String?,
    val hasComment: Boolean = false
)

data class ProductPriceModel(
    val hasBenefit: Boolean,
    val price: String,
    val strikeThroughPrice: String?,
    val pricePerUnit: String?,
)
