package com.intermarche.moninter.network.product

import com.google.gson.annotations.SerializedName

data class Product(
        @SerializedName("EAN13") val ean13: String,
        @SerializedName("id_type_produit") val productTypeId: Int,
        @SerializedName("id_type_marque") val brandTypeId: Int,
        @SerializedName("id_type_unite_prix_vente") val priceUnitTypeId: Int,
        @SerializedName("UNITEMESURE") val measureUnit: Int,
        @SerializedName("POIDSVOLUME") val weightVolume: Int,
        @SerializedName("CODENOMENCL") val nomenclatureCode: String,
        @SerializedName("LIBNOMENCL") val nomenclatureLabel: String,
        @SerializedName("LIBCOMMERCIAL") val commercialLabel: String,
        @SerializedName("LIBARTICLE") val articleLabel: String,
        @SerializedName("LIBCAISSE") val cashierLabel: String,
        @SerializedName("UNIVERS") val universe: String,
        @SerializedName("MARQUEETIQUETTE") val etiquetteBrand: String,
        @SerializedName("TXTVA") val tax: Int,
        @SerializedName("IMAGE") val imageUrl: String
)