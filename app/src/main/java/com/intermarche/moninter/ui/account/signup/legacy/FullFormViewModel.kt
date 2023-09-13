package com.intermarche.moninter.ui.account.signup.legacy

import androidx.annotation.UiThread
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.isPtFlavor
import kotlinx.coroutines.CoroutineDispatcher

abstract class FullFormViewModel(
    val form: FullFormModel,
    val backgroundDispatcher: CoroutineDispatcher,
) : ViewModel() {

    abstract val isCreation: Boolean

    fun setupForm() {
        form.setupForm()
    }

    interface Listener {
        fun onMissingMandatoryInfoError()
        fun onCountryChanged(country: Account.Country)
    }

    private val onChangeCountry: (Account.Country?) -> Unit = { country ->
        country?.let {
            listener?.onCountryChanged(it)
        }
    }

    init {
        form.onCountryChanged = onChangeCountry
    }

    var listener: Listener? = null

    val isLoading = ObservableBoolean()

    @UiThread
    private fun isFormValid() = form.validator.validateForm() && isLoyaltySectionValid()

    abstract fun isLoyaltySectionValid(): Boolean
    open fun displayErrorFields() {
        listener?.onMissingMandatoryInfoError()
    }

    fun submitForm() {
        if (!isFormValid()) {
            displayErrorFields()
            return
        }
        onValidateFormCLick()
    }

    val liveLinkClick = MutableLiveData<String>()

    fun onPartnersLinkClicked() {
        liveLinkClick.value = getStringI18N(R.string.optin_account_creation_form_partners_link)
    }

    abstract fun onValidateFormCLick()

    protected fun prepareAccountRequest() = AccountRequestBuilder.createAccountRequest {
        loyaltyCardNumber = form.loyaltyCardNumber
        loyaltyStoreId = form.loyaltyStoreId
        storeId = form.storeId
        isPro = form.isPro
        gender = form.gender
        firstName = form.firstName
        lastName = form.lastName
        email = form.email
        password = form.password
        birthDate = form.birthDate
        if (form.companyId != null && form.companyName != null) {
            corporation {
                companyId = form.companyId!!
                companyName = form.companyName!!
            }
        }
        address = form.address
        sublocality = form.sublocality
        building = form.building
        postCode = form.postCode
        city = form.city
        country = form.country

        form.phone?.let {
            if (it.isMobilePhone(form.country)) {
                cellPhone = it
            } else {
                phone = it
            }
        }

        nif = if (isPtFlavor()) form.companyId ?: form.nif else null

        optins {
            emailPartner = form.optinEmailPartner ?: false
            smsPartner = form.optinSmsPartner ?: false
            emailItm = form.optinEmailItm
            smsItm = form.optinSmsItm
            if (FeatureFlippingConfig.isOptinPostalAddressEnabled()) {
                mail = form.optinMail
            }
        }
        optouts {
            // If checked then optout -> false otherwise it's true (in reverse)
            communication = form.optoutCommunications?.not() ?: true
        }
    }
}
