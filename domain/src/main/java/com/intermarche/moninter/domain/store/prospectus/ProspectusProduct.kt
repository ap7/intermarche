package com.intermarche.moninter.domain.store.prospectus

import android.os.Parcelable
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.search.Query
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProspectusProduct(val id: Long,
                             val ean13: String?,
                             val label: String,
                             val brand: String?,
                             val itemId: String? = null,
                             val oldPrice: Double?,
                             val price: Double?,
                             val unitPrice: Double? = null,
                             val universeId: Int?,
                             val universe: String?,
                             val fullDescription: String,
                             val description: String? = null,
                             val origin: String?,
                             val conditioning: String?,
                             val firstQuantityIncrement: Int,
                             val maxQuantityIncrementCount: Int,
                             val thumbnailUrl: String?,
                             val zoomImageUrl: String?,
                             val mentions: String? = null,
                             val advantage: Benefit? = null,
                             val benefitUi: BenefitUiFlutter? = null,
                             val stock: Int? = null,
                             val addToCartRules: AddToCartRules? = null,
                             val legalMention: String? = null,
                             val pictograms: List<String>? = emptyList(),
                             val pricePerUnitLabel: String?,
                             val type: ProductType?,
                             val quantityIncrement: Int) : Parcelable

fun ProspectusProduct.toProduct(): Product {
    val images = (zoomImageUrl ?: thumbnailUrl)?.let {
        listOf(it)
    } ?: emptyList()
    return Product(
            idProduit = this.ean13 ?: "",
            firstQuantityIncrement = firstQuantityIncrement,
            quantityIncrement = quantityIncrement,
            maxQuantityIncrementCount = maxQuantityIncrementCount,
            type = type,
            pricePerUnit = unitPrice,
            benefits = advantage?.let { listOf(advantage) } ?: emptyList(),
            volume = 0,
            isAvailableInStore = addToCartRules?.isAvailableInStore ?: false,
            conditioning = conditioning,
            label = label,
            familyId = null,
            collector = null,
            initialPrice = price ?: 0.0,
            brand = brand,
            itemId = itemId,
            stock = stock ?: 0,
            imageUrl = thumbnailUrl,
            imageUrls = images,
            pictograms = emptyList(),
            priceUnitLabel = pricePerUnitLabel,
            privateData = null,
            universeId = universeId,
            shelveId = null,
            addToCartRules = addToCartRules,
            description = this.fullDescription,
            strikethroughPrice = oldPrice
    )
}

fun ProspectusProduct.toProductDetails(): ProductDetails {
    val images = (zoomImageUrl ?: thumbnailUrl)?.let {
        listOf(it)
    } ?: emptyList()
    return ProductDetails(
            productInfo = null,
            nutritionFacts = null,
            informations = ProductInformations(label = label, pictoUrl = images.getOrNull(0), sections = null),
            nutrition = null,
            nutriscore = null,
            origin = null,
            product = this.toProduct(),
            ecoparticipationDeee = null,
            productBrandImage = null,
            idTypeStockage = null,
            standardProductScoreInnit = null
    )

}

@Parcelize
data class ProspectusFilters(val brands: List<String>, val universes: List<ProspectusUniverse>) : Parcelable

@Parcelize
data class ProspectusUniverse(val id: Int, val name: String) : Parcelable

@Parcelize
data class ProspectusProducts(
    val products: List<ProspectusProduct>,
    val filters: List<Query.Filter>): Parcelable


@Parcelize
data class BenefitUiFlutter(val leftText: List<FlutterMultiFontColor>?, val rightText: List<FlutterMultiFontColor>, val background: String?) : Parcelable
@Parcelize
data class  FlutterMultiFontColor(val text:String,val textColor:String,val textSize:Double):Parcelable

data class FlutterProspectusProductUpdateData(val products: List<ProspectusProduct>, val filterSelected: List<String>)
