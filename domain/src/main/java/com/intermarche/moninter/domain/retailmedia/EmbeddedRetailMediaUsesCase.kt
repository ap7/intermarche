package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.retailmedia.s2s.RetailMediaAdsRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.rx2.rxSingle

/**
 * RetailMedia uses case that use the new server to server.
 */
class EmbeddedRetailMediaUsesCase(
    val repository: RetailMediaAdsRepository,
    val storesManager: UserStoresManager,
    val coroutineScope: CoroutineScope = GlobalScope,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : RetailMediaUseCase {

    override suspend fun fetchAdsQuadriptiqueHome(
        retailMediaRequest: RetailMediaRequest,
        storeId: String,
    ): Quadriptique? = repository.fetchAdsQuadriptiqueHome(
        retailMediaRequest = retailMediaRequest,
        storeId = storeId,
    ).getOrNull()

    override fun fetchAds(
        retailMediaRequest: List<RetailMediaRequest>,
    ): Observable<RetailMediaAdFormat> =
        storesManager.getStoreOrError().flatMap { store ->
            rxSingle {
                repository.fetchAds(storeId = store.id, retailMediaRequest = retailMediaRequest)
                    .getOrThrow()
            }
        }.flattenAsObservable { it }
}
