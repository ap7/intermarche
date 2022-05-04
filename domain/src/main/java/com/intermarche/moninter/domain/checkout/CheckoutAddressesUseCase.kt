package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.toUserAddressTemplate
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import io.reactivex.Single
import kotlinx.coroutines.rx2.await

class CheckoutAddressesUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val userAddressesRepository: UserAddressesRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository,
) {

    private val data get() = checkoutInfosRepository.checkoutData

    // Local var to minimize loading duration.
    var pickedShippingAddress: UserAddress? = null
    val isItmOnly = data.isItmOnly

    fun isShippingMode(): Boolean {
        // panier itm en mode livraison ou au moins un des packages mkp en mode livraison.
        return data.chosenAccessMode == Store.AccessMode.SHIPPING ||
            isMkpShippingMode()
    }

    private fun isMkpShippingMode() = data.pickedPackages.values.any { packages ->
        packages.any {
            it.pickedShippingType?.let { shippingType -> shippingType.type != ShippingTypeEnum.RETPDV }
                ?: false
        }
    }

    fun isDriveMode(): Boolean {
        return data.chosenAccessMode != null && data.chosenAccessMode != Store.AccessMode.SHIPPING ||
            data.pickedPackages.values.any { packages ->
                packages.any { it.pickedShippingType?.type == ShippingTypeEnum.RETPDV }
            }
    }

    fun isEditAddressRestrictedToStore(): Boolean {
        return data.chosenAccessMode == Store.AccessMode.SHIPPING
    }

    fun getStore(): Store? {
        return userLocalStoreRepository.getLocalStore()
    }

    sealed class CandidateShippingAddress {
        data class ActiveAddress(val userAddress: UserAddress) : CandidateShippingAddress()
        data class OtherShippingAddress(val activeAddress: UserAddress?) : CandidateShippingAddress()
        data class BillingAddress(val billingAddress: UserAddress) : CandidateShippingAddress()
        object None : CandidateShippingAddress()
    }

    @Suppress("ReturnCount")
    suspend fun getCandidatesShippingAddresses(): Result<CandidateShippingAddress> {
        val storeId = getStore()?.id ?: return Result.failure(
            IllegalStateException("A store id should be set at that point")
        )

        val shippingAddresses: List<UserAddress> = kotlin.runCatching {
            userAddressesRepository.getUserAddresses().await().shippingAddresses
        }.getOrElse { return Result.failure(it) }

        if (data.getMethod(Store.AccessMode.SHIPPING)
            ?.serviceStatus == DeliveryMethod.ServiceStatus.ACTIVE
        ) {
            shippingAddresses.find { it.isMainAddress }?.let {
                return Result.success(CandidateShippingAddress.ActiveAddress(it))
            }
        }

        val addresses = mutableListOf<UserAddress>()
        addresses.addAll(shippingAddresses)

        val billingAddress = kotlin.runCatching { getBillingAddress()!!.toUserAddressTemplate() }
            .getOrElse { return Result.failure(it) }
        addresses.add(billingAddress)

        val cities = userAddressesRepository.getShippedCities(storeId, addresses)
            .getOrElse { return Result.failure(it) }

        val isInCities = { userAddress: UserAddress ->
            cities.any { city ->
                userAddress.addressInfo.zipCode == city.postalCode &&
                    city.city.equals(userAddress.addressInfo.cityName, ignoreCase = true)
            }
        }

        val activeAddress = shippingAddresses.find { it.isMainAddress && isInCities(it) }
        if (activeAddress != null) {
            return Result.success(CandidateShippingAddress.ActiveAddress(activeAddress))
        }

        if (shippingAddresses.any { isInCities(it) }) {
            return Result.success(
                CandidateShippingAddress.OtherShippingAddress(shippingAddresses.find { it.isMainAddress })
            )
        }

        if (isInCities(billingAddress)) {
            return Result.success(CandidateShippingAddress.BillingAddress(billingAddress))
        }
        return Result.success(CandidateShippingAddress.None)
    }

    fun loadShippingAddress(): Single<UserAddress> {
        return if (pickedShippingAddress != null) {
            Single.just(pickedShippingAddress)
        } else {
            userAddressesRepository.getUserAddresses().map {
                if (it.shippingAddresses.isEmpty()) {
                    throw EmptyAddressesException()
                } else {
                    val address = it.shippingAddresses[0]
                    pickedShippingAddress = address
                    address
                }
            }
        }
    }

    fun getBillingAddress(): BillingAddress? {
        return userAddressesRepository.getBillingAddress()
    }

    /**
     * Return the triple billingAddress, shippingAddress, pickupAddress.
     * shippingAddress or pickupAddress can be null if they should not be displayed.
     */
    fun getCheckoutAddresses(): Single<Triple<BillingAddress, UserAddress?, Store?>> {
        val billingAddress = getBillingAddress() ?: return Single.error(EmptyAddressesException())

        val storeAddress = if (isDriveMode()) getStore() else null

        return if (isShippingMode()) {
            loadShippingAddress().map { Triple(billingAddress, it, storeAddress) }
        } else {
            Single.just(Triple(billingAddress, null as UserAddress?, storeAddress))
        }
    }

    class EmptyAddressesException : Exception()
}
