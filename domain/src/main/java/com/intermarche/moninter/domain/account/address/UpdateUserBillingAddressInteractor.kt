package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import io.reactivex.Completable

/**
 * Update user's billing address (remotely and locally)
 */
class UpdateUserBillingAddressInteractor(
    private val onlinePreferences: OnlinePreferences,
    private val accountService: AccountService
) {

    fun forceUpdateAddress(
        mainAddress: String,
        building: String?,
        cityName: String,
        country: Country,
        floor: Floor?,
        postCode: String,
        postBox: String?
    ): Completable {

        val accountId = onlinePreferences.getAuthProfile()?.accountId
            ?: return Completable.error(IllegalStateException("Should have an accountId at that point !"))

        val request = AccountRequestBuilder.createAccountRequest {
            this.address = mainAddress
            this.building = building.orEmpty()
            this.city = cityName
            this.country = country
            this.postCode = postCode
            this.sublocality = postBox.orEmpty()
            this.floor = floor
        }

        return accountService.updateAccount(accountId, request)
    }
}
