package com.intermarche.moninter.ui.recap

import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.CandidateUserAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.RETPDV
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class RecapAddressViewModel(
        totalCommandUseCase: TotalCommandUseCase,
        val checkoutViewModel: CheckoutViewModel,
        val userAddressesRepository: UserAddressesRepository
    ) : RecapBaseViewModel(totalCommandUseCase) {
    val phoneNumber: MutableLiveData<String> = MutableLiveData(checkoutViewModel.form.orderPhoneNumber
                                                                       ?: "")
    val phoneField = PhoneField(MOBILE) { Country(Country.FRANCE_CODE, "") }

    val addressError: MutableLiveData<Boolean> = MutableLiveData(false)
    val addressEmpty: MutableLiveData<Boolean> = MutableLiveData(false)


    //Billing address data
    val billingAddressTitle: MutableLiveData<String> = MutableLiveData("")
    val billingAddressName: MutableLiveData<String> = MutableLiveData("")
    val billingAddressCity: MutableLiveData<String> = MutableLiveData("")
    val billingAddressZipCode: MutableLiveData<String> = MutableLiveData("")


    //Shipping address data
    val deliveryAddress = MutableLiveData<UserAddress>(checkoutViewModel.pickedShippingAddress)
    val isAddressLoading = MutableLiveData<Boolean>(false)

    //Tracking delivery data
    val deliveryInstructions = MutableLiveData<String>(checkoutViewModel.shippingInstructions)
    val isDeliveryInstructionsOn = MutableLiveData<Boolean>(checkoutViewModel.shippingInstructionsSwitch)
    val isPrepareConfirmationOn = MutableLiveData<Boolean>(checkoutViewModel.prepareConfirmationSwitch)

    init {
        initAddresses()
    }

    fun initAddresses() {
        resetFlags()
        initBillingData()
        if (isShippingMode()) {
            initShippingData()
        }
    }

    private fun initShippingData() {
        if (checkoutViewModel.pickedShippingAddress != null) {
            deliveryAddress.value = checkoutViewModel.pickedShippingAddress
            flagsAddressValid()
        } else {
            disposable += userAddressesRepository.getShippableAddressesForCurrentStore()
                    .subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe {
                        flagsAddressLoading()
                    }
                    .subscribe({
                                   updateShippingAddress(it)
                               }, {
                                   Timber.e(it)
                                   flagsAddressError()
                               })
        }
    }

    private fun resetFlags() {
        addressError.value = false
        addressEmpty.value = false
        isValid.value = !isShippingMode()
        isLoading.value = false
        isAddressLoading.value = false
    }

    private fun flagsAddressError() {
        addressError.value = true
        addressEmpty.value = false
        isValid.value = false
        isLoading.value = false
        isAddressLoading.value = false
    }

    private fun flagsAddressEmpty() {
        addressError.value = false
        addressEmpty.value = true
        isValid.value = false
        isLoading.value = false
        isAddressLoading.value = false
    }

    private fun flagsAddressLoading() {
        addressError.value = false
        addressEmpty.value = false
        isValid.value = false
        isLoading.value = false
        isAddressLoading.value = true
    }

    private fun flagsAddressValid() {
        addressError.value = false
        addressEmpty.value = false
        isValid.value = true
        isLoading.value = false
        isAddressLoading.value = false
    }

    fun isShippingMode(): Boolean {
        //panier itm en mode livraison ou au moins un des packages mkp en mode livraison.
        return checkoutViewModel.form.pickedDeliveryMethod?.accessMode == SHIPPING ||
                checkoutViewModel.form.pickedPackages.values.any {packages ->
                    packages.any { it.pickedShippingType?.let { it.type != RETPDV} ?: false }
                }
    }

    private fun updateShippingAddress(it: List<CandidateUserAddress>) {
        if (it.isNotEmpty()) {
            deliveryAddress.value = it[0].userAddress
            checkoutViewModel.pickedShippingAddress = it[0].userAddress
            flagsAddressValid()
        } else {
            flagsAddressEmpty()
        }
    }

    private fun initBillingData() {
        val billingAddress = userAddressesRepository.getBillingAddress()
        billingAddressTitle.value = billingAddress?.building ?: ""
        billingAddressCity.value = billingAddress?.city ?: ""
        billingAddressName.value = billingAddress?.address ?: ""
        billingAddressZipCode.value = billingAddress?.zipCode ?: ""
    }

    fun onEditShippingAddress() {
        actionEditShippingAddress.value = deliveryAddress.value
    }

    fun onEditBillingAddress() {
        actionEditBillingAddress.value = userAddressesRepository.getBillingAddress()
    }


    override fun saveRecap() {
        checkoutViewModel.pickedShippingAddress = deliveryAddress.value
        checkoutViewModel.shippingInstructions = deliveryInstructions.value
        checkoutViewModel.shippingInstructionsSwitch = isDeliveryInstructionsOn.value ?: false
        checkoutViewModel.prepareConfirmationSwitch = isPrepareConfirmationOn.value ?: false
        checkoutViewModel.form.orderPhoneNumber = phoneNumber.value
    }

}

class RecapAddressViewModelFactory(
        private val totalCommandUseCase: TotalCommandUseCase,
        private val checkoutViewModel: CheckoutViewModel,
        private val userAddressesRepository: UserAddressesRepository) {
    fun supply(): RecapAddressViewModel {
        return RecapAddressViewModel(totalCommandUseCase,
                checkoutViewModel, userAddressesRepository)
    }
}
