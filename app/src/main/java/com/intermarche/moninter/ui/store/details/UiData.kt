package com.intermarche.moninter.ui.store.details

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.core.StoreOpenTillMessageUi
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import javax.annotation.concurrent.Immutable

@Keep
data class StoreDetailUiState(
    val store: Store,
    val storeOpenTillMessageUi: StoreOpenTillMessageUi? = null,
    val isGasStation24: Boolean? = false,
    val isLoading: Boolean = false,
    val canChangeStore: Boolean? = null,
    val hasGasStation: Boolean? = false,
    val storeOpeningDatesSheetUi: StoreOpeningDatesSheetUi? = null
)

@Keep
sealed class StoreDetailUiEvent {
    data class LastKnownLocationFetch(val latLon: LatLon?) : StoreDetailUiEvent()
    object ChangeStoreSuccess : StoreDetailUiEvent()
    data class ChangeStoreFailure(val throwable: Throwable) : StoreDetailUiEvent()
}

@Keep
data class StoreOpeningDatesSheetUi(
    val openingDaysUi: List<OpeningDayUi>,
    val exceptionalOpenings: List<String>,
    val exceptionalClosures: List<String>
)

@Keep
data class OpeningDayUi(
    val day: String,
    val time: String,
    val isBold: Boolean = false
)

@Immutable
@Keep
enum class StoreDeliveryTypeUi(
    @StringRes val text: Int,
    @DrawableRes val imageRes: Int
) {
    DRIVE(
        R.string.delivery_access_mode_drive,
        R.drawable.ic_drive
    ),
    DRIVE24(
        R.string.delivery_access_mode_drive24,
        R.drawable.ic_drive_24
    ),
    PICKUP(
        R.string.delivery_access_mode_pickup,
        R.drawable.ic_drive_pieton
    ),
    SHIPPING(
        R.string.store_locator_list_item_access_mode_shipping,
        R.drawable.ic_mode_de_livraison
    )
}

fun Store.AccessMode.toStoreDeliveryTypeUi() = when (this) {
    Store.AccessMode.DRIVE -> StoreDeliveryTypeUi.DRIVE
    Store.AccessMode.DRIVE24 -> StoreDeliveryTypeUi.DRIVE24
    Store.AccessMode.PICKUP -> StoreDeliveryTypeUi.PICKUP
    Store.AccessMode.SHIPPING -> StoreDeliveryTypeUi.SHIPPING
}

@Keep
sealed class StoreDetailActions {
    object GoToShop : StoreDetailActions()
    object ChangeStore : StoreDetailActions()
    object GoToItinerary : StoreDetailActions()
    object CallStore : StoreDetailActions()
    object OnBackPressed : StoreDetailActions()
    data class ChangeOpeningDatesSheetState(val isExpanded: Boolean) : StoreDetailActions()
    data class ChangeGasStationSheetState(val isExpanded: Boolean) : StoreDetailActions()
}
