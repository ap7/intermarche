package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.Account.Corporation
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.feature_flipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.DateFormatter
import org.threeten.bp.LocalDate

data class AccountRequest(val isPro: Boolean,
                          val email: String?,
                          val attachLSCard: Boolean?,
                          val password: String?,
                          val oldPassword: String?,
                          val gender: Gender?,
                          val firstName: String?,
                          val lastName: String?,
                          val birthDate: String?,
                          val phone: String?,
                          val cellPhone: String?,
                          val address: String?,
                          val building: String?,
                          val sublocality: String?,
                          val floor: Floor?,
                          val postCode: String?,
                          val city: String?,
                          val country: Country?,
                          val optins: Optins?,
                          val optouts: OptOuts?,
                          val corporation: Corporation?,
                          val storeId: String?,
                          val loyaltyCardNumber: String?,
                          val loyaltyStoreId: String?,
                          val loyaltyCardStatus: Int?,
                          val isCreatingLoyaltyCard: Boolean?,
                          val activeCard: Boolean?,
                          val listOfTos: List<TosData>? = emptyList())

class AccountRequestBuilder private constructor() {

    class OptinBuilder {
        var email: Boolean? = null
        var mail: Boolean? = null
        var sms: Boolean? = null
        var shareDetails: Boolean? = null
        var phone: Boolean? = null
        var groupement: Boolean? = null
        var emailItm: Boolean? = null
        var smsItm: Boolean? = null
        var emailPartner: Boolean? = null
        var smsPartner: Boolean? = null
        var smartConso: Boolean? = null
    }

    class OptoutBuilder {
        var communication: Boolean? = null
        var navigation: Boolean? = null
        var cibling: Boolean? = null
    }

    class CorporationBuilder {
        lateinit var companyName: String
        lateinit var siren: String
    }

    companion object {
        fun createAccountRequest(f: AccountRequestBuilder.() -> Unit): AccountRequest {
            val accountCreationBuilder = AccountRequestBuilder()
            accountCreationBuilder.f()
            return AccountRequest(isPro = accountCreationBuilder.isPro,
                                  email = accountCreationBuilder.email,
                                  password = accountCreationBuilder.password,
                                  oldPassword = accountCreationBuilder.oldPassword,
                                  firstName = accountCreationBuilder.firstName,
                                  lastName = accountCreationBuilder.lastName,
                                  birthDate = accountCreationBuilder.birthDate?.let { DateFormatter.format(it) },
                                  gender = accountCreationBuilder.gender,
                                  phone = accountCreationBuilder.phone,
                                  cellPhone = accountCreationBuilder.cellPhone,
                                  address = accountCreationBuilder.address,
                                  building = accountCreationBuilder.building,
                                  sublocality = accountCreationBuilder.sublocality,
                                  floor = accountCreationBuilder.floor,
                                  city = accountCreationBuilder.city,
                                  postCode = accountCreationBuilder.postCode,
                                  country = accountCreationBuilder.country,
                                  corporation = accountCreationBuilder.corporation,
                                  optins = accountCreationBuilder.optins,
                                  optouts = accountCreationBuilder.optOuts,
                                  storeId = accountCreationBuilder.storeId,
                                  loyaltyCardNumber = accountCreationBuilder.loyaltyCardNumber,
                                  loyaltyStoreId = accountCreationBuilder.loyaltyStoreId,
                                  loyaltyCardStatus = accountCreationBuilder.loyaltyCardStatus,
                                  isCreatingLoyaltyCard = accountCreationBuilder.isCreatingLoyaltyCard,
                                  attachLSCard = accountCreationBuilder.attachLSCard,
                                  listOfTos = accountCreationBuilder.codeCgu?.let { code ->
                                      accountCreationBuilder.versionCgu?.let { version ->
                                          listOf(TosData(code = code, version = version))
                                      } ?: emptyList()
                                  } ?: emptyList(),
                                  activeCard = accountCreationBuilder.activeCard
            )
        }
    }

    var storeId: String? = null
    var loyaltyStoreId: String? = null
    var loyaltyCardNumber: String? = null
    var loyaltyCardStatus: Int? = null
    var isCreatingLoyaltyCard: Boolean? = null
    var isPro: Boolean = false
    var firstName: String? = null
    var lastName: String? = null
    var birthDate: LocalDate? = null
    var email: String? = null
    var password: String? = null
    var oldPassword: String? = null
    var phone: String? = null
    var cellPhone: String? = null
    var gender: Gender? = null
    var address: String? = null
    var sublocality: String? = null
    var building: String? = null
    var postCode: String? = null
    var city: String? = null
    var country: Country? = null
    var floor: Floor? = null
    var attachLSCard: Boolean? = null
    var codeCgu: String? = null
    var versionCgu: String? = null
    private var optins: Optins? = null
    private var optOuts: OptOuts? = null
    private var corporation: Corporation? = null
    var activeCard: Boolean? = null

    fun optins(f: OptinBuilder.() -> Unit) {
        val optinsBuilder = OptinBuilder()
        optinsBuilder.f()
        optins = if (FeatureFlippingConfig.isConsentManagementEnabled()) Optins(email = null,
                                                                                mail = optinsBuilder.mail,
                                                                                sms = null,
                                                                                shareDetails = null,
                                                                                phone = null,
                                                                                groupement = null,
                                                                                emailItm = optinsBuilder.emailItm,
                                                                                smsItm = optinsBuilder.smsItm,
                                                                                emailPartner = optinsBuilder.emailPartner,
                                                                                smsPartner = optinsBuilder.smsPartner,
                                                                                smartConso = optinsBuilder.smartConso) else Optins(email = optinsBuilder.email,
                                                                                                             mail = optinsBuilder.mail,
                                                                                                             sms = optinsBuilder.sms,
                                                                                                             shareDetails = optinsBuilder.shareDetails,
                                                                                                             phone = optinsBuilder.phone,
                                                                                                             groupement = optinsBuilder.groupement,
                                                                                                             emailItm = null,
                                                                                                             smsItm = null,
                                                                                                             emailPartner = null,
                                                                                                             smsPartner = null,
                                                                                                             smartConso = null)

    }

    fun optouts(f: OptoutBuilder.() -> Unit) {
        val optoutBuilder = OptoutBuilder()
        optoutBuilder.f()
        optOuts = if (FeatureFlippingConfig.isConsentManagementEnabled()) {
            OptOuts(communications = optoutBuilder.communication,
                    navigation = optoutBuilder.navigation,
                    cibling = optoutBuilder.cibling)
        } else {
            null
        }

    }

    fun corporation(f: CorporationBuilder.() -> Unit) {
        val corporationBuilder = CorporationBuilder()
        corporationBuilder.f()
        corporation = Corporation(companyName = corporationBuilder.companyName, siren = corporationBuilder.siren)
    }

}

data class TosData(val dateOfAcceptation: String = DateFormatter.format(LocalDate.now()), val code: String, val version: String)