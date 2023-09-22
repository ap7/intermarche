package com.intermarche.moninter.ui.account.signup.legacy

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import com.intermarche.moninter.BR
import com.intermarche.moninter.core.analytics.INTERACTION_CONSENTEMENT_COMMUNICATION
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.CompanyNameField
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.Field.NineNumbersField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.ANY
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.shared.views.toOpt
import com.intermarche.moninter.utils.bindable
import org.threeten.bp.LocalDate

class FullFormModel(
    defaultCountryCode: String,
    val countries: List<Country>,
    val genders: List<Gender>,
    val validator: FormValidator = FormValidator(),
    val tagManager: TagManager,
) : BaseObservable() {

    fun getGendersLabels(): Array<String> {
        return genders.map { it.label }.toTypedArray()
    }

    fun getCountriesNames(): Array<String> {
        return countries.map { it.label }.toTypedArray()
    }

    val gendersLabelsObservable: ObservableField<Array<String>> = ObservableField(emptyArray())
    val countriesNameObservable: ObservableField<Array<String>> = ObservableField(emptyArray())

    val selectableGenders = genders.map { it to it.label }
    val selectableCountries = countries.map { it to it.label }
    val maxBirthDate = legalSubscriptionBirthDate
    val minBirthDate = minSubscriptionBirthDate

    val companyIdType: CompanyIdType = AppVariantConfig.companyIdType
    val nifVisible: ObservableBoolean = ObservableBoolean(AppVariantConfig.isNifVisible)

    val partnerOptinsVisibility: Boolean = AppVariantConfig.isOptinPartenerVisible
    val optinMailVisibility: ObservableBoolean =
        ObservableBoolean(FeatureFlippingConfig.isOptinPostalAddressEnabled())

    @Bindable
    var isPro: Boolean = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.isPro)
        }

    @get:Bindable
    var companyName: String? by bindable(null, BR.companyName)
    val companyValidator = CompanyNameField

    @get:Bindable
    var companyId: String? by bindable(null, BR.companyId)

    val nifValidator = Field.NifField { isPro }

    @get:Bindable
    var storeId: String? by bindable(null, BR.storeId)

    @get:Bindable
    var loyaltyStoreId: String? by bindable(null, BR.loyaltyStoreId)

    var gender: Gender? = null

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
    var address: String? by bindable(null, BR.address)

    val addressValidator = AddressField

    @get:Bindable
    var sublocality: String? by bindable(null, BR.sublocality)
    val subLocalityValidator = Field.SublocalityField

    @get:Bindable
    var building: String? by bindable(null, BR.building)
    val buildingValidator = Field.BuildingField

    @get:Bindable
    var postCode: String? by bindable(null, BR.postCode)

    val postCodeValidator = PostCodeField { country }

    @get:Bindable
    var city: String? by bindable(null, BR.city)

    val cityValidator = CityField

    var onCountryChanged: ((Country?) -> Unit)? = null
    val defaultCountry = countries.first { it.code == defaultCountryCode }

    @get:Bindable
    var countryBindable: String? by bindable(defaultCountry.label, BR.countryBindable) { c ->
        c?.let {
            if (it.isNotBlank()) {
                country = countries.first { c2 -> c2.label == it }
                onCountryChanged?.invoke(country)
                countriesNameObservable.set(getCountriesNames())
            }
        }
    }

    var country: Account.Country? = defaultCountry

    @get:Bindable
    var selectedGender: String? by bindable(null, BR.selectedGender) { s ->
        s?.let {
            gender = genders.firstOrNull { it.label == s }
        }
    }

    @get:Bindable
    var phone: String? by bindable(null, BR.phone)

    val phoneValidator = PhoneField(ANY) { country }

    @get:Bindable
    var nif: String? by bindable(null, BR.nif)

    @get:Bindable
    var optinEmail: Boolean? by bindable(null, BR.optinEmail)

    @get:Bindable
    var optinSms: Boolean? by bindable(null, BR.optinSms)

    val optinSmsValidator = SmsOptinField({ country }, { phone })
    val optinMailValidator = Field.MailOptinField

    @get:Bindable
    var optinMail: Boolean? by bindable(null, BR.optinMail)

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
    var optoutCommunications: Boolean? by bindable(null, BR.optoutCommunications) { check ->
        check?.toOpt()?.let {
            tagManager.tagEvent(INTERACTION_CONSENTEMENT_COMMUNICATION, it)
        }
    }

    fun setupForm() {
        gendersLabelsObservable.set(getGendersLabels())
        countriesNameObservable.set(getCountriesNames())
    }
}

enum class CompanyIdType(val field: Field<String>) {
    SIREN(NineNumbersField), NIF(Field.NifField { true })
}
