package com.intermarche.moninter.data.network.store

import com.google.gson.annotations.SerializedName


data class StoreDetailsJson(
        @SerializedName("identifiantPdv") val id: String, //06583
        @SerializedName("telephoneSociete") val tel: String, //0143965474
        @SerializedName("fax") val fax: String, //01 43 96 54 83
        @SerializedName("email") val email: String, //pdv06583@mousquetaires.com
        @SerializedName("adresse1") val address1: String, //12 avenue Gambetta
        @SerializedName("adresse2") val address2: String,
        @SerializedName("commune") val city: String?, //MAISONS ALFORT
        @SerializedName("codePostal") val zipCode: String, //94700
        @SerializedName("region") val region: String, //Paris
        @SerializedName("latitude") val lat: Double, //48.81013
        @SerializedName("longitude") val long: Double, //2.43621
        @SerializedName("enseigne") val enseigne: String, //Intermarché Express
        @SerializedName("vocation") val vocation: String, //Express
        @SerializedName("horaires") val schedules: Map<String, ScheduleJson>?,
        @SerializedName("services") val services: List<StoreDetailsServiceJson>?,
        @SerializedName("typeLivraisonOuvert") val activeDeliveryMethods: List<String>? // [ "DRIVE", "A_DOMICILE" ]
) {

    data class StoreDetailsServiceJson(
            @SerializedName("code") val code: String,
            @SerializedName("libelle") val label: String?,
            @SerializedName("description") val description: String?)

    data class ScheduleJson(@SerializedName("debutMatin") val morningStart: String,
                            @SerializedName("finMatin") val morningEnd: String,
                            @SerializedName("debutApresMidi") val afternoonStart: String,
                            @SerializedName("finApresMidi") val afternoonEnd: String)
}
