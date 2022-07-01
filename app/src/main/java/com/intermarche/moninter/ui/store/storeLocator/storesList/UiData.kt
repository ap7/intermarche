package com.intermarche.moninter.ui.store.storeLocator.storesList

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.core.StoreOpenTillMessageUi
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.containsGasStationServices
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.hasGasStation24
import com.intermarche.moninter.domain.store.isPhysical
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import javax.annotation.concurrent.Immutable

@Immutable
data class UiStore(
    val store: Store,
    val addressUi: String,
    val storeTypeUi: StoreTypeUi,
    val openingHour: StoreOpenTillMessageUi? = null,
    val distanceUi: String?,
    val servicesList: List<StoreServiceUi>,
    val gasStationInfo: StoreGasStationUiState
)

data class GasStationInfoStoreUi(
    val isServiceTextVisible: Boolean? = false,
    val isServiceType: Boolean? = false
)

sealed class StoresResultListState {
    @Immutable
    object Init : StoresResultListState()

    @Immutable
    object Loading : StoresResultListState()

    @Immutable
    data class Error(
        val errorType: ErrorType
    ) : StoresResultListState()

    @Immutable
    data class Success(
        val storesList: List<Store>,
        val centerPosition: LatLon
    ) : StoresResultListState()
}

sealed class SaveStoreState {
    @Immutable
    object Loading : SaveStoreState()

    @Immutable
    object Success : SaveStoreState()

    @Immutable
    data class Error(val store: Store, val throwable: Throwable) : SaveStoreState()
}

sealed class ErrorType(open val throwable: Throwable) {
    @Immutable
    data class StoresSearchApiError(override val throwable: Throwable, val position: LatLon) :
        ErrorType(throwable)

    @Immutable
    data class ReverseAddressApiError(
        override val throwable: Throwable,
        val query: StoreLocatorQuery
    ) : ErrorType(throwable)
}

@Immutable
data class StoresListUiState(
    val position: LatLon? = null,
    val storesList: List<UiStore> = emptyList(),
    val error: ErrorType? = null,
    val isLoading: Boolean = false
) {
    fun showFab(): Boolean = error == null && !isLoading && storesList.isNotEmpty()
}

data class UiStoreFilter(
    val filter: StoreRepository.StoreFilter,
    var state: Query.FilterState = Query.FilterState.ENABLED
)

sealed class StoresResultUiActions {
    data class ChooseStore(val store: Store) : StoresResultUiActions()
    data class OpenStoreDetails(val store: Store) : StoresResultUiActions()
    data class RetryCall(val errorType: ErrorType) : StoresResultUiActions()
}

fun Store.getStoreTypeUI(): StoreTypeUi {
    return if (isPrivate) StoreTypeUi.PRIVATE
    else if (isPhysical() && !eCommerceIsAvailable()) {
        StoreTypeUi.IN_STORE_ONLY
    } else if (isEcommerceOnly && eCommerceIsAvailable()) {
        StoreTypeUi.ECOMMERCE_ONLY
    } else {
        StoreTypeUi.OTHER
    }
}

fun Store.getGasStationUiState() = when {
    !containsGasStationServices() -> StoreGasStationUiState.NONE
    hasGasStation24() -> StoreGasStationUiState.GAS_24
    else -> StoreGasStationUiState.GAS
}

enum class StoreGasStationUiState {
    NONE,
    GAS,
    GAS_24
}

@Immutable
enum class StoreTypeUi(@StringRes val valueRes: Int? = null) {
    PRIVATE(R.string.store_locator_list_item_store_state_label_private),
    ECOMMERCE_ONLY(R.string.store_locator_ecommerce_only),
    IN_STORE_ONLY(R.string.store_locator_ecommerce_not_available),
    OTHER
}

@Immutable
enum class StoreServiceUi(@StringRes val text: Int, @DrawableRes val image: Int) {
    DRIVE(R.string.store_locator_list_item_access_mode_drive, R.drawable.ic_drive),
    DRIVE24(R.string.store_locator_list_item_access_mode_drive24, R.drawable.ic_drive_24),
    PICKUP(R.string.store_locator_list_item_access_mode_pickup, R.drawable.ic_drive_pieton),
    SHIPPING(R.string.store_locator_list_item_access_mode_shipping, R.drawable.ic_mode_de_livraison)
}

fun Store.AccessMode.toStoreServiceUi() = when (this) {
    Store.AccessMode.DRIVE -> StoreServiceUi.DRIVE
    Store.AccessMode.DRIVE24 -> StoreServiceUi.DRIVE24
    Store.AccessMode.PICKUP -> StoreServiceUi.PICKUP
    Store.AccessMode.SHIPPING -> StoreServiceUi.SHIPPING
}
