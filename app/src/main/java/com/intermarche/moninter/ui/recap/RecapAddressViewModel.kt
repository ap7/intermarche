package com.intermarche.moninter.ui.recap

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.RETPDV
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase.EmptyAddressesException
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import io.reactivex.rxkotlin.plusAssign

class RecapAddressViewModel(
        totalCommandUseCase: TotalCommandUseCase,
        private val deliveryUseCase: ChooseDeliveryUseCase,
        private val recapUseCase: RecapUseCase
) : RecapBaseViewModel(totalCommandUseCase) {

    val phoneNumber = ObservableString(recapUseCase.phoneNumber ?: "")

    val phoneField = PhoneField(MOBILE) { Country(Country.FRANCE_CODE, "") }

    val addressError = ObservableBoolean(false)
    val addressEmpty = ObservableBoolean(false)


    //Billing address data
    val billingAddressLabel = ObservableString("")

    //store address data
    val storeAddressTitle = ObservableString("")
    val storeAddressLabel = ObservableString("")


    //Shipping address data
    val deliveryAddress = ObservableField<UserAddress>(recapUseCase.pickedShippingAddress)
    val isAddressLoading = ObservableBoolean(false)

    //Tracking delivery data
    val deliveryInstructions = ObservableString(recapUseCase.deliveryInstructions ?: "")
    val isDeliveryInstructionsOn = ObservableBoolean(recapUseCase.isDeliveryInstructionsOn)
    val isPrepareConfirmationOn = ObservableBoolean(recapUseCase.isDeliveryConfirmationOn)

    init {
        initAddresses()
    }

    fun initAddresses() {
        resetFlags()
        initBillingData()
        if (selectionHasShippingMode()) {
            initShippingData()
        }

        if (selectionHasDriveMode()) {
            initPdvAddress()
        }
    }

    private fun initShippingData() {
        disposable += recapUseCase.loadShippingAddress()
                .doOnSubscribe {
                    flagsAddressLoading()
                }
                .subscribe({
                               deliveryAddress.set(it)
                               flagsAddressValid()
                           }, {
                               if (it is EmptyAddressesException) {
                                   flagsAddressEmpty()
                               } else {
                                   flagsAddressError()
                               }
                           })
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

    fun selectionHasShippingMode(): Boolean {
        //panier itm en mode livraison ou au moins un des packages mkp en mode livraison.
        return deliveryUseCase.getSelectedMethod()?.accessMode == SHIPPING ||
                deliveryUseCase.getPickedPackages().values.any { packages ->
                    packages.any { it.pickedShippingType?.let { it.type != RETPDV } ?: false }
                }
    }

    fun selectionHasDriveMode(): Boolean {
        return deliveryUseCase.getSelectedMethod()?.accessMode?.let { it != SHIPPING } ?: false ||
                deliveryUseCase.getPickedPackages().values.any { packages ->
                    packages.any { it.pickedShippingType?.let { it.type == RETPDV } ?: false }
                }
    }

    private fun initBillingData() {
        recapUseCase.getBillingAddress()?.let { billingAddress ->
            billingAddressLabel.set(
                    billingAddress.address + "\n" +
                            billingAddress.zipCode + " " +
                            billingAddress.city
            )
        }
    }

    private fun initPdvAddress() {
        recapUseCase.getStore()?.let { store ->
            storeAddressTitle.set(store.modelLabel + " " + store.address.townLabel)
            storeAddressLabel.set(
                    (store.address.address?.let { it + "\n" } ?: "") +
                            (store.address.additionalAddress?.let { it + "\n" } ?: "") +
                            (store.address.postCode ?: "") + " " + (store.address.townLabel ?: ""))
        }
    }

    fun onEditShippingAddress() {
        actionEditShippingAddress.value = deliveryAddress.get()
    }

    fun onEditBillingAddress() {
        actionEditBillingAddress.value = recapUseCase.getBillingAddress()
    }


    override fun saveRecap() {
        recapUseCase.pickedShippingAddress = deliveryAddress.get()
        recapUseCase.deliveryInstructions = deliveryInstructions.get()
        recapUseCase.isDeliveryInstructionsOn = isDeliveryInstructionsOn.get()
        recapUseCase.isDeliveryConfirmationOn = isPrepareConfirmationOn.get()
        recapUseCase.phoneNumber = phoneNumber.get()
    }

}

class RecapAddressViewModelFactory(
        private val totalCommandUseCase: TotalCommandUseCase,
        private val deliveryUseCase: ChooseDeliveryUseCase,
        private val recapUseCase: RecapUseCase) {
    fun supply(): RecapAddressViewModel {
        return RecapAddressViewModel(totalCommandUseCase,
                                     deliveryUseCase, recapUseCase)
    }
}
