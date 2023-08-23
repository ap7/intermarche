package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Update user's shipping address
 */
class UpsertShippingAddressInteractor(
    private val userAddressesRepository: UserAddressesRepository,
    private val onlinePreferences: OnlinePreferences,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    /**
     * Insert or update a user address
     */
    suspend fun execute(
        id: Int?,
        label: String,
        isMainAddress: Boolean,
        addressInfo: UserAddressInfo,
    ): Result<Unit> = withContext(backgroundDispatcher) {
        val userInfo = onlinePreferences.getAccount()?.toUserInfo()
            ?: return@withContext Result.failure(
                IllegalStateException(
                    "Missing account data that should be present at that point !",
                ),
            )
        userAddressesRepository.upsertAddress(
            UserAddress(
                id = id ?: UserAddress.ID_ADDRESS_IN_CREATION,
                label = label,
                addressInfo = addressInfo,
                userInfo = userInfo,
                isMainAddress = isMainAddress,
            ),
        )
    }
}

@Suppress("ReturnCount")
fun Account.toUserInfo(): UserInfo? {
    return UserInfo(
        firstName = firstName ?: return null,
        lastName = lastName ?: return null,
        mobilePhoneNumber = cellPhone,
        homePhoneNumber = phone,
    )
}
