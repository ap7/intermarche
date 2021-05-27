package com.intermarche.moninter.domain.checkout

class SaveCheckoutDataUseCase(private val checkoutInfosRepository: CheckoutInfosRepository) {
    fun saveLastCheckoutData() {
        checkoutInfosRepository.storeData()
    }

    fun resetCheckoutData(checkoutData: CheckoutData) {
        checkoutInfosRepository.updateData(checkoutData)
    }

    fun clearLastCheckoutData() {
        checkoutInfosRepository.clearStoredData()
    }


}