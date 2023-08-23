package com.intermarche.moninter.domain.store.prospectus

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage.Zoom
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class Prospectus(
    val pages: List<ProspectusPage>,
    @SerializedName("products_filters") var prospectusProducts: ProspectusProducts? = null,
    @SerializedName("hasFilter") var hasFilter: Boolean = false,
) : Parcelable {
    @Parcelize
    @Keep
    data class ProspectusPage(
        val pageImageUrl: String,
        val position: Int,
        val zooms: List<Zoom> = emptyList(),
    ) : Parcelable {
        @Parcelize
        @Keep
        data class Zoom(
            val x: Int,
            val y: Int,
            val height: Int,
            val width: Int,
            val mainImageUrl: String,
            val srcMiddleUrl: String,
            val id: Long,
            val info: String,
            val mecaResult: String?,
            val productEAN: String?,
            val weightIncrement: Int?,
            val minimumWeight: Int?,
            val maxCartQuantity: Int?,
            val stock: Int?,
            val order: Int?,
            val addToCartRules: AddToCartRules?,
            val price: Double?,
            val unitPrice: Double?,
            val itemId: String?,
        ) : Parcelable
    }
}

fun Zoom.toProductDetails(): ProductDetails {
    var price = 0.0
    this.price?.let { p -> price = p }
    return ProductDetails(
        isFromZoom = true,
        productInfo = null,
        nutritionFacts = null,
        informations = ProductInformations(
            label = this.info,
            pictoUrl = this.mainImageUrl,
            sections = null,
        ),
        nutrition = null,
        nutriscore = null,
        origin = null,
        product = Product(
            idProduit = "",
            addToCartRules = this.addToCartRules,
            label = this.info,
            volume = 0,
            initialPrice = price,
            pricePerUnit = this.unitPrice,
            firstQuantityIncrement = 1,
            quantityIncrement = 1,
            maxQuantityIncrementCount = 99,
            stock = 500,
            imageUrl = this.mainImageUrl,
            pictograms = listOf(),
            imageUrls = listOf(this.mainImageUrl),
            brand = null,
            collector = null,
            conditioning = null,
            familyId = null,
            isAvailableInStore = null,
            priceUnitLabel = null,
            privateData = null,
            shelveId = null,
            type = null,
            universeId = null,
        ),
        ecoparticipationDeee = null,
        productBrandImage = null,
        idTypeStockage = null,
        standardProductScoreInnit = null,
    )
}
