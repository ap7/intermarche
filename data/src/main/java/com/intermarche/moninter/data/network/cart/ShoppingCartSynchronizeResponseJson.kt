package com.intermarche.moninter.data.network.cart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationJson
import com.intermarche.moninter.domain.product.Product.LotType
import com.intermarche.moninter.domain.product.Vendeur
import org.threeten.bp.ZonedDateTime

class ShoppingCartSynchronizeResponseJson {

    data class ShoppingCartJson(
            @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: ZonedDateTime,
            @SerializedName("products") val products: List<ItemJson>,
            @SerializedName("valorisation") val valorization: ValorizationJson?,
            @SerializedName("animations") val animations: List<ShopAnimationJson>?,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?,
            @SerializedName("montantPanierTotal") val totalPrice: Double?,
            @SerializedName("detailPaniers") val detailPaniers: DetailsPaniersJson? = null,
            @SerializedName("identifiantPanier") val cartId: String? = null,
            @SerializedName("metaData") val metaData: MetaDataJson? = null,
            @SerializedName("lots") val lotProductsList: List<ItemLotJson>? = null,
            @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean? = null
    ) {

        data class ItemJson(
                @SerializedName("product") val product: ProductJson,
                @SerializedName("quantity") val quantity: Int,
                @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean,
                @SerializedName("montant") val price: Double?,
                @SerializedName("commentaire") val comment: String?)

        data class ItemLotJson(
                @SerializedName("quantity") val quantity: Int,
                @SerializedName("produitEan13") val productId: String,
                @SerializedName("typeLot") val typeLot: LotType
        )

        data class ValorizationJson(
                @SerializedName("montantTotalBRI") val totalDiscount: Double,
                @SerializedName("statutCalculBRI") val totalDiscountStatus: String,
                @SerializedName("montantTotalFID") val totalLoyaltyCardBenefit: Double,
                @SerializedName("statutCalculFID") val totalLoyaltyCardBenefitStatus: String,
                @SerializedName("collectors") val collectors: List<CollectorJson>)

        data class CollectorJson(
                @SerializedName("idCollector") val collectorId: Int,
                @SerializedName("libelleVignette") val libelleCollector: String,
                @SerializedName("nbVignette") val vignetteNumber: Int,
                @SerializedName("pictoCollector") val vignettePicto: String?)

        data class MetaDataJson(
                @SerializedName("valid") val valid: List<String>? = emptyList(),
                @SerializedName("invalid") val invalid: CheckoutConflictsJson
        )

        data class CheckoutConflictsJson(
                @SerializedName("avantage") val invalidAdvantagesProducts: List<String> = emptyList(),
                @SerializedName("indisponible") val unavailableProducts: List<String> = emptyList(),
                @SerializedName("stock") val noStockProducts: List<String> = emptyList(),
                @SerializedName("stockPartiel") val stockChanged: List<String> = emptyList())

        data class DetailsPaniersJson(
                @SerializedName("mkp") val markertPlaceCart: CartInfoJson?,
                @SerializedName("pdv") val pdvCartJson: CartInfoJson?
        )

        data class CartInfoJson(
                @SerializedName("montantTotalPanier") val montantTotalPanier: Double?,
                @SerializedName("nombreArticles") val nombreArticles: Int?,
                @SerializedName("valorisation") val valorisation: CartValorizationJson?
        )

        data class CartValorizationJson(
                @SerializedName("collectors") val collectors: List<CollectorJson>?,
                @SerializedName("montantTotalBRI") val montantTotalBRI: Double?,
                @SerializedName("montantTotalFID") val montantTotalFID: Double?,
                @SerializedName("statutCalculBRI") val statutCalculBRI: String?,
                @SerializedName("statutCalculCollectors") val statutCalculCollectors: String?,
                @SerializedName("statutCalculFID") val statutCalculFID: String?
        )
    }
}
