package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.domain.account.Account

class FullFormModel(private val defaultCountry: Account.Country?,
                    val countries: List<Account.Country>,
                    val genders: List<Account.Gender>,
                    val optinValues: List<OptinValue>) {

    var isPro: Boolean = false
    var companyName: String? = null
    var siren: String? = null
    var storeId: String? = null
    var loyaltyStoreId: String? = null
    var gender: Account.Gender? = null
    var firstName: String? = null
    var lastName: String? = null
    var birthDate: String? = null
    var email: String? = null
    var password: String? = null
    var address: String? = null
    var sublocality: String? = null
    var building: String? = null
    var postCode: String? = null
    var city: String? = null
    var country: Account.Country? = defaultCountry
        set(value) {
            field = value ?: defaultCountry
        }
    var phone: String? = null
    var optinEmail: OptinValue? = null
    var optinSms: OptinValue? = null
    var optinMail: OptinValue? = null
    var optinShareDetails: OptinValue? = null
    var loyaltyCardNumber: String? = null

}

data class OptinValue(val value: Boolean, val label: String) {
    override fun toString() = label
}