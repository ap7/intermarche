package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.address.toUserAddressTemplate
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.store.City
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import io.reactivex.Single
import kotlinx.coroutines.rx2.await

@Suppress("TooManyFunctions")
class CheckoutAddressesUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val userAddressesRepository: UserAddressesRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository,
) {

    private val data get() = checkoutInfosRepository.checkoutData

    // Local var to minimize loading duration.
    var pickedShippingAddress: UserAddress? = null

    private var otherShippingAddress: CandidateShippingAddress.OtherShippingAddress? = null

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
        data class OtherShippingAddress(
            val activeAddress: UserAddress?,
            val shippingAddressesToDeliverable: List<Pair<UserAddress, Boolean>>
        ) : CandidateShippingAddress()
        data class BillingAddress(val billingAddress: UserAddress) : CandidateShippingAddress()
        object None : CandidateShippingAddress()
    }

    @Suppress("ReturnCount")
    suspend fun fetchCandidatesShippingAddresses(): Result<CandidateShippingAddress> {
        otherShippingAddress = null

        val storeId = getStore()?.id ?: return Result.failure(
            IllegalStateException("A store id should be set at that point")
        )

        val shippingAddresses: List<UserAddress> = kotlin.runCatching {
            userAddressesRepository.getUserAddresses(fromCheckout = true).await().shippingAddresses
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

        return Result.success(
            when {
                shippingAddresses.any { isInCities(it, cities) } ->
                    buildOtherShippingAddress(shippingAddresses, cities)

                shippingAddresses.isEmpty() && isInCities(billingAddress, cities) ->
                    CandidateShippingAddress.BillingAddress(billingAddress)
                else -> CandidateShippingAddress.None
            }
        )
    }

    private fun isInCities(userAddress: UserAddress, cities: List<City>): Boolean {
        return cities.any { city ->
            userAddress.addressInfo.zipCode == city.postalCode &&
                city.city.equals(userAddress.addressInfo.cityName, ignoreCase = true)
        }
    }

    private fun buildOtherShippingAddress(
        shippingAddresses: List<UserAddress>,
        cities: List<City>
    ): CandidateShippingAddress.OtherShippingAddress {
        val addresses = CandidateShippingAddress.OtherShippingAddress(
            shippingAddresses.find { it.isMainAddress },
            shippingAddresses.map { it to isInCities(it, cities) }
        )

        otherShippingAddress = addresses
        return addresses
    }

    suspend fun getOtherShippingAddress(): Result<CandidateShippingAddress.OtherShippingAddress> {
        return otherShippingAddress?.let { Result.success(it) } ?: fetchOtherShippingAddress()
    }

    @Suppress("ReturnCount")
    private suspend fun fetchOtherShippingAddress(): Result<CandidateShippingAddress.OtherShippingAddress> {
        val storeId = getStore()?.id ?: return Result.failure(
            IllegalStateException("A store id should be set at that point")
        )

        val shippingAddresses: List<UserAddress> = kotlin.runCatching {
            userAddressesRepository.getUserAddresses(fromCheckout = true).await().shippingAddresses
        }.getOrElse { return Result.failure(it) }

        val cities = userAddressesRepository.getShippedCities(storeId, shippingAddresses)
            .getOrElse { return Result.failure(it) }

        return Result.success(buildOtherShippingAddress(shippingAddresses, cities))
    }

    fun loadShippingAddress(): Single<UserAddress> {
        return if (pickedShippingAddress != null) {
            Single.just(pickedShippingAddress)
        } else {
            userAddressesRepository.getUserAddresses(fromCheckout = true).map {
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
