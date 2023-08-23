package com.intermarche.moninter.ui.shared.logic

import androidx.annotation.DrawableRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Observable

private fun observeECommerceAvailability(storesManager: UserStoresManager): Observable<Optional<SearchType>> =
    storesManager.observeStoreStatus()
        .map { status ->
            when (status) {
                is StorePresent -> {
                    Optional(
                        if (status.store.eCommerceIsAvailable()) {
                            TEXT_AND_SCAN
                        } else {
                            SCAN_ONLY
                        },
                    )
                }

                else -> empty()
            }
        }

fun observeEcommerceAvailable(storesManager: UserStoresManager): Observable<Boolean> =
    storesManager.observeStoreStatus().map {
        (it as? StorePresent)?.store?.eCommerceIsAvailable() ?: false
    }

fun observeSearchTextAvailability(storesManager: UserStoresManager): Observable<Boolean> =
    observeECommerceAvailability(storesManager).map { it.value?.isTextAvailable ?: false }

fun observeSearchType(storesManager: UserStoresManager): Observable<Optional<SearchType>> =
    observeECommerceAvailability(storesManager)

enum class SearchType(
    val isTextAvailable: Boolean,
    @DrawableRes
    val iconToolBar: Int,
    val visibleToolbar: Boolean,
) {
    SCAN_ONLY(
        isTextAvailable = false,
        iconToolBar = R.drawable.ic_search_barcode_scan,
        visibleToolbar = true,
    ),
    TEXT_AND_SCAN(
        isTextAvailable = true,
        iconToolBar = R.drawable.ic_search_filled,
        visibleToolbar = true,
    ),
}
