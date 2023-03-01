package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import io.reactivex.Completable
import io.reactivex.Single

/**
 * Update user's shipping address
 */
class UpsertShippingAddressInteractor(
    private val userAddressesRepository: UserAddressesRepository,
    private val onlinePreferences: OnlinePreferences
) {

    /**
     * Insert or update a user address
     */
    fun execute(
        id: Int?,
        label: String,
        isMainAddress: Boolean,
        addressInfo: UserAddressInfo
    ): Completable {
        val userInfo = onlinePreferences.getAccount()?.toUserInfo()
            ?: return Completable.error(IllegalStateException("Missing account data that should be present at that point !"))

        return userAddressesRepository.upsertAddress(
            UserAddress(
                id = id ?: UserAddress.ID_ADDRESS_IN_CREATION,
                label = label,
                addressInfo = addressInfo,
                userInfo = userInfo,
                isMainAddress = isMainAddress
            )
        )
    }

    /**
     * delete a user address
     */
    @Suppress("UnusedPrivateMember")
    fun deleteAddress(
        id: Int?,
        label: String,
        isMainAddress: Boolean,
        addressInfo: UserAddressInfo
    ): Completable {
        return Single.fromCallable {
            onlinePreferences.getAuthProfile() ?: throw IllegalStateException(
                "Missing account data that should be present at that point !"
            )
        }.flatMapCompletable { authProfile ->
            userAddressesRepository.deleteShippingAddress(
                authProfile.accountId,
                id ?: UserAddress.ID_ADDRESS_IN_CREATION
            )
        }
    }
}

@Suppress("ReturnCount")
fun Account.toUserInfo(): UserInfo? {
    return UserInfo(
        firstName = firstName ?: return null,
        lastName = lastName ?: return null,
        mobilePhoneNumber = cellPhone,
        homePhoneNumber = phone
    )
}
