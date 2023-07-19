package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.rx2.await

class EditShippingAddressUseCase(
    private val geolocationRepository: GeolocationRepository,
    private val userAddressesRepository: UserAddressesRepository,
    private val onlinePreferences: OnlinePreferences
) {
    companion object {
        private const val DEBOUNCE_DELAY = 300L
        private const val MIN_SUGGESTION_LENGTH = 3
    }
    val country = defaultCountry

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    suspend fun autoCompleteAddressFlow(
        input: Flow<String>,
        debounceDelay: Long = DEBOUNCE_DELAY
    ): Pair<Flow<List<AddressAutoComplete>>, Flow<Boolean>> {
        val isLoading = MutableStateFlow(false)
        val suggestions = input.map { search ->
            isLoading.value = true
            search
        }.debounce(debounceDelay).mapLatest { search ->
            val res = if (search.length < MIN_SUGGESTION_LENGTH) emptyList()
            else addressAutoComplete(search).getOrDefault(emptyList())

            isLoading.value = false
            res
        }

        return suggestions to isLoading
    }

    suspend fun addressAutoComplete(search: String): Result<List<AddressAutoComplete>> {
        return geolocationRepository.addressAutoComplete(search, defaultCountry)
    }

    fun expandStreetNumbers(suggestion: AddressAutoComplete): List<AddressAutoComplete> {
        return suggestion.streetNumberList.map { streetNumber ->
            suggestion.copy(
                streetNumber = streetNumber,
                streetNumberList = listOf(streetNumber)
            )
        }
    }

    suspend fun enrichWithSupplements(
        addressAutoComplete: AddressAutoComplete
    ): AddressAutoComplete? {
        return geolocationRepository.addressSupplements(
            addressAutoComplete, SupplementScope.ACCOUNT
        ).getOrNull()?.let { addressSupplement ->
            addressAutoComplete.copy(
                latitude = addressSupplement.latitude ?: addressAutoComplete.latitude,
                longitude = addressSupplement.longitude ?: addressAutoComplete.longitude,
                checksum = addressSupplement.checksum,
                supplements = addressSupplement.supplements
            )
        }
    }

    suspend fun citiesForZipCode(zipCode: String): List<String> {
        return runSuspendCatching {
            userAddressesRepository.getCityNamesForZipcode(zipCode).await()
        }.getOrDefault(emptyList())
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
                checksum = if (address.checksum.isNotBlank()) address.checksum else null,
                ignoreValidation = address.isFreeEntry.takeIf { it },
                latitude = address.latitude,
                longitude = address.longitude
            ),
            userInfo = userInfo,
            isMainAddress = isMainAddress
        )
        return runSuspendCatching {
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

        return runSuspendCatching {
            userAddressesRepository.upsertAddress(userAddress).await()
            userAddress
        }
    }

    suspend fun deleteAddress(
        id: Int
    ): Result<Unit> {
        return runSuspendCatching {
            onlinePreferences.getAuthProfile()?.let { authProfile ->
                userAddressesRepository.deleteShippingAddress(authProfile.accountId, id)
            }
        }
    }
}
