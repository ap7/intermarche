package com.intermarche.moninter.data.network.order

import com.google.gson.annotations.SerializedName
import org.threeten.bp.ZonedDateTime

data class OrdersPlacedResponse(@SerializedName("commandes") val orders: List<OrderPlacedJson>) {

    data class OrderPlacedJson(
            @SerializedName("nomMagasin") val storeName: String,
            @SerializedName("typeLivraison") val deliveryMethod: String,
            @SerializedName("statutCommande") val orderStatus: String,
            @SerializedName("dateCreation") val creationDateTime: ZonedDateTime,
            @SerializedName("nbProduits") val itemCount: Int,
            @SerializedName("creneauSouhaite") val pickUpTimeSlot: TimeSlotJson,
            @SerializedName("dateLivraison") val deliveryDateTime: ZonedDateTime?,
            @SerializedName("moyenDePaiement") val paymentMethod: String,
            @SerializedName("typeDePaiement") val paymentType: String,
            @SerializedName("totalCommande") val totalPayable: Double,
            @SerializedName("devise") val currency: String) {

        data class TimeSlotJson(@SerializedName("date") val date: String,
                                @SerializedName("heureDebut") val start: String,
                                @SerializedName("heureFin") val end: String)
    }
}



