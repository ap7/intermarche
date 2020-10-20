package com.intermarche.moninter.ui.account.signup

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import com.intermarche.moninter.BR
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.CompanyNameField
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.ANY
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.Field.SirenField
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.bindable
import org.threeten.bp.LocalDate

class FullFormModel(defaultCountry: Country?,
                    countries: List<Country>,
                    genders: List<Gender>,
                    val validator: FormValidator = FormValidator()) : BaseObservable() {

    val selectableGenders = genders.map { it to it.label }
    val selectableCountries = countries.map { it to it.label }
    val maxBirthDate = legalSubscriptionBirthDate
    @Bindable var isPro: Boolean = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.isPro)
        }

    @get:Bindable
    var companyName: String? by bindable(null, BR.companyName)
    val companyValidator = CompanyNameField

    @get:Bindable
    var siren: String? by bindable(null, BR.siren)

    val sirenValidator = SirenField

    @get:Bindable
    var storeId: String? by bindable(null, BR.storeId)

    @get:Bindable
    var loyaltyStoreId: String? by bindable(null, BR.loyaltyStoreId)

    @get:Bindable
    var gender: Account.Gender? by bindable(null, BR.gender)

    @get:Bindable
    var firstName: String? by bindable(null, BR.firstName)

    val firstNameValidator = FirstNameField

    @get:Bindable
    var lastName: String? by bindable(null, BR.lastName)

    val lastNameValidator = LastNameField

    @get:Bindable
    var birthDate: LocalDate? by bindable(hintSubscriptionBirthDate, BR.birthDate)

    @get:Bindable
    var email: String? by bindable(null, BR.email)

    val emailValidator = EmailField

    @get:Bindable
    var password: String? by bindable(null, BR.password)

    @get:Bindable
    var address: String?by bindable(null, BR.address)

    val addressValidator = AddressField

    @get:Bindable
    var sublocality: String? by bindable(null, BR.sublocality)

    @get:Bindable
    var building: String? by bindable(null, BR.building)

    @get:Bindable
    var postCode: String? by bindable(null, BR.postCode)

    val postCodeValidator = PostCodeField { country }

    @get:Bindable
    var city: String? by bindable(null, BR.city)

    val cityValidator = CityField

    var onCountryChanged: ((Country?) -> Unit)? = null
    @get:Bindable
    var country: Account.Country? by bindable(defaultCountry, BR.country) {
        onCountryChanged?.invoke(it)
    }

    @get:Bindable
    var phone: String? by bindable(null, BR.phone)

    val phoneValidator = PhoneField(ANY) { country }

    @get:Bindable
    var optinEmail: Boolean? by bindable(null, BR.optinEmail)

    @get:Bindable
    var optinSms: Boolean? by bindable(null, BR.optinSms)

    val optinSmsValidator = SmsOptinField({ country }, { phone })

    @get:Bindable
    var optinMail: Boolean? by bindable(true, BR.optinMail)

    @get:Bindable
    var optinShareDetails: Boolean? by bindable(false, BR.optinShareDetails)

    @get:Bindable
    var optinGroupement: Boolean? by bindable(null, BR.optinGroupement)

    @get:Bindable
    var loyaltyCardNumber: String? by bindable(null, BR.loyaltyCardNumber)

    @get:Bindable
    var optinEmailItm: Boolean? by bindable(null, BR.optinEmailItm)

    @get:Bindable
    var optinSmsItm: Boolean? by bindable(null, BR.optinSmsItm)

    @get:Bindable
    var optinEmailPartner: Boolean? by bindable(null, BR.optinEmailPartner)

    @get:Bindable
    var optinSmsPartner: Boolean? by bindable(null, BR.optinSmsPartner)

    /**
     * If checked then optout -> false otherwise it's true (in reverse)
     * So default value should be true
     */
    @get:Bindable
    var optoutCommunications: Boolean? by bindable(null, BR.optoutCommunications)
}