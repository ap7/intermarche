package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext

/**
 * Update user's billing address (remotely and locally)
 */
class UpdateUserBillingAddressInteractor(
    private val onlinePreferences: OnlinePreferences,
    private val userAddressesRepository: UserAddressesRepository,
    private val accountService: AccountService,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    suspend fun execute(
        id: Int,
        mainAddress: String,
        building: String?,
        cityName: String,
        country: Country,
        postCode: String,
        postBox: String?,
    ): Result<Unit> = withContext(backgroundDispatcher) {
        val billingAddress = BillingAddress(
            id = id,
            address = mainAddress,
            building = building.orEmpty(),
            city = cityName,
            country = country,
            zipCode = postCode,
            sublocality = postBox.orEmpty(),
            floor = null,
        )

        userAddressesRepository.updateBillingAddress(billingAddress)
            .map {
                onlinePreferences.getAuthProfile()?.accountId?.let {
                    accountService.fetchAccount(it).await()
                }
                Unit
            }
    }
}
