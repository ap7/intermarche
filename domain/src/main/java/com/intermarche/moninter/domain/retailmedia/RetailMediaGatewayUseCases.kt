package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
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

    override fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<Item>,
    ): Completable {
        return Single.fromCallable {
            FeatureFlippingConfig.isS2sRetailMediaEnabled()
        }.flatMapCompletable { isServerToServerActivated ->
            if (isServerToServerActivated) {
                newUsesCase.sendOrderTag(
                    isDebug = isDebug,
                    orderId = orderId,
                    orderAmount = orderAmount,
                    items = items,
                )
            } else {
                oldUseCase.sendOrderTag(
                    isDebug = isDebug,
                    orderId = orderId,
                    orderAmount = orderAmount,
                    items = items,
                )
            }
        }
    }

    override fun sendUrlsTag(urls: List<String?>): Completable {
        return Single.fromCallable {
            FeatureFlippingConfig.isS2sRetailMediaEnabled()
        }.flatMapCompletable { isServerToServerActivated ->
            if (isServerToServerActivated) {
                newUsesCase.sendUrlsTag(urls)
            } else {
                oldUseCase.sendUrlsTag(urls)
            }
        }
    }
}
