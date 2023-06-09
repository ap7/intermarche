package com.intermarche.moninter.ui.store.details

import android.content.Context
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.containsGasStationServices
import com.intermarche.moninter.domain.store.hasGasStation24
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

interface StoreDetailUiMapper {
    fun map(store: Store): StoreDetailUiState
}

class StoreDetailUiMapperImpl(private val context: Context) : StoreDetailUiMapper {
    override fun map(store: Store) = StoreDetailUiState(
        store = store,
        isGasStation24 = store.hasGasStation24(),
        storeOpenTillMessageUi = store.computeOpenTillMessage(context),
        hasGasStation = FeatureFlippingConfig.isGasStationStoreEnabled() &&
            store.containsGasStationServices()
    )
}
