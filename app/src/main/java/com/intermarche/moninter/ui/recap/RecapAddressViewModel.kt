package com.intermarche.moninter.ui.recap

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.checkout.recap.toFormattedAddress
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import io.reactivex.rxkotlin.plusAssign

class RecapAddressViewModel(
        totalCommandUseCase: TotalCommandUseCase,
        private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
        private val recapUseCase: RecapUseCase
) : RecapBaseViewModel(totalCommandUseCase) {

    val phoneNumber = ObservableString(recapUseCase.phoneNumber ?: "")

    val phoneField = PhoneField(MOBILE) { Country(Country.FRANCE_CODE, "") }

    val addressError = ObservableBoolean(false)
    val addressEmpty = ObservableBoolean(false)


    //Billing address data
    val billingAddressLabel = ObservableString("")

    //store address data
    val storeAddressLabel = ObservableString("")


    //Shipping address data
    val shippingAddressLabel = ObservableString("")
    val isAddressLoading = ObservableBoolean(false)

    //Tracking delivery data
    val deliveryInstructions = ObservableString(recapUseCase.deliveryInstructions ?: "")
    val isDeliveryInstructionsOn = ObservableBoolean(recapUseCase.isDeliveryInstructionsOn)
    val isPrepareConfirmationOn = ObservableBoolean(getDefaultPrepareOptinValue())

    private fun getDefaultPrepareOptinValue(): Boolean {
        return if (!recapUseCase.phoneNumber.isNullOrBlank()) {
            recapUseCase.isDeliveryConfirmationOn = true
            true
        } else {
            false
        }
    }

    init {
        initAddresses()
    }

    fun initAddresses(reset: Boolean = false) {
        if (reset) {
            checkoutAddressesUseCase.pickedShippingAddress = null
        }
        resetFlags()
        updateBillingData()
        if (selectionHasShippingMode()) {
            initShippingData()
        }

        if (selectionHasDriveMode()) {
            initPdvAddress()
        }
    }

    private fun initShippingData() {
        disposable += checkoutAddressesUseCase.loadShippingAddress()
                .doOnSubscribe {
                    flagsAddressLoading()
                }
                .subscribe({
                               setupShippingAddress(it)
                               flagsAddressValid()
                           }, {
                               if (it is CheckoutAddressesUseCase.EmptyAddressesException) {
                                   flagsAddressEmpty()
                               } else {
                                   flagsAddressError()
                               }
                           })
    }

    fun setupShippingAddress(userAddress: UserAddress) {
        checkoutAddressesUseCase.pickedShippingAddress = userAddress
        shippingAddressLabel.set(userAddress.toFormattedAddress())
    }

    private fun resetFlags() {
        addressError.set(false)
        addressEmpty.set(false)
        isValid.value = !selectionHasShippingMode()
        isLoading.value = false
        isAddressLoading.set(false)
    }

    private fun flagsAddressError() {
        addressError.set(true)
        addressEmpty.set(false)
        isValid.value = false
        isLoading.value = false
        isAddressLoading.set(false)
    }

    private fun flagsAddressEmpty() {
        addressError.set(false)
        addressEmpty.set(true)
        isValid.value = false
        isLoading.value = false
        isAddressLoading.set(false)
    }

    private fun flagsAddressLoading() {
        addressError.set(false)
        addressEmpty.set(false)
        isValid.value = false
        isLoading.value = false
        isAddressLoading.set(true)
    }

    private fun flagsAddressValid() {
        addressError.set(false)
        addressEmpty.set(false)
        isValid.value = true
        isLoading.value = false
        isAddressLoading.set(false)
    }

    fun selectionHasShippingMode(): Boolean = checkoutAddressesUseCase.isShippingMode()

    fun selectionHasDriveMode(): Boolean = checkoutAddressesUseCase.isDriveMode()

    fun updateBillingData() {
        checkoutAddressesUseCase.getBillingAddress()?.let { billingAddress ->
            billingAddressLabel.set(billingAddress.toFormattedAddress(recapUseCase.account?.firstName, recapUseCase.account?.lastName))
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
        return recapUseCase.isAddressRestrictedToCurrentStore
    }


    override fun saveRecap() {
        recapUseCase.deliveryInstructions = deliveryInstructions.get()
        recapUseCase.isDeliveryInstructionsOn = isDeliveryInstructionsOn.get()
        recapUseCase.isDeliveryConfirmationOn = isPrepareConfirmationOn.get()
        recapUseCase.phoneNumber = phoneNumber.get()
    }

}

class RecapAddressViewModelFactory(
        private val totalCommandUseCase: TotalCommandUseCase,
        private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
        private val recapUseCase: RecapUseCase) {
    fun supply(): RecapAddressViewModel {
        return RecapAddressViewModel(totalCommandUseCase,
                                     checkoutAddressesUseCase, recapUseCase)
    }
}
