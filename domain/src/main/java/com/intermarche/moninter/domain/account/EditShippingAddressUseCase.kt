package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.rx2.await

class EditShippingAddressUseCase(
    private val geolocationRepository: GeolocationRepository,
    private val userAddressesRepository: UserAddressesRepository,
    private val onlinePreferences: OnlinePreferences
) {
    companion object {
        private const val DEBOUNCE_DELAY = 300L
    }
    val country = defaultCountry

    @OptIn(FlowPreview::class)
    suspend fun autoCompleteAddressFlow(
        input: Flow<String>,
        debounceDelay: Long = DEBOUNCE_DELAY
    ): Pair<Flow<List<AddressAutoComplete>>, Flow<Boolean>> {
        var lastLoadingValue = ""
        val isLoading = MutableStateFlow(false)
        val suggestions = input.map {
            lastLoadingValue = it
            isLoading.value = true
            it
        }.debounce(debounceDelay).map {
            val res = addressAutoComplete(it).getOrDefault(emptyList())
            if (it == lastLoadingValue) isLoading.value = false
            res
        }

        return suggestions to isLoading
    }

    suspend fun addressAutoComplete(search: String): Result<List<AddressAutoComplete>> {
        return geolocationRepository.addressAutoComplete(search, defaultCountry)
    }

    suspend fun addressSupplements(addressAutoComplete: AddressAutoComplete): List<String> {
        return geolocationRepository.addressSupplements(addressAutoComplete).getOrDefault(emptyList())
    }

    suspend fun saveAddress(
        id: Int?,
        label: String,
        address: AddressAutoComplete,
        supplement: String?,
        isFlat: Boolean = false,
        hasElevator: Boolean = false,
        floor: Floor?,
        digiCode: String? = null,
        adviceForDeliveryMan: String? = null,
        isMainAddress: Boolean,
    ): Result<Unit> {
        val userInfo = onlinePreferences.getAccount()?.toUserInfo() ?: return Result.failure(
            IllegalStateException("Missing account data that should be present at that point !")
        )

        val userAddress = UserAddress(
            id = id ?: UserAddress.ID_ADDRESS_IN_CREATION,
            label = label,
            addressInfo = UserAddressInfo(
                floor = floor,
                mainAddress = address.line3,
                postBox = supplement,
                cityName = address.city,
                zipCode = address.postalCode,
                country = country,
                isFlat = isFlat,
                hasElevator = hasElevator,
                digiCode = digiCode,
                adviceForDeliveryMan = adviceForDeliveryMan,
                checksum = if (address.checksum.isNotBlank()) address.checksum else null
            ),
            userInfo = userInfo,
            isMainAddress = isMainAddress
        )
        return kotlin.runCatching {
            userAddressesRepository.upsertAddress(userAddress).await()
        }
    }

    suspend fun rectifyAddress(
        invalidAddress: UserAddress,
        validAddress: AddressAutoComplete,
        supplement: String?
    ): Result<UserAddress> {
        val userAddress = invalidAddress.copy(
            addressInfo = invalidAddress.addressInfo.copy(
                mainAddress = validAddress.line3,
                postBox = supplement,
                cityName = validAddress.city,
                zipCode = validAddress.postalCode,
                checksum = validAddress.checksum
            )
        )

        return kotlin.runCatching {
            userAddressesRepository.upsertAddress(userAddress).await()
            userAddress
        }
    }

    suspend fun deleteAddress(
        id: Int
    ): Result<Unit> {
        return kotlin.runCatching {
            onlinePreferences.getAuthProfile()?.let { authProfile ->
                userAddressesRepository.deleteShippingAddress(authProfile.accountId, id).await()
            }
        }
    }
}
