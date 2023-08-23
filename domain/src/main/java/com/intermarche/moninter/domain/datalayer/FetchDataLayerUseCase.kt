package com.intermarche.moninter.domain.datalayer

import androidx.annotation.Keep
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthStateRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.tools.log.ExceptionReporter

class FetchDataLayerUseCase(
    private val dataLayerRepository: DataLayerRepository,
    private val exceptionReporter: ExceptionReporter,
    private val authStateRepository: AuthStateRepository,
) {
    suspend fun execute(store: Store, accountId: String?, account: Account?): DataLayer {
        return if (authStateRepository.isAuthorized() && accountId == null) {
            exceptionReporter.reportException(DataLayerFetchFail())
            getDefaultDataLayer(store, account, null)
        } else {
            dataLayerRepository.getDataLayer(
                store,
                account,
                accountId,
            ).getOrDefault(
                getDefaultDataLayer(store, account, accountId),
            )
        }
    }

    private fun getDefaultDataLayer(
        store: Store,
        account: Account?,
        accountId: String?,
    ): DataLayer {
        return DataLayer(
            storeName = store.fullStoreName,
            storeIdITM = store.id,
            storeItmRegion = store.geoIdentity?.region,
            storePostalcode = store.address.postCode,
            storeVocation = store.modelLabel,
            storeOrderServices = store.eCommerceServices.joinToString("::") { services -> services.accessMode.value },
            storeEcommerceStatus = if (store.eCommerceIsAvailable()) 1 else 0,
            storeCity = store.address.townLabel,
            userLogin = if (account != null) "1" else "0",
            userId = accountId,
            userCardHolder = if (account?.loyaltyCard != null) 1 else 0,
            userEmail = account?.email,
            userBirthdate = account?.birthDate,
            userFirstname = account?.firstName,
        )
    }
}

@Keep
class DataLayerFetchFail : Throwable("Auth state not null and account Id null")
