package com.intermarche.moninter.ui.store.storeLocator.storesList

import android.content.Context
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.toOpenings
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.formatPdvAddress
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.utils.DistanceFormatter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.now

interface StoreUiMapper {
    fun map(store: Store, position: LatLon, index: Int, courbeIso: Boolean): UiStore
}

class StoreUiMapperImp(private val context: Context, private val now: Now) : StoreUiMapper {
    override fun map(store: Store, position: LatLon, index: Int, courbeIso: Boolean): UiStore {
        return UiStore(
            store = store,
            storeTypeUi = store.getStoreTypeUI(),
            openingHour = store.toOpenings(now().toLocalDateTime())
                .computeOpenTillMessage(context, now),
            distanceUi = store.distance?.let {
                DistanceFormatter.formatDistanceInKm(countryLocale, it)
            },
            servicesList = store.eCommerceServices.mapNotNull {
                it.accessMode.toStoreServiceUi(
                    if (courbeIso) store.deliversCoordinates else true,
                )
            },
            addressUi = store.formatPdvAddress(),
            gasStationInfo = store.getGasStationUiState(),
            indexInList = index,
        )
    }
}
