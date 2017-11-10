package com.intermarche.moninter.data.network.account

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Address
import com.intermarche.moninter.domain.account.Account.Corporation
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.Account.Optins

class AccountJson(@SerializedName("email") val email: String?,
                  @SerializedName("mdp") val password: String?,
                  @SerializedName("civilite") val gender: Int?,
                  @SerializedName("prenom") val firstName: String?,
                  @SerializedName("nom") val lastName: String?,
                  @SerializedName("dateN") val birthDate: String?,
                  @SerializedName("tel") val phone: String?,
                  @SerializedName("mob") val cellPhone: String?,
                  @SerializedName("adresse3") val address: String?,
                  @SerializedName("adresse2") val building: String?,
                  @SerializedName("adresse4") val sublocality: String?,
                  @SerializedName("codePostal") val postCode: String?,
                  @SerializedName("ville") val city: String?,
                  @SerializedName("pays") val country: String?,
                  @SerializedName("optins") val optins: List<OptinJson>?,
                  @SerializedName("personneMorale") val corporation: CorporationJson?,
                  @SerializedName("pdvDrive") val storeId: String?,
                  @SerializedName("pdvFid") val loyaltyStoreId: String?,
                  @SerializedName("numfid") val loyaltyCardNumber: String?,
                  @SerializedName("veutCarteDemat") val isCreatingLoyaltyCard: Boolean?,
                  @SerializedName("statutCarteFidDemat") val loyaltyCardStatus: Int?,
                  @SerializedName("statutAdrOrda") private val addressValidationStatus: Int?,
                  @SerializedName("dateAdrOrda") private val addressValidationDate: String?,
                  @SerializedName("dateEmailOrda") private val emailValidationDate: String?) {


    class OptinJson(@SerializedName("nom") val name: String,
                    @SerializedName("valeur") val value: Boolean)


    class CorporationJson(@SerializedName("raisonSociale") val companyName: String?,
                          @SerializedName("siren") val siren: String?)
}

fun AccountJson.toAccount(genders: List<Gender>, countries: List<Country>): Account {
    val corporationLocal = corporation?.let {
        if (it.companyName != null && it.siren != null)
            Corporation(companyName = it.companyName, siren = it.siren) else null
    }
    val birthDate = birthDate
    val fromStatusCode = AccountLoyaltyCardStatusEnum.fromStatusCode(loyaltyCardStatus)
    val isLoyaltyPending = AccountLoyaltyCardStatusEnum.ON_GOING == fromStatusCode || AccountLoyaltyCardStatusEnum.ASKED == fromStatusCode

    val address = if (address != null && postCode != null && city != null && countries.find { it.code == country } != null)
        Address(address, postCode, city, countries.find { it.code == country }!!, building, sublocality) else null

    return Account(
            storeId = storeId,
            cellPhone = cellPhone,
            phone = phone,
            lastName = lastName,
            firstName = firstName,
            birthDate = birthDate,
            email = email,
            password = password,
            address = address,
            optins = optins?.let { Optins(optins[0].value, optins[1].value, optins[2].value, optins[3].value) },
            corporation = corporationLocal,
            isPro = corporationLocal != null && birthDate != null,
            gender = genders.find { it.value == gender },
            isLoyaltyPending = isLoyaltyPending,
            loyaltyCard = if (loyaltyCardNumber == null) null else LoyaltyCard(cardNumber = loyaltyCardNumber, storeId = loyaltyStoreId!!))
}

enum class AccountLoyaltyCardStatusEnum(val statusCode: Int) {
    NOT_ASKED(0),
    ON_GOING(1),
    OK(2),
    ASKED(3),
    FAILED(10);

    companion object {
        private val map = AccountLoyaltyCardStatusEnum.values().associateBy(AccountLoyaltyCardStatusEnum::statusCode)
        fun fromStatusCode(statusCode: Int? = 0) = map[statusCode]
    }
}