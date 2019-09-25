package com.intermarche.moninter.data.network.product

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.Catalogue
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.SimilarOffer
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ProductJson(
        @SerializedName("idProduit") val productId: String,
        @SerializedName("produitEan13") val ean13: String?,
        @SerializedName("marque") val brand: String?,
        @SerializedName("libelle") val label: String,
        @SerializedName("conditionnement") val packaging: String?,
        @SerializedName("prix") val price: Double,
        @SerializedName("prixKg") val pricePerUnit: Double?,
        @SerializedName("prixBarre") val strikethroughPrice: Double?,
        @SerializedName("poidsMinimum") val minWeight: Int?,
        @SerializedName("qteMaxPanier") val maxAmount: Int?,
        @SerializedName("capacite") val weightVolume: Int?,
        @SerializedName("pviIncrement") val pviIncrement: Int?,
        @SerializedName("typeProduit") val type: ProductTypeJson?,
        @SerializedName("unitePrixVente") val unitSalesPriceType: UnitSalesPriceTypeJson?,
        @SerializedName("images") val imageUrls: List<String>?,
        @SerializedName("stock") val stock: Int?,
        @SerializedName("substituable") val isSubstitutable: Boolean?,
        @SerializedName("privateData") val privateData: String? = null,
        @SerializedName("avantages") val benefits: List<BenefitJson>?,
        @SerializedName("compatibleConsigne") val isDrive24Compatible: Boolean?,
        @SerializedName("idRayon") val shelveId: Int?,
        @SerializedName("idFamille") val familyId: Int?,
        @SerializedName("pictogrammes") val pictograms: List<PictogramJson>?,
        @SerializedName("collectorPartenaire") val isCollectorPartners: Boolean?,
        @SerializedName("libelleVignette") val collectorLabel: String? = null,
        @SerializedName("vignetteCollector") val collectorPoint: Int?,
        @SerializedName("pictoCollector") val collectorIcon: String? = null,
        @SerializedName("origine") val productOrigin: String? = null,
        @SerializedName("idUnivers") val universeId: Int?,
        @SerializedName("dispoCataloguePdv") val isAvailableInStore: Boolean?,
        @SerializedName("catalog")val catalog :CatalogProduct?,
        @SerializedName("offers") val offers: List<SimilarOffer>? = emptyList(),
        @SerializedName("marketplace") val marketPlace: ProductMarketPlace? = null) : Parcelable {

    @Parcelize
    data class ProductTypeJson(val code: String, val value: String) : Parcelable

    @Parcelize
    data class UnitSalesPriceTypeJson(val code: String? = null, val value: String) : Parcelable

    @Parcelize
    data class BenefitJson(@SerializedName("categorie") val category: String,
                           @SerializedName("type") val type: String,
                           @SerializedName("valeur") val value: Double?,
                           @SerializedName("remise") val discount: Double,
                           @SerializedName("dateFin") val endDate: String,
                           @SerializedName("quantiteLot") val bundleSize: Int?,
                           @SerializedName("maxDeclenchement") val maxAllowedCount: Int?) : Parcelable

    @Parcelize
    data class PictogramJson(
            @SerializedName("idPicto") val idPicto: Int,
            @SerializedName("idCategorie") val idCategory: Int,
            @SerializedName("libelleCategorie") val labelCategory: String?,
            @SerializedName("image") val imageUrl: String?,
            @SerializedName("idZone") val idZone: Int,
            @SerializedName("infoBulle") val tooltip: String?) : Parcelable
}
enum class CatalogProduct(value: String){
    MKP(value = "mkp"),
    PDV(value = "pdv")
}

