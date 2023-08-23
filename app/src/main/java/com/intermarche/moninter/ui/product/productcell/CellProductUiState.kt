package com.intermarche.moninter.ui.product.productcell

import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import javax.annotation.concurrent.Immutable

@Immutable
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
    val pictos: List<String> = emptyList(),
    val customBanner: Product.CustomBanner? = null,
    val benefit: Benefit?,
    val highlightBenefit: HighlightBenefit? = null,
    val isMarketPlace: Boolean,
    val hasAlternatives: Boolean,
    val quantityLabel: String,
    val shoppingListAllowed: Boolean,
    val quantity: Int,
    val price: ProductPriceModel?,
    val customOffer: Boolean,
    val marketPlaceSeller: String?,
    val marketPlaceDelivery: String?,
    val marketPlaceDeliveryMinDays: String?,
    val marketPlaceStateProduct: String?,
    val collector: Product.Collector?,
    val unitsPerWeight: String?,
    val hasComment: Boolean = false,
    val isAddToCartEnabled: Boolean = true,
    val showProspectusMention: Boolean = false,
    val isSponsored: Boolean = false,
    val isEverydayProductAtBestPrice: Boolean = false,
    val isSimilarProductAllowed: Boolean,
    val endCapLabel: String? = null,
)

@Immutable
data class HighlightBenefit(val label: String, val isFlashSale: Boolean)

@Immutable
data class ProductPriceModel(
    val hasBenefit: Boolean,
    val price: String,
    val strikeThroughPrice: String?,
    val pricePerUnit: String?,
    val isPriceHighlighted: Boolean = hasBenefit,
)
