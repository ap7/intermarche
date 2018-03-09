package com.intermarche.moninter.data.network.account.management

import com.google.gson.annotations.SerializedName

/**
 * List of user adresses.
 */
class UserAddressesJson(
        @SerializedName("adressesFacturation") val billingAddresses: List<UserAddressJson>?,
        @SerializedName("adressesLivraison") val shippingAddresses: List<UserAddressJson>?
) {

    /**
     * A user address.
     */
    class UserAddressJson(
            @SerializedName("adresse1") val address1: String?,
            @SerializedName("adresse2") val address2: String?,
            @SerializedName("adresse3") val address3: String?,
            @SerializedName("adresse4") val address4: String?,
            @SerializedName("adresseRc") val isGroundFloor: Boolean?,
            @SerializedName("appartement") val isFlat: Boolean?,
            @SerializedName("ascenseur") val hasElevator: Boolean?,
            @SerializedName("civilite") val civility: String?,
            @SerializedName("codePostal") val zipCode: String,
            @SerializedName("consigneLivreur") val adviceForDeliveryMan: String?,
            @SerializedName("digicode") val digiCode: String?,
            @SerializedName("id") val id: Int,
            @SerializedName("idCommune") val cityId: Int,
            @SerializedName("libelle") val label: String,
            @SerializedName("mob") val mobilePhoneNumber: String?,
            @SerializedName("nom") val lastName: String,
            @SerializedName("pays") val countryName: String,
            @SerializedName("prenom") val firstName: String,
            @SerializedName("principale") val isMainAddress: Boolean,
            @SerializedName("tel") val homePhoneNumber: String?,
            @SerializedName("ville") val cityName: String
    )

}
