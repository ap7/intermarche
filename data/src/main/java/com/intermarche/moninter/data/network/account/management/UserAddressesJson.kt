package com.intermarche.moninter.data.network.account.management

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.account.entity.NewAccountJson

/**
 * List of user adresses.
 */
@Keep
class UserAddressesJson(
    @SerializedName("adressesFacturation") val billingAddresses: List<UserAddressJson>?,
    @SerializedName("adressesLivraison") val shippingAddresses: List<UserAddressJson>?,
) {

    /**
     * A user address.
     */
    @Suppress("LongParameterList")
    @Keep
    class UserAddressJson(
        @SerializedName("adresse1", alternate = ["address1"]) val address1: String?,
        @SerializedName("adresse2", alternate = ["address2"]) val address2: String?,
        @SerializedName("adresse3", alternate = ["address3"]) val address3: String?,
        @SerializedName("adresse4", alternate = ["address4"]) val address4: String?,
        // adresseRc: addresse Référentiel Client.
        @SerializedName("adresseRc", alternate = ["rcAddress"]) val isCRAddress: Boolean?,
        @SerializedName("appartement", alternate = ["apartment"]) val isFlat: Boolean?,
        @SerializedName("ascenseur", alternate = ["elevator"]) val hasElevator: Boolean?,
        @SerializedName("checksum") val checksum: String? = null,
        @SerializedName("civilite", alternate = ["civility"]) val civility: String? = null,
        @SerializedName("codePostal", alternate = ["zipCode"]) val zipCode: String,
        @SerializedName("consigneLivreur") val adviceForDeliveryMan: String?,
        @SerializedName("digicode") val digiCode: String?,
        @SerializedName("id", alternate = ["addressId"]) val id: Int?,
        @SerializedName("libelle", alternate = ["addressLabel"]) val label: String? = "",
        @SerializedName("mob") val mobilePhoneNumber: String?,
        @SerializedName("nom", alternate = ["lastName"]) val lastName: String? = "",
        @SerializedName("pays", alternate = ["country"]) val countryCode: String = "",
        @SerializedName("prenom", alternate = ["firstName"]) val firstName: String? = "",
        @SerializedName(
            "principale",
            alternate = ["isMainAddress"],
        ) val isMainAddress: Boolean? = false,
        @SerializedName("tel") val homePhoneNumber: String?,
        @SerializedName("validity") val validity: ValidityJson? = null,
        @SerializedName("ville", alternate = ["city"]) val cityName: String,
        @SerializedName("ignoreValidation") val ignoreValidation: Boolean? = null,
    )

    @Keep
    class ValidityJson(
        @SerializedName("serviceProvider") val serviceProvider: String?,
        @SerializedName("valid") val valid: Boolean,
        @SerializedName("verificationDate") val verificationDate: String?,
        @SerializedName("ignore") val ignore: Boolean,
        @SerializedName("coordinates") val coordinates: NewAccountJson.AddressCoordinatesJson?,
    )
}
