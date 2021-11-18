package com.intermarche.moninter.domain.product

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.product.Product.LotType.PICNIC
import com.intermarche.moninter.domain.product.details.BaseScoreInnitObject
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.android.parcel.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

// TODO : Normaliser l'appellation "Quantity"
@Parcelize
data class Product(
        val idProduit: String,
        val idProduitNtf: String? = null,
        val itemId: String? = null,
        val itemParentId: String? = null,
        val brand: String?,
        val label: String,
        val conditioning: String?,
        val volume: Int,
        val initialPrice: Double,
        @Transient val strikethroughPrice: Double? = null,
        var pricePerUnit: Double?,
        val priceUnitLabel: String?,
        val firstQuantityIncrement: Int,
        val quantityIncrement: Int,
        val maxQuantityIncrementCount: Int,
        var stock: Int,
        val isSubstitutable: Boolean = true,
        val type: ProductType?,
        val imageUrl: String?,
        val imageUrls: List<String>? = emptyList(),
        var privateData: String?,
        val benefits: List<Benefit> = emptyList(),
        val benefitsJson: String? = null,
        val isCumbersome: Boolean = false,
        val shelveId: Int?,
        val familyId: Int?,
        val pictograms: List<Pictogram>,
        val productOrigin: String? = null,
        val universeId: Int?,
        val isAvailableInStore: Boolean?,
        val collector: Collector?,
        var marketPlace: ProductMarketPlace? = null,
        var isMarketPlace: Boolean = false,
        var offers: List<SimilarOffer>? = emptyList(),
        val typeLot: LotType? = null,
        val lotItemQuantity: Int? = null,
        val lotId: Int? = null,
        val productsLotList: List<Product>? = emptyList(),
        @Transient override val standardProductScoreInnit: ProductScoreInnit? = null,
        @Transient override val customProductScoreInnit: ProductScoreInnit? = null,
        val hasAlternatives: Boolean? = null,
        val libelleGrammage: String? = null,
        val weightUnit: Int? = null,
        @Transient val provider: String? = null,
        @Transient val isRecommended: Boolean = false,
        val category: String? = null,
        @Transient val addToCartRules: AddToCartRules? = null,
        @Transient val description: String? = null,
        val francoScore: Int? = null,
        val tracking : Tracking? = null) : Parcelable, BaseScoreInnitObject(customProductScoreInnit = customProductScoreInnit, standardProductScoreInnit = standardProductScoreInnit) {

    enum class LotType {
        PICNIC,
        VIRTUEL
    }

    enum class ProductType {
        /**Product sold by piece*/
        PU,

        /**Product sold by piece / weight*/
        PUP,

        /**Product sold by piece / volume*/
        PUV,

        /**Product sold by weight interval*/
        PVI,

        /**Product sold by piece / variable weight*/
        PPV
    }

    @Parcelize
    data class CountdownDiscount(val countdown: Int,
                                 val type: String) : Parcelable

    @Parcelize
    data class Pictogram(val id: Int,
                         val idCategory: Int,
                         val labelCategory: String = "",
                         val imageUrl: String = "",
                         val idZone: Int,
                         val tooltip: String = "") : Parcelable {

        enum class CategoryType(val id: Int) {
            QUALITY(6),
            QUALITY_LOCAL_PRODUCER(34),
            FIFTY_YEARS(29)
        }
    }

    @Parcelize
    data class Collector(val collectorLabel: String, val collectorIcon: String, val collectorPoint: Int) : Parcelable

}


@Parcelize
data class Mode(
        val isPriceFixed: Boolean? = true,
        val label: String?,
        val code: String,
        val price: Double?
) : Parcelable

@Parcelize
data class Description(
        val subtitle: String,
        val text: String
) : Parcelable

@Parcelize
data class Delivery(
        val label: String?,
        val shippingPrice: Double?,
        val shippingMode: String?,
        val modes: List<Mode>?,
        val type: String?
) : Parcelable

@Parcelize
data class Vendeur(
        val id: String? = null,
        val name: String? = "",
        @SerializedName("rating") val ratings: Ratings?,
        @SerializedName("url") val detailSeller: String?
) : Parcelable

@Parcelize
data class Ratings(
        val rate: Float?,
        val reviewsCount: Int?
) : Parcelable

@Parcelize
data class ProductMarketPlace(
        val delivery: Delivery?,
        var offerId: String?,
        val offers: List<SimilarOffer>?,
        val state: String?,
        @SerializedName("avantages") val benefits: List<Benefit>?,
        val seller: Vendeur?
) : Parcelable

@Parcelize
data class SimilarOffer(
        val bestOffer: Boolean,
        val itemId: String? = null,
        val itemParentId: String? = null,
        val delivery: Delivery?= null,
        @SerializedName("offerId", alternate = arrayOf("offer_id")) val offerId: String?,
        @SerializedName("unit_price", alternate = arrayOf("prix")) val price: Double,
        @SerializedName("price") val amount: Double?,
        val state: String?= null,
        val seller: Vendeur?,
        val prixBarre: Double?= null,
        val quantity: Int = 0,
        val stock: Int?= null,
        @SerializedName("avantages") val benefits: List<Benefit>?= null,
        @SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Double? = null
) : Parcelable

@Parcelize
data class State(
        val states: List<States>?,
        val value: String?
) : Parcelable

@Parcelize
data class States(
        val description: List<Description>?,
        val title: String?
) : Parcelable

fun Product.hasPicnicLotProducts(): Boolean = this.typeLot == PICNIC && !this.productsLotList.isNullOrEmpty()

fun Product.getChosenOffer(offerId: String?) = marketPlace?.offers?.firstOrNull {
    it.offerId == offerId
}

fun Product.getIdProduct(offerId: String? = null): String =
        if (FeatureFlippingConfig.isMkpV2Enabled()) {
            offerId?.let {
                getChosenOffer(it)?.itemId ?: ""
            } ?: itemId ?: ""
        } else idProduit

const val ITM_SELLER_ID = "ITM"
const val ITM_SELLER_NAME = "Intermarché"

@Parcelize
data class Tracking(
    val type: String,
    val code: String
): Parcelable
