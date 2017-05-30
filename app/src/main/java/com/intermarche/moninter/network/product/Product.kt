package com.intermarche.moninter.network.product

import com.google.gson.annotations.SerializedName

data class Product(
        @SerializedName("EAN13") val ean13: String,
        @SerializedName("MARQUE") val brand: String?,
        @SerializedName("LIBELLECOURT") val label: String,
        @SerializedName("CONDITIONNEMENT") val conditioning: String,
        @SerializedName("POIDSVOLUME") val weightVolume: Int,
        @SerializedName("PRIXTTC") val price: Double,
        @SerializedName("id_type_unite_prix_vente") val priceType: PriceType,
        @SerializedName("IMAGE") val imageUrl: String) {

    data class PriceType(@SerializedName("libelle") val label: String)
}