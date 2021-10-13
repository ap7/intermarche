package com.intermarche.moninter.data.network.order

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import org.threeten.bp.ZonedDateTime

data class OrdersPlacedResponse(@SerializedName("commandes") val orders: List<OrderPlacedJson>) {

    data class OrderPlacedJson(
            @SerializedName("numeroCommande") val orderNumber: String,
            @SerializedName("nomMagasin") val storeName: String,
            @SerializedName("pdv") val store: StoreInfoJson?,
            @SerializedName("typeLivraison") val deliveryMethod: String,
            @SerializedName("statutCommande") val orderStatus: String,
            @SerializedName("dateCreation") val creationDateTime: ZonedDateTime,
            @SerializedName("nbProduits") val itemCount: Int,
            @SerializedName("creneauSouhaite") val pickupTimeSlot: TimeSlotJson,
            @SerializedName("dateLivraison") val deliveryDateTime: ZonedDateTime?,
            @SerializedName("moyenDePaiement") val paymentMethod: String,
            @SerializedName("typeDePaiement") val paymentType: String,
            @SerializedName("totalCommande") val totalPayable: Double,
            @SerializedName("estModifiableOuAnnulable") val isCancelable: Boolean,
            @SerializedName("articles") val items: List<ItemJson>,
            @SerializedName("devise") val currency: String,
            @SerializedName("totalBri") val totalBri: Double,
            @SerializedName("totalBonsAchat") val totalBonsAchat: Double,
            @SerializedName("totalCodeReduction") val totalCodeReduction: Double,
            @SerializedName("urlFacture") val invoiceUrl: String?,
            @SerializedName("dateAnnulation") val cancellationDateTime: ZonedDateTime? = null) {

        data class TimeSlotJson(@SerializedName("date") val date: String,
                                @SerializedName("heureDebut") val start: String,
                                @SerializedName("heureFin") val end: String)

        data class StoreInfoJson(@SerializedName("identifiantPdv") val storeId: String,
                                 @SerializedName("adresse1") val address: String,
                                 @SerializedName("codePostal") val zipCode: String,
                                 @SerializedName("commune") val city: String,
                                 @SerializedName("region") val region: String,
                                 @SerializedName("enseigne") val tradeName: String,
                                 @SerializedName("vocation") val model: String?)

        data class ItemJson(
                @SerializedName("accepteSubstitution") val isProductReplacementOn: Boolean,
                @SerializedName("commentaireClient") val clientInstructions: String?,
                @SerializedName("idProduit") val productId: String,
                @SerializedName("image") val image: String,
                @SerializedName("infoProduit") val product: ProductJson?,
                @SerializedName("libelle") val label: String,
                @SerializedName("marque") val brand: String,
                @SerializedName("typeProduit") val productType: ProductJson.ProductTypeJson,
                @SerializedName("prix") val price: Double,
                @SerializedName("pviIncrement") val quantityIncrement: Int,
                @SerializedName("poidsMinimum") val firstQuantityIncrement: Int,
                @SerializedName("quantite") val quantityIncrementCount: Int,
                @SerializedName("montant") val amountPaid: Double)
    }
}



