package com.intermarche.moninter.ui.store.details

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.R
import com.intermarche.moninter.core.StoreOpenTillMessageUi
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasStationDetails
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.designsystem.foundations.GazColors
import com.intermarche.moninter.ui.home.UiHomeProspectus
import javax.annotation.concurrent.Immutable

@Keep
data class StoreDetailUiState(
    val store: Store? = null,
    val gasStation: GasStationDetails? = null,
    val storeOpenTillMessageUi: StoreOpenTillMessageUi? = null,
    val isLoading: Boolean = false,
    val canChangeStore: Boolean? = null,
    val gasStationDetailsUi: GasStationDetailsUi = GasStationDetailsUi(),
    val storeOpeningDatesSheetUi: StoreOpeningDatesSheetUi? = null,
    val errorRes: Int? = null,
    val prospectusesUi: StoreProspectusUi = StoreProspectusUi(),
)

@Keep
sealed class StoreDetailUiEvent {
    data class LastKnownLocationFetch(val latLon: LatLon?, val address: Store.Address) :
        StoreDetailUiEvent()

    data class ChangeStoreSuccess(val store: Store) : StoreDetailUiEvent()

    data class ChangeStoreFailure(val throwable: Throwable) : StoreDetailUiEvent()
}

@Keep
data class StoreOpeningDatesSheetUi(
    val openingDaysUi: List<OpeningDayUi>,
    val exceptionalOpenings: List<String>,
    val exceptionalClosures: List<String>,
)

@Keep
data class GasStationDetailsUi(
    val hasGasStation: Boolean = false,
    val is24: Boolean = false,
    val isOpen: Boolean = false,
    val address: String? = null,
    val openingMessage: StoreOpenTillMessageUi? = null,
    val openingDaysUi: List<OpeningDayUi> = emptyList(),
    val exceptionalOpenings: List<String> = emptyList(),
    val exceptionalClosures: List<String> = emptyList(),
    val services: List<Pair<String, String>> = emptyList(),
    val gasPricesForStation: GasStationDetailsPricesUi? = null,
)

@Keep
data class GasStationDetailsPricesUi(
    val update: String,
    val gasPrices: List<GasStationDetailPricesUi>,
)

@Keep
data class GasStationDetailPricesUi(
    val price: String,
    val label: String,
    val color: Color,
)

fun GasPrice.Type.getTypeColor() =
    when (this) {
        GasPrice.Type.E10 -> GazColors.SP95_E10
        GasPrice.Type.SP98 -> GazColors.SP98
        GasPrice.Type.SP95 -> GazColors.SP95
        GasPrice.Type.E85 -> GazColors.E85
        GasPrice.Type.GAZOLE -> GazColors.GAZOLE_B7
        GasPrice.Type.GPL -> GazColors.GPL
        GasPrice.Type.UNKNOWN -> GazColors.GAZOLE_B10
    }

@Keep
data class StoreProspectusUi(
    val prospectuses: List<UiHomeProspectus> = emptyList(),
    val paperEnabled: Boolean = false,
)

@Keep
data class OpeningDayUi(
    val day: String,
    val times: List<String>,
    val isBold: Boolean = false,
)

@Immutable
@Keep
enum class StoreDeliveryTypeUi(
    @StringRes val text: Int,
    @DrawableRes val imageRes: Int,
) {
    DRIVE(
        R.string.delivery_access_mode_drive,
        R.drawable.ic_drive,
    ),
    DRIVE24(
        R.string.delivery_access_mode_drive24,
        R.drawable.ic_drive_24,
    ),
    PICKUP(
        R.string.delivery_access_mode_pickup,
        R.drawable.ic_drive_pieton,
    ),
    SHIPPING(
        R.string.store_locator_list_item_access_mode_shipping,
        R.drawable.ic_mode_de_livraison,
    ),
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
    data class ChangeStore(val store: Store) : StoreDetailActions()
    object GoToStore : StoreDetailActions()
    object GoToGasStation : StoreDetailActions()
    data class CallStore(val phoneNumber: String) : StoreDetailActions()
    object OnBackPressed : StoreDetailActions()
    object OnGasPriceInfoClicked : StoreDetailActions()
    object RetryStoreDetailsCall : StoreDetailActions()
    data class ChangeBottomSheetState(
        val isExpanded: Boolean,
        val content: BottomSheetContentType,
    ) :
        StoreDetailActions()

    data class RedirectToServiceUrl(val url: String) : StoreDetailActions()
    data class GoToProspectus(val prospectus: UiHomeProspectus, val paperEnabled: Boolean) :
        StoreDetailActions()
}

@Keep
enum class BottomSheetContentType {
    OPENING_DAYS, GAS_STATION, STORE_SERVICES
}
