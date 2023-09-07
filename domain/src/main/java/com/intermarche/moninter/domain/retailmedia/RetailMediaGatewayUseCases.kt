package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.retailmedia.legacy.OldRetailMediaUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Observable
import io.reactivex.Single

/**
 * Uses case that act as a gateway for feature flip on retail Media.
 */
class RetailMediaGatewayUseCases(
    private val oldUseCase: OldRetailMediaUseCase,
    private val newUsesCase: EmbeddedRetailMediaUsesCase,
) : RetailMediaUseCase {

    override suspend fun fetchAdsQuadriptiqueHome(
        retailMediaRequest: RetailMediaRequest,
        storeId: String,
    ): Quadriptique? {
        val isServerToServerActivated = FeatureFlippingConfig.isS2sRetailMediaEnabled()
        return if (isServerToServerActivated) {
            newUsesCase.fetchAdsQuadriptiqueHome(
                retailMediaRequest = retailMediaRequest,
                storeId = storeId,
            )
        } else {
            oldUseCase.fetchAdsQuadriptiqueHome(
                retailMediaRequest = retailMediaRequest,
                storeId = storeId,
            )
        }
    }

    override fun fetchAds(
        retailMediaRequest: List<RetailMediaRequest>,
    ): Observable<RetailMediaAdFormat> {
        return Single.fromCallable {
            FeatureFlippingConfig.isS2sRetailMediaEnabled()
        }.flatMapObservable { isServerToServerActivated ->
            if (isServerToServerActivated) {
                newUsesCase.fetchAds(retailMediaRequest = retailMediaRequest)
            } else {
                oldUseCase.fetchAds(retailMediaRequest = retailMediaRequest)
            }
        }
    }
}
