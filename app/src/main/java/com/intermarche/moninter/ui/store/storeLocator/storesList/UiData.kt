package com.intermarche.moninter.ui.store.storeLocator.storesList

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.clustering.ClusterItem
import com.intermarche.moninter.R
import com.intermarche.moninter.core.StoreOpenTillMessageUi
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.containsGasStationServices
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.hasGasStation24
import com.intermarche.moninter.ui.designsystem.utils.ChipsState
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.store.toLatLng
import javax.annotation.concurrent.Immutable

@Immutable
data class UiStore(
    val store: Store,
    val addressUi: String,
    val storeTypeUi: StoreTypeUi,
    val openingHour: StoreOpenTillMessageUi? = null,
    val distanceUi: String?,
    val servicesList: List<StoreServiceUi>,
    val gasStationInfo: StoreGasStationUiState,
    val indexInList: Int,
)

@Immutable
data class StoreMapPin(val store: UiStore, val id: String = store.store.id) :
    ClusterItem {

    private val _position: LatLng by lazy {
        store.store.address.latLon.toLatLng()
    }
    var isSelected: Boolean = false

    override fun getPosition(): LatLng = _position
    override fun getTitle(): String? = null
    override fun getSnippet(): String? = null
}

sealed class StoresResultListState {
    @Immutable
    object Init : StoresResultListState()

    @Immutable
    object Loading : StoresResultListState()

    @Immutable
    data class Error(
        val errorType: ErrorType,
    ) : StoresResultListState()

    @Immutable
    data class Success(
        val storesList: List<Store>,
        val centerPosition: LatLon,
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
    data class StoresSearchApiError(
        override val throwable: Throwable,
        val position: LatLon,
        val city: String,
        val zipCode: String,
    ) :
        ErrorType(throwable)

    @Immutable
    data class StoresZonedSearchApiError(
        override val throwable: Throwable,
        val zonedSearch: StoreLocatorQuery.ZonedSearch,
        val city: String,
        val zipCode: String,
    ) : ErrorType(throwable)

    @Immutable
    data class ReverseAddressApiError(
        override val throwable: Throwable,
        val query: StoreLocatorQuery,
    ) : ErrorType(throwable)
}

sealed class StoreResultUiState<T>(
    open val position: LatLon? = null,
    open val error: ErrorType? = null,
    open val isLoading: Boolean = false,
    open val content: T,
) {
    abstract fun showFab(): Boolean
    abstract fun isEmpty(): Boolean
}

@Immutable
data class StoresListUiState(
    override val position: LatLon? = null,
    override val content: List<UiStore> = emptyList(),
    override val error: ErrorType? = null,
    override val isLoading: Boolean = false,
) : StoreResultUiState<List<UiStore>>(
    position = position,
    error = error,
    isLoading = isLoading,
    content = content,
) {
    override fun showFab(): Boolean = error == null && !isLoading && content.isNotEmpty()
    override fun isEmpty(): Boolean = error == null && content.isEmpty()
}

@Immutable
data class StoresMapUiState(
    override val position: LatLon? = null,
    override val error: ErrorType? = null,
    override val isLoading: Boolean = false,
    override val content: StoreMapUiContent = StoreMapUiContent(),
) : StoreResultUiState<StoreMapUiContent>(
    position = position,
    error = error,
    isLoading = isLoading,
    content = content,
) {
    override fun showFab(): Boolean = error == null && !isLoading
    override fun isEmpty(): Boolean = error == null && !isLoading && content.markerList.isEmpty()
}

@Immutable
data class StoreMapUiContent(
    val markerList: List<StoreMapPin> = emptyList(),
    val selectedStore: StoreMapPin? = null,
    val preferredMapBounds: LatLngBounds? = null,
)

@Immutable
data class UiStoreQuickFilter(
    val id: String,
    val label: String,
    val priority: Int,
    val filterIds: List<String>,
    val state: ChipsState = ChipsState.ENABLED,
)

sealed class StoresResultUiActions {
    data class ChooseStore(val uiStore: UiStore) : StoresResultUiActions()
    data class OpenStoreDetails(val uiStore: UiStore) : StoresResultUiActions()
    data class RetryCall(val errorType: ErrorType) : StoresResultUiActions()
}

fun Store.getStoreTypeUI(): StoreTypeUi {
    return when {
        isPrivate -> StoreTypeUi.PRIVATE
        isPhysical && !eCommerceIsAvailable() -> {
            StoreTypeUi.IN_STORE_ONLY
        }

        isEcommerceOnly -> {
            StoreTypeUi.ECOMMERCE_ONLY
        }

        else -> {
            StoreTypeUi.OTHER
        }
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
    GAS_24,
}

@Immutable
enum class StoreTypeUi(@StringRes val valueRes: Int? = null) {
    PRIVATE(R.string.store_locator_list_item_store_state_label_private),
    ECOMMERCE_ONLY(R.string.store_locator_ecommerce_only),
    IN_STORE_ONLY(R.string.store_locator_ecommerce_not_available),
    OTHER,
}

@Immutable
enum class StoreServiceUi(
    @StringRes val text: Int,
    @DrawableRes val blackImageRes: Int,
    @DrawableRes val whiteImageRes: Int,
) {
    DRIVE(
        R.string.store_locator_list_item_access_mode_drive,
        R.drawable.ic_drive,
        R.drawable.ic_drive_white,
    ),
    DRIVE24(
        R.string.store_locator_list_item_access_mode_drive24,
        R.drawable.ic_drive_24,
        R.drawable.ic_drive_24_white,
    ),
    PICKUP(
        R.string.store_locator_list_item_access_mode_pickup,
        R.drawable.ic_drive_pieton,
        R.drawable.ic_drive_pieton_white,
    ),
    SHIPPING(
        R.string.store_locator_list_item_access_mode_shipping,
        R.drawable.ic_mode_de_livraison,
        R.drawable.ic_mode_de_livraison_white,
    ),
}

fun Store.AccessMode.toStoreServiceUi(deliverCoordinates: Boolean = true) = when (this) {
    Store.AccessMode.DRIVE -> StoreServiceUi.DRIVE
    Store.AccessMode.DRIVE24 -> StoreServiceUi.DRIVE24
    Store.AccessMode.PICKUP -> StoreServiceUi.PICKUP
    Store.AccessMode.SHIPPING -> if (deliverCoordinates) StoreServiceUi.SHIPPING else null
}
