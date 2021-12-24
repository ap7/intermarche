package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.logic.SearchType.NOT_AVAILABLE
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import io.reactivex.Observable

private fun observeECommerceAvailability(storesManager: UserStoresManager): Observable<SearchType> =
    storesManager.observeStoreStatus()
        .map { status ->
            when (status) {
                is StorePresent -> {
                    if (status.store.eCommerceIsAvailable()) {
                        TEXT_AND_SCAN
                    } else {
                        if (FeatureFlippingConfig.isScanExtendedEnabled() || FeatureFlippingConfig.isScanExtendedV2Enabled()) SCAN_ONLY else NOT_AVAILABLE
                    }
                }

                else -> NOT_AVAILABLE
            }
        }

fun observeEcommerceAvailable(storesManager: UserStoresManager) =
    storesManager.observeStoreStatus().map {
        (it as? StorePresent)?.store?.eCommerceIsAvailable() ?: false
    }

fun observeSearchTextAvailability(storesManager: UserStoresManager): Observable<Boolean> =
    observeECommerceAvailability(storesManager).map { it.isTextAvailable }

fun observeSearchType(storesManager: UserStoresManager): Observable<SearchType> =
    observeECommerceAvailability(storesManager)

enum class SearchType(
    val isTextAvailable: Boolean,
    val isScanAvailable: Boolean,
    val iconToolBar: Int?,
    val visibleToolbar: Boolean
) {
    SCAN_ONLY(
        isTextAvailable = false,
        isScanAvailable = true,
        iconToolBar = R.drawable.ic_scan_product,
        visibleToolbar = true
    ),
    TEXT_AND_SCAN(
        isTextAvailable = true,
        isScanAvailable = true,
        iconToolBar = R.drawable.ic_search,
        visibleToolbar = true
    ),
    NOT_AVAILABLE(
        isTextAvailable = false,
        isScanAvailable = false,
        iconToolBar = null,
        visibleToolbar = false
    )
}
