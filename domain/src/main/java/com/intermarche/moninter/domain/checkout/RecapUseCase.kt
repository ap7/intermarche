package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.UserProfile

class RecapUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val userProfile: UserProfile,
) {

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
                checkoutInfosRepository.checkoutData.phoneNumber =
                    userProfile.getAccount()?.cellPhone?.replace(" ", "")
            }
            return checkoutInfosRepository.checkoutData.phoneNumber
        }
        set(value) {
            checkoutInfosRepository.checkoutData.phoneNumber = value
        }

    val account = userProfile.getAccount()

    val chosenDeliveryProviderId: String?
        get() = checkoutInfosRepository.checkoutData.chosenDeliveryProviderId

    fun getMkpSellerNames(): List<String> {
        return checkoutInfosRepository.checkoutData.pickedPackages.keys
            .mapNotNull { it.name }
    }

    fun getMkpDeliverOptions(): List<String> {
        return checkoutInfosRepository.checkoutData.pickedPackages.values
            .map { packages -> packages.mapNotNull { it.pickedShippingType?.name } }
            .flatten()
    }
}
