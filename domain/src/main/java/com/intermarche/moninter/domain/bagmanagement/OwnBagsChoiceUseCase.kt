package com.intermarche.moninter.domain.bagmanagement

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.store.Store

class OwnBagsChoiceUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val localPreferences: LocalPreferences,
) {
    private val accessModesWithBagManagement = setOf(Store.AccessMode.DRIVE)

    fun applySavedUserChoice(accessMode: Store.AccessMode) {
        val checkoutData = checkoutInfosRepository.checkoutData
        if (accessMode in accessModesWithBagManagement &&
            checkoutData.getMethod(accessMode)?.isMovingForThePlanet == true &&
            localPreferences.isUseOwnBagsChoiceSaved()
        ) {
            setUseOwnBags(localPreferences.isUseOwnBags(), false)
        } else {
            resetUseOwnBags()
        }
    }

    fun setUseOwnBags(userBags: Boolean, persist: Boolean = true) {
        if (persist) {
            localPreferences.setUseOwnBags(userBags)
        }
        val data = checkoutInfosRepository.checkoutData
        if (data.needBag != !userBags) {
            data.needBag = !userBags
            checkoutInfosRepository.updateData(data)
        }
    }

    private fun resetUseOwnBags() {
        val data = checkoutInfosRepository.checkoutData
        if (data.needBag != null) {
            data.needBag = null
            checkoutInfosRepository.updateData(data)
        }
    }

    fun getSavedUserChoice(): Boolean? {
        return if (localPreferences.isUseOwnBagsChoiceSaved()) {
            localPreferences.isUseOwnBags()
        } else {
            null
        }
    }

    fun getUserChoice(): Boolean? = checkoutInfosRepository.checkoutData.needBag

    fun userHasToChoose(): Boolean {
        val chosenDeliveryMethod = checkoutInfosRepository.checkoutData.getMethod()
        return chosenDeliveryMethod != null &&
            chosenDeliveryMethod.accessMode in accessModesWithBagManagement &&
            chosenDeliveryMethod.isMovingForThePlanet &&
            checkoutInfosRepository.checkoutData.needBag == null
    }

    fun userCanChangeChoice(accessMode: Store.AccessMode): Boolean {
        if (accessMode !in accessModesWithBagManagement) return false

        val deliveryMethod = checkoutInfosRepository.checkoutData.getMethod(accessMode)
        return deliveryMethod != null &&
            deliveryMethod.isMovingForThePlanet &&
            localPreferences.isUseOwnBagsChoiceSaved()
    }
}
