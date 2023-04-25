package com.intermarche.moninter.data.network.product

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.data.network.product.details.FlashSaleJson
import com.intermarche.moninter.data.network.product.details.ProductScoreInnitJson
import com.intermarche.moninter.domain.product.Delivery
import com.intermarche.moninter.domain.product.Product.LotType
import com.intermarche.moninter.domain.product.Seller
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ProductJson(
    @SerializedName("idProduit") val productId: String? = null,
    @SerializedName("identifier") val productIdNtf: String? = null,
    @SerializedName("itemId") val itemId: String? = null,
    @SerializedName("itemParentId") val itemParentId: String? = null,
    @SerializedName("produitEan13") val ean13: String?,
    @SerializedName("marque") val brand: String?,
    @SerializedName("libelle") val label: String?,
    @SerializedName("conditionnement") val packaging: String?,
    @SerializedName("prix") val price: Double,
    @SerializedName("unitPrice") val pricePerUnit: Double?,
    @SerializedName("prixBarre") val strikethroughPrice: Double?,
    @SerializedName("poidsMinimum") val minWeight: Int?,
    @SerializedName("qteMaxPanier") val maxAmount: Int?,
    @SerializedName("capacite") val weightVolume: Int?,
    @SerializedName("pviIncrement") val pviIncrement: Int?,
    @SerializedName("typeProduit") val type: ProductTypeJson?,
    @SerializedName("unitePrixVente") val unitSalesPriceType: UnitSalesPriceTypeJson?,
    @SerializedName("images") val imageUrls: List<String>?,
    @SerializedName("image") val image: String? = null,
    @SerializedName("quantite") val lotItemQuantity: Int? = null,
    @SerializedName("stock") val stock: Int?,
    @SerializedName("substituable") val isSubstitutable: Boolean?,
    @SerializedName("privateData") val privateData: String? = null,
    @SerializedName("avantages") val benefits: List<BenefitJson>?,
    @SerializedName("discountAmount") val discountAmount: Double? = null,
    @SerializedName("compatibleConsigne") val isDrive24Compatible: Boolean?,
    @SerializedName("idRayon") val shelveId: Int?,
    @SerializedName("idFamille") val familyId: Int?,
    @SerializedName("pictogrammes") val pictograms: List<PictogramJson>?,
    @SerializedName("customBanner") val customBanner: CustomBannerJson? = null,
    @SerializedName("collectorPartenaire") val isCollectorPartners: Boolean?,
    @SerializedName("libelleVignette") val collectorLabel: String? = null,
    @SerializedName("vignetteCollector") val collectorPoint: Int?,
    @SerializedName("pictoCollector") val collectorIcon: String? = null,
    @SerializedName("origine") val productOrigin: String? = null,
    @SerializedName("idUnivers") val universeId: Int?,
    @SerializedName("dispoCataloguePdv") val isAvailableInStore: Boolean?,
    @SerializedName("catalog") val catalog: CatalogProduct?,
    @SerializedName("offers") val offers: List<SimilarOfferJson>? = emptyList(),
    @SerializedName("marketplace") val marketPlace: ProductMarketPlaceJson? = null,
    @SerializedName("typeLot") val typeLot: LotType? = null,
    @SerializedName("idLot") val idLot: Int? = null,
    @SerializedName("produitsLot") val lotListProductsJson: List<ProductJson>? = emptyList(),
    @SerializedName("score") val standardProductScoreInnitJson: ProductScoreInnitJson? = null,
    @SerializedName("customScore") val customProductScoreInnitJson: ProductScoreInnitJson? = null,
    @SerializedName("libelleEquivalentGrammage") val libelleGrammage: String? = null,
    @SerializedName("hasAlternativeProducts") val hasAlternatives: Boolean? = null,
    @SerializedName("poidsUnite") val weightUnit: Int? = null,
    @SerializedName("categorie") val category: String? = null,
    @Deprecated("20210929 - replaced by tracking field en structure ECITM-16852")
    @SerializedName("trackingCode")
    val trackingCode: String? = null,
    @SerializedName("tracking") val tracking: TrackingJson? = null,
    @SerializedName("metadataTracking") val metadataTracking: String? = null,
    @SerializedName("sponsored") val sponsored: Boolean? = null,
    @SerializedName("everydayProductAtBestPrice") val isEverydayProductAtBestPrice: Boolean? = null,
    @SerializedName("title") val gondolaLabel: String? = null
) : Parcelable {

    @Parcelize
    @Keep
    data class ProductTypeJson(val code: String, val value: String) : Parcelable

    @Parcelize
    @Keep
    data class UnitSalesPriceTypeJson(val code: String? = null, val value: String) : Parcelable

    @Parcelize
    @Keep
    data class BenefitJson(
        @SerializedName("categorie", alternate = ["category"]) val category: String,
        @SerializedName("type") val type: String,
        @SerializedName("valeur", alternate = ["value"]) val value: Double?,
        @SerializedName("remise", alternate = ["discount"]) val discount: Double,
        @SerializedName("dateFin", alternate = ["endDate"]) val endDate: String?,
        @SerializedName("quantiteLot", alternate = ["bundleQuantity"]) val bundleSize: Int?,
        @SerializedName(
            "maxDeclenchement",
            alternate = ["triggerMaximum"]
        ) val maxAllowedCount: Int?,
        @SerializedName(
            "venteFlash",
            alternate = ["flashSale"]
        ) val flashSaleJson: FlashSaleJson? = null,
        @SerializedName("dateDebut", alternate = ["startDate"]) val startDate: String? = null,
        @SerializedName("notOutOfDate") val notOutOfDate: Boolean? = null
    ) : Parcelable

    @Parcelize
    @Keep
    data class PictogramJson(
        @SerializedName("idPicto") val idPicto: Int,
        @SerializedName("idCategorie") val idCategory: Int,
        @SerializedName("libelleCategorie") val labelCategory: String?,
        @SerializedName("image") val imageUrl: String?,
        @SerializedName("idZone") val idZone: Int,
        @SerializedName("infoBulle") val tooltip: String?
    ) : Parcelable
}

