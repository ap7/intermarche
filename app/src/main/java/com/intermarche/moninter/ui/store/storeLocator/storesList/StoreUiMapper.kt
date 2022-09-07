package com.intermarche.moninter.ui.store.storeLocator.storesList

import android.content.Context
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.formatPdvAddress
import com.intermarche.moninter.utils.DistanceFormatter
import com.intermarche.moninter.utils.countryLocale

interface StoreUiMapper {
    fun map(store: Store, position: LatLon, index: Int): UiStore
}

class StoreUiMapperImp(private val context: Context) : StoreUiMapper {
    override fun map(store: Store, position: LatLon, index: Int): UiStore {
        return UiStore(
            store = store,
            storeTypeUi = store.getStoreTypeUI(),
            openingHour = store.computeOpenTillMessage(context),
            distanceUi = store.distance?.let {
                DistanceFormatter.formatDistanceInKm(countryLocale, it)
            },
            servicesList = store.eCommerceServices.map { it.accessMode.toStoreServiceUi() },
            addressUi = store.formatPdvAddress(),
            gasStationInfo = store.getGasStationUiState(),
            indexInList = index
        )
    }
}
