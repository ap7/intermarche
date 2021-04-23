package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING

class RecapUseCase(private val checkoutInfosRepository: CheckoutInfosRepository,
                   private val userProfile: UserProfile) {

    var deliveryInstructions: String?
        get() = checkoutInfosRepository.checkoutData.deliveryInstructions
        set(value) {
            checkoutInfosRepository.checkoutData.deliveryInstructions = value
        }

    var isDeliveryInstructionsOn: Boolean
        get() = checkoutInfosRepository.checkoutData.isDeliveryInstructionsOn
        set(value) {
            checkoutInfosRepository.checkoutData.isDeliveryInstructionsOn = value
        }

    var isDeliveryConfirmationOn: Boolean
        get() = checkoutInfosRepository.checkoutData.isDeliveryConfirmationOn
        set(value) {
            checkoutInfosRepository.checkoutData.isDeliveryConfirmationOn = value
        }

    var phoneNumber: String?
        get() {
            if (checkoutInfosRepository.checkoutData.phoneNumber == null) {
                checkoutInfosRepository.checkoutData.phoneNumber = userProfile.getAccount()?.cellPhone
            }
            return checkoutInfosRepository.checkoutData.phoneNumber
        }
        set(value) {
            checkoutInfosRepository.checkoutData.phoneNumber = value
        }

    val account = userProfile.getAccount()

    val isAddressRestrictedToCurrentStore: Boolean
        get() {
            return checkoutInfosRepository.checkoutData.getMethod()?.accessMode == SHIPPING
        }
}