@Parcelize
@Keep
data class CustomBannerJson(
    @SerializedName("backgroundColor") val backgroundColor: String?,
    @SerializedName("textColor") val textColor: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("redirectionId") val redirectionId: String?,
    @SerializedName("type") val type: String
) : Parcelable {
    @Keep
    enum class Type(val key: String) {
        SHOP("BOUTIQUE"),
        SHELVE("RAYON"),
        LIST("LISTE")
    }
}

@Parcelize
@Keep
data class ProductMarketPlaceJson(
    val delivery: Delivery?,
    val offerId: String?,
    val offers: List<SimilarOfferJson>?,
    val state: String?,
    @SerializedName("avantages") val benefits: List<BenefitJson>?,
    val seller: Seller?
) : Parcelable

@Parcelize
@Keep
data class SimilarOfferJson(
    val bestOffer: Boolean,
    val delivery: Delivery?,
    @SerializedName("itemId") val itemId: String? = null,
    @SerializedName("itemParentId") val itemParentId: String? = null,
    @SerializedName("offerId", alternate = arrayOf("offer_id")) val offerId: String?,
    @SerializedName("unitPrice", alternate = arrayOf("unit_price")) val unitPrice: Double?,
    @SerializedName("price", alternate = arrayOf("prix")) val price: Double?,
    val state: String?,
    val seller: Seller?,
    val prixBarre: Double?,
    val quantity: Int = 0,
    val stock: Int?,
    @SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Double? = null,
    @SerializedName("taxeCopiePrivee") val privateCopyTax: Double? = null,
    @SerializedName("avantages") val benefits: List<BenefitJson>?
) : Parcelable

@Keep
enum class CatalogProduct(value: String) {
    MKP(value = "MKP"),
    PDV(value = "PDV")
}

@Parcelize
@Keep
data class TrackingJson(
    @SerializedName("code") val code: String?,
    @SerializedName("type") val type: String?
) : Parcelable
