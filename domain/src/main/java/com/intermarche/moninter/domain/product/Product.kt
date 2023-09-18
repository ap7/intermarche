package com.intermarche.moninter.domain.product

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.product.Product.LotType.PICNIC
import com.intermarche.moninter.domain.product.details.BaseScoreInnitObject
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import kotlinx.parcelize.Parcelize

// TODO : Normaliser l'appellation "Quantity"
@Parcelize
@Keep
data class Product(
    val idProduit: String,
    val idProduitNtf: String? = null,
    val itemId: String? = null,
    val itemParentId: String? = null,
    val ean13: String? = null,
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
    val discountAmount: Double? = null,
    val benefitsJson: String? = null,
    val isCumbersome: Boolean = false,
    val shelveId: Int?,
    val familyId: Int?,
    val pictograms: List<Pictogram>,
    val customBanner: CustomBanner? = null,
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
    val tracking: Tracking? = null,
    val isSponsored: Boolean = false,
    val sponsoredTrackingMetadata: String? = null,
    val endCapProductLabel: String? = null,
    // PEPS/ CARS analytics.
    val partnerSponsorShipTag: String? = null,
    val isPresentAlcoholProduct: Boolean = false,
) : Parcelable, BaseScoreInnitObject(
    customProductScoreInnit = customProductScoreInnit,
    standardProductScoreInnit = standardProductScoreInnit,
) {

    @Keep
    enum class LotType {
        PICNIC,
        VIRTUEL,
    }

    @Keep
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
        PPV,
    }

    @Parcelize
    @Keep
    data class CountdownDiscount(
        val countdown: Int,
        val type: String,
    ) : Parcelable

    @Parcelize
    @Keep
    data class Pictogram(
        val id: Int,
        val idCategory: Int,
        val labelCategory: String = "",
        val imageUrl: String = "",
        val idZone: Int,
        val tooltip: String = "",
    ) : Parcelable {

        enum class CategoryType(val id: Int) {
            QUALITY(6),
            QUALITY_LOCAL_PRODUCER(34),
            FIFTY_YEARS(29),
        }
    }

    @Parcelize
    @Keep
    data class CustomBanner(
        val backgroundColor: String,
        val textColor: String,
        val title: String,
        val redirectionId: String?,
    ) : Parcelable

    @Parcelize
    @Keep
    data class Collector(
        val collectorLabel: String,
        val collectorIcon: String,
        val collectorPoint: Int,
    ) : Parcelable
}

@Parcelize
@Keep
data class Mode(
    val isPriceFixed: Boolean? = true,
    val label: String?,
    val code: String?,
    val freeDeliveryThresholdAmount: Double? = null,
    val totalDeliveryMinDays: Int? = null,
    val price: Double?,
) : Parcelable {
    companion object {
        private const val STANDARD_DELIVERY_CODE = "5"
    }

    val isStandard: Boolean get() = code == STANDARD_DELIVERY_CODE
    fun isValid(): Boolean = label != null && code != null
}

@Parcelize
@Keep
data class Description(
    val subtitle: String,
    val text: String,
) : Parcelable

@Parcelize
@Keep
data class Delivery(
    val label: String?,
    val shippingPrice: Double?,
    val shippingMode: String?,
    val modes: List<Mode>?,
    val type: String?,
) : Parcelable

@Parcelize
@Keep
data class Seller(
    val id: String? = null,
    val name: String? = "",
    @SerializedName("rating") val ratings: Ratings? = null,
    @SerializedName("url") val detailSeller: String? = null,
) : Parcelable

@Parcelize
@Keep
data class Ratings(
    val rate: Float?,
    val reviewsCount: Int?,
) : Parcelable

@Parcelize
@Keep
data class ProductMarketPlace(
    val delivery: Delivery?,
    var offerId: String?,
    val offers: List<SimilarOffer>?,
    val state: String?,
    @SerializedName("avantages") val benefits: List<Benefit>?,
    val seller: Seller?,
) : Parcelable

@Parcelize
@Keep
data class SimilarOffer(
    val bestOffer: Boolean,
    val itemId: String? = null,
    val itemParentId: String? = null,
    val delivery: Delivery? = null,
    @SerializedName("offerId", alternate = arrayOf("offer_id")) val offerId: String?,
    @SerializedName("unit_price", alternate = arrayOf("prix")) val unitPrice: Double?,
    @SerializedName("price") val price: Double,
    val state: String? = null,
    val seller: Seller?,
    val prixBarre: Double? = null,
    val quantity: Int = 0,
    val stock: Int? = null,
    @SerializedName("avantages") val benefits: List<Benefit>? = null,
    @SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Double? = null,
    val privateCopyTax: Double? = null,
) : Parcelable

@Parcelize
@Keep
data class State(
    val states: List<States>?,
    val value: String?,
) : Parcelable

@Parcelize
@Keep
data class States(
    val description: List<Description>?,
    val title: String?,
) : Parcelable

fun Product.hasPicnicLotProducts(): Boolean =
    this.typeLot == PICNIC && !this.productsLotList.isNullOrEmpty()

fun Product.getChosenOffer(offerId: String?) = marketPlace?.offers?.firstOrNull {
    it.offerId == offerId
}

fun Product.getIdProduct(offerId: String? = null): String =
    offerId?.let {
        getChosenOffer(it)?.itemId ?: ""
    } ?: itemId ?: ""

@Keep
const val ITM_SELLER_ID = "ITM"

@Keep
const val ITM_SELLER_NAME = "Intermarché"

@Parcelize
@Keep
data class Tracking(
    val type: String,
    val code: String,
) : Parcelable {

    fun getPrediggoCode(): String? = code.takeIf { type == TrackingTypes.PREDIGGO.name }

    enum class TrackingTypes {
        PREDIGGO,
    }
}
