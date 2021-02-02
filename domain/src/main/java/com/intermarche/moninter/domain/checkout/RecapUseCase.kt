package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class RecapUseCase(private val checkoutInfosRepository: CheckoutInfosRepository,
                   val userAddressesRepository: UserAddressesRepository,
                   private val userLocalStoreRepository: UserLocalStoreRepository,
                   private val userProfile: UserProfile) {


    var pickedShippingAddress: UserAddress? = null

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

    fun loadShippingAddress(): Single<UserAddress?> {
        return if (pickedShippingAddress != null) {
            Single.just(pickedShippingAddress)
        } else {
            userAddressesRepository.getShippableAddressesForCurrentStore()
                    .subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
                    .flatMap {
                        if (it.isNotEmpty()) {
                            pickedShippingAddress = it[0].userAddress
                            Single.just(pickedShippingAddress)
                        } else {
                            Single.error(EmptyAddressesException())
                        }
                    }
        }
    }

    fun getBillingAddress(): BillingAddress? {
        return userAddressesRepository.getBillingAddress()
    }

    fun getStore(): Store? {
        return userLocalStoreRepository.getLocalStore()
    }

    class EmptyAddressesException : Exception()
}