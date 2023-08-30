package com.intermarche.moninter.ui.checkout.recap

import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.checkout.orderrecap.toFormattedAddress
import com.intermarche.moninter.ui.checkout.recap.RecapAddressRedirections.FinishLaunchStepOne
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecapAddressViewModel(
    totalCommandUseCase: TotalCommandUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val recapUseCase: RecapUseCase,
    private val tagManager: TagManager,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : RecapBaseViewModel(totalCommandUseCase, backgroundDispatcher) {
    val actionRedirection = LiveEvent<RecapAddressRedirections>()

    val phoneNumber = ObservableString(recapUseCase.phoneNumber ?: "")

    val phoneField = PhoneField(MOBILE) { Country(AppVariantConfig.defaultCountryCode, "") }
    val isPhoneRequired get() = isPrepareConfirmationOn.get() || !checkoutAddressesUseCase.isItmOnly
    val phoneNumberError = ObservableInt()

    val addressError = ObservableBoolean(false)
    val addressEmpty = ObservableBoolean(false)

    // Billing address data
    val billingAddressLabel = ObservableString("")

    // store address data
    val storeAddressLabel = ObservableString("")

    // Shipping address data
    val shippingAddressLabel = ObservableString("")
    val isAddressLoading = ObservableBoolean(false)

    // Tracking delivery data
    val deliveryInstructions = ObservableString(recapUseCase.deliveryInstructions ?: "")
    val isDeliveryInstructionsOn = ObservableBoolean(recapUseCase.isDeliveryInstructionsOn)
    val isPrepareConfirmationOn = ObservableBoolean(false)
    val isPrepareConfiramationVisibile: ObservableBoolean = ObservableBoolean(false)

    var shippingAddressValid = false
    var phoneValid = false
    private fun getDefaultPrepareOptinValue(): Boolean {
        return if (!recapUseCase.phoneNumber.isNullOrBlank()) {
            recapUseCase.isDeliveryConfirmationOn = true
            true
        } else {
            false
        }
    }

    init {
        checkPhoneField()
        viewModelScope.launch(backgroundDispatcher) {
            if (FeatureFlippingConfig.isGlobalSmsNotificationEnabled()) {
                isPrepareConfiramationVisibile.set(true)
                isPrepareConfirmationOn.set(getDefaultPrepareOptinValue())
            } else {
                isPrepareConfiramationVisibile.set(false)
                isPrepareConfirmationOn.set(false)
            }
        }
        isPrepareConfirmationOn.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                checkPhoneField()
            }
        })
        phoneNumber.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                checkPhoneField()
            }
        })
        initAddresses()
    }

    fun checkPhoneField() {
        if (isPhoneRequired) {
            val validationPhoneValue = phoneField.validate(phoneNumber.get(), true)
            phoneValid = validationPhoneValue.value
            phoneNumberError.set(validationPhoneValue.message)
        } else {
            phoneValid = true
            phoneNumberError.set(0)
        }
        updateNextValidation()
    }

    fun updateNextValidation() {
        setValid(shippingAddressValid && phoneValid)
    }

    fun initAddresses(reset: Boolean = false) {
        if (reset) {
            checkoutAddressesUseCase.pickedShippingAddress = null
        }
        resetFlags()
        updateBillingData()
        if (selectionHasShippingMode()) {
            initShippingData()
        } else {
            shippingAddressValid = true
            updateNextValidation()
        }

        if (selectionHasDriveMode()) {
            initPdvAddress()
        }
    }

    private fun initShippingData() {
        flagsAddressLoading()
        disposable += checkoutAddressesUseCase.loadShippingAddress()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                manageDeliveryInstructions(it)
                setupShippingAddress(it)
                shippingAddressValid = true
                flagsAddressValid()
                updateNextValidation()
            }, {
                shippingAddressValid = false
                if (it is CheckoutAddressesUseCase.EmptyAddressesException) {
                    flagsAddressEmpty()
                } else {
                    flagsAddressError()
                }
                updateNextValidation()
            })
    }

    fun manageDeliveryInstructions(userAddress: UserAddress) {
        val instructions = userAddress.addressInfo.adviceForDeliveryMan
        isDeliveryInstructionsOn.set(!instructions.isNullOrBlank() || !recapUseCase.deliveryInstructions.isNullOrBlank())
        deliveryInstructions.set(recapUseCase.deliveryInstructions ?: instructions ?: "")
    }

    fun setupShippingAddress(userAddress: UserAddress) {
        checkoutAddressesUseCase.pickedShippingAddress = userAddress
        shippingAddressLabel.set(userAddress.toFormattedAddress())
    }

    private fun resetFlags() {
        addressError.set(false)
        addressEmpty.set(false)
        setValid(!selectionHasShippingMode() && phoneValid)
        setLoading(false)
        isAddressLoading.set(false)
    }

    private fun flagsAddressError() {
        addressError.set(true)
        addressEmpty.set(false)
        setLoading(false)
        isAddressLoading.set(false)
    }

    private fun flagsAddressEmpty() {
        addressError.set(false)
        addressEmpty.set(true)
        setLoading(false)
        isAddressLoading.set(false)
    }

    private fun flagsAddressLoading() {
        addressError.set(false)
        addressEmpty.set(false)
        setLoading(false)
        isAddressLoading.set(true)
    }

    private fun flagsAddressValid() {
        addressError.set(false)
        addressEmpty.set(false)
        setLoading(false)
        isAddressLoading.set(false)
    }

    fun selectionHasShippingMode(): Boolean = checkoutAddressesUseCase.isShippingMode()

    fun selectionHasDriveMode(): Boolean = checkoutAddressesUseCase.isDriveMode()

    fun updateBillingData() {
        checkoutAddressesUseCase.getBillingAddress()?.let { billingAddress ->
            billingAddressLabel.set(
                billingAddress.toFormattedAddress(
                    recapUseCase.account?.firstName,
                    recapUseCase.account?.lastName,
                ),
            )
        }
    }

    private fun initPdvAddress() {
        checkoutAddressesUseCase.getStore()?.let { store ->
            storeAddressLabel.set(store.toFormattedAddress())
        }
    }

    fun onEditShippingAddress() {
        actionEditShippingAddress.pushEvent(checkoutAddressesUseCase.pickedShippingAddress)
    }

    fun onEditBillingAddress() {
        actionEditBillingAddress.pushEvent(checkoutAddressesUseCase.getBillingAddress())
    }

    fun isAddressRestrictedToCurrentStore(): Boolean {
        return checkoutAddressesUseCase.isEditAddressRestrictedToStore()
    }

    override fun saveRecap() {
        recapUseCase.deliveryInstructions = deliveryInstructions.get()
        recapUseCase.isDeliveryInstructionsOn = isDeliveryInstructionsOn.get()
        recapUseCase.isDeliveryConfirmationOn = isPrepareConfirmationOn.get()
        recapUseCase.phoneNumber = phoneNumber.get()
    }

    fun updateShippingAddress(requestUpdate: Boolean?, chosenAddress: UserAddress?) {
        if (isAddressRestrictedToCurrentStore()) {
            actionRedirection.pushEvent(FinishLaunchStepOne)
        } else if (requestUpdate == true) {
            initAddresses(true)
        } else {
            chosenAddress?.let {
                setupShippingAddress(it)
                manageDeliveryInstructions(it)
            }
        }
    }

    fun tagReadyForPayment() = viewModelScope.launch(backgroundDispatcher) {
        tagManager.tagReadyForPayment(
            isPrepareConfirmationOn = isPrepareConfirmationOn.get(),
            isDriveMode = checkoutAddressesUseCase.isDriveMode(),
            idDeliveryPartner = recapUseCase.chosenDeliveryProviderId,
            mkpSellerNames = recapUseCase.getMkpSellerNames(),
            mkpDeliveryOptions = recapUseCase.getMkpDeliverOptions(),
        )
    }
}

sealed class RecapAddressRedirections {
    object FinishLaunchStepOne : RecapAddressRedirections()
}

class RecapAddressViewModelFactory(
    private val totalCommandUseCase: TotalCommandUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val recapUseCase: RecapUseCase,
    private val tagManager: TagManager,
) {
    fun supply(): RecapAddressViewModel {
        return RecapAddressViewModel(
            totalCommandUseCase,
            checkoutAddressesUseCase,
            recapUseCase,
            tagManager,
        )
    }
}
