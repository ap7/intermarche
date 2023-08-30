@file:OptIn(ExperimentalLayoutApi::class)

package com.intermarche.moninter.ui.store.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.core.StoreOpenTillMessageUi
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.atoms.SegmentedButtonConfig
import com.intermarche.moninter.ui.designsystem.atoms.SegmentedButtons
import com.intermarche.moninter.ui.designsystem.atoms.TagLightenError
import com.intermarche.moninter.ui.designsystem.atoms.TagLightenPositive
import com.intermarche.moninter.ui.designsystem.atoms.TagLightenWarning
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.molecules.store.StoreNameCompose
import com.intermarche.moninter.ui.designsystem.molecules.store.StoreServiceItemCompose
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.prospectus.prosprectusList.components.ProspectusItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreDetailScreenCompose(
    storeDetailUiState: StoreDetailUiState,
    onAction: (StoreDetailActions) -> Unit,
) {
    if (storeDetailUiState.isLoading) {
        ItmLoaderLarge()
    } else {
        Scaffold(
            topBar = {
                TopAppBarBack(
                    titleRes = if (storeDetailUiState.canChangeStore == true) {
                        R.string.store_detail_choose_title
                    } else {
                        R.string.store_detail_store_title
                    },
                    onBack = { onAction(StoreDetailActions.OnBackPressed) },
                )
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            if (storeDetailUiState.errorRes != null) {
                EmptyState(
                    titleRes = R.string.error_title,
                    descRes = storeDetailUiState.errorRes,
                    primaryActionLabelRes = R.string.retry,
                    primaryAction = {
                        onAction(StoreDetailActions.RetryStoreDetailsCall)
                    },
                    imageRef = R.drawable.img_warning_connect,
                    modifier = Modifier
                        .background(ItmColors.blueGrey),
                )
            } else {
                StoreInfoCompose(
                    storeDetailUiState = storeDetailUiState,
                    onAction = { action ->
                        onAction(action)
                    },
                    modifier = Modifier
                        .background(ItmColors.blueGrey)
                        .padding(it)
                        .padding(16.dp),
                )
            }
        }
    }
}

@Composable
fun StoreInfoCompose(
    storeDetailUiState: StoreDetailUiState,
    onAction: (StoreDetailActions) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Column(modifier = modifier) {
            storeDetailUiState.store?.let { store ->
                StoreNameCompose(
                    storeName = store.fullStoreName,
                    storeVocation = store.modelLabel,
                )
                Spacer(modifier = Modifier.height(8.dp))
                StoreAddressInfoCompose(store)
                Spacer(modifier = Modifier.height(8.dp))
                StoreDeliveryTypes(store = store)
                Spacer(modifier = Modifier.height(16.dp))
                SegmentedButtons(
                    firstButton = SegmentedButtonConfig(
                        label = stringResource(id = R.string.store_detail_cta_itinerary_label),
                        image = R.drawable.ic_itinerary_image,
                        action = StoreDetailActions.GoToStore,
                    ),
                    secondButton = SegmentedButtonConfig(
                        label = stringResource(id = R.string.store_detail_cta_call_label),
                        image = R.drawable.ic_phone_image,
                        action = StoreDetailActions.CallStore(store.contact?.tel ?: ""),
                    ),
                    onButtonClick = { onAction(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(CenterHorizontally),
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
            storeDetailUiState.storeOpenTillMessageUi?.let {
                StoreOpeningStateEntryCardCompose(
                    state = it,
                    action = { onAction(it) },
                    Modifier.align(CenterHorizontally),
                )
                if (storeDetailUiState.gasStationDetailsUi.hasGasStation) {
                    Spacer(modifier = Modifier.height(24.dp))
                    GasStationOpeningStateEntryCardCompose(
                        state = storeDetailUiState.gasStationDetailsUi,
                        onAction = { onAction(it) },
                        modifier = Modifier.align(CenterHorizontally),
                    )
                }
            }
            storeDetailUiState.store?.storeGroupedServices?.let {
                Spacer(modifier = Modifier.height(24.dp))
                StoreServicesEntryCardCompose(onAction = {
                    onAction(it)
                })
            }
            Spacer(modifier = Modifier.height(32.dp))
            storeDetailUiState.store?.paymentModesPictoUrls?.takeIf { it.isNotEmpty() }?.let {
                StorePaymentModes(it, Modifier.padding(start = 16.dp))
                Spacer(modifier = Modifier.height(32.dp))
            }
            if (storeDetailUiState.canChangeStore == true) {
                ItmFilledButton(
                    labelRes = R.string.store_detail_cta_choose_label,
                    onClick = {
                        storeDetailUiState.store?.let {
                            onAction(StoreDetailActions.ChangeStore(it))
                        }
                    },
                    modifier = Modifier
                        .align(CenterHorizontally)
                        .fillMaxWidth(),
                )
            } else {
                ItmFilledButton(
                    labelRes = R.string.store_detail_cta_go_to_shop_label,
                    onClick = {
                        onAction(StoreDetailActions.GoToShop)
                    },
                    modifier = Modifier
                        .align(CenterHorizontally)
                        .fillMaxWidth(),
                )
            }
        }
        if (storeDetailUiState.prospectusesUi.prospectuses.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                verticalArrangement = spacedBy(8.dp),
                modifier = Modifier
                    .background(ItmColors.white)
                    .fillMaxWidth(),
            ) {
                TextTitle1(
                    labelRes = R.string.store_detail_prospectus_title,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    horizontalArrangement = spacedBy(16.dp),
                ) {
                    items(storeDetailUiState.prospectusesUi.prospectuses) {
                        ProspectusItem(
                            uiHomeProspectus = it,
                            modifier = Modifier
                                .width(200.dp)
                                .height(300.dp),
                            onProspectusClick = {
                                onAction(
                                    StoreDetailActions.GoToProspectus(
                                        it,
                                        storeDetailUiState.prospectusesUi.paperEnabled,
                                    ),
                                )
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        storeDetailUiState.store?.storeOnlineServices?.let {
            if (it.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                StoreOnlineServicesCompose(it) {
                    onAction(StoreDetailActions.RedirectToServiceUrl(it))
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun StoreServicesEntryCardCompose(
    onAction: (StoreDetailActions) -> Unit,
) {
    ItmCard(
        modifier = Modifier
            .fillMaxWidth(),
        withElevation = true,
        onClick = {
            onAction(
                StoreDetailActions.ChangeBottomSheetState(
                    true,
                    BottomSheetContentType.STORE_SERVICES,
                ),
            )
        },
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            TextTitle1(
                labelRes = R.string.store_services_sheet_title,
            )
            Icon(
                painter = painterResource(id = R.drawable.chevron_right),
                tint = Color.Black,
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
    }
}

@Composable
fun StoreAddressInfoCompose(store: Store) {
    TextContentMR(labelString = store.address.toMultilineFormat())
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreDeliveryTypes(store: Store) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        store.eCommerceServices.map { it.accessMode.toStoreDeliveryTypeUi() }.forEach {
            StoreServiceItemCompose(
                it.text,
                it.imageRes,
                imageBackgroundColor = ItmColors.blueGrey,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StorePaymentModes(
    paymentModesUrls: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        TextTitle1(labelRes = R.string.store_detail_payment_modes_title)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            paymentModesUrls.forEach {
                LoadImage(
                    imageUrl = it,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
    }
}

@Composable
fun StoreOpeningStateEntryCardCompose(
    state: StoreOpenTillMessageUi,
    action: (StoreDetailActions) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItmCard(
        modifier = modifier
            .fillMaxWidth(),
        withElevation = true,
        onClick = {
            action(
                StoreDetailActions.ChangeBottomSheetState(
                    true,
                    BottomSheetContentType.OPENING_DAYS,
                ),
            )
        },
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextTitle1(
                    labelRes = R.string.store_detail_timeslot_title,
                    modifier = Modifier.padding(4.dp),
                )
                when (state.state) {
                    StoreOpenTillMessageUi.StoreState.CLOSED_WILL_OPEN_SAME_DAY -> {
                        if (state.hourMessage.isNotBlank()) {
                            TagLightenError(
                                text = state.hourMessage,
                                modifier = Modifier.padding(4.dp),
                            )
                        }
                    }

                    StoreOpenTillMessageUi.StoreState.CLOSED_WILL_OPEN_NEXT_DAY -> {
                        TagLightenError(
                            text =
                            stringResource(id = R.string.store_locator_list_item_store_closed),
                            modifier = Modifier.padding(4.dp),
                        )
                    }

                    StoreOpenTillMessageUi.StoreState.CLOSING_SOON -> {
                        TagLightenWarning(
                            text = stringResource(id = R.string.store_locator_list_item_store_closing_soon),
                            modifier = Modifier.padding(4.dp),
                        )
                    }

                    StoreOpenTillMessageUi.StoreState.OPEN -> {
                        if (state.hourMessage.isNotBlank()) {
                            TagLightenPositive(
                                text = state.hourMessage,
                                modifier = Modifier.padding(4.dp),
                            )
                        }
                    }
                }
            }
            Icon(
                painter = painterResource(id = R.drawable.chevron_right),
                tint = Color.Black,
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
    }
}

@Suppress("UnusedPrivateMember")
@Composable
fun GasStationOpeningStateEntryCardCompose(
    state: GasStationDetailsUi,
    onAction: (StoreDetailActions) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItmCard(
        modifier = modifier.fillMaxWidth(),
        withElevation = true,
        onClick = {
            onAction(
                StoreDetailActions.ChangeBottomSheetState(
                    true,
                    BottomSheetContentType.GAS_STATION,
                ),
            )
        },
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextTitle1(
                    labelRes = R.string.store_detail_gas_station_timeslot_title,
                    modifier = Modifier.padding(4.dp),
                )
                if (!state.isOpen) {
                    val wording = if (state.openingMessage?.state ==
                        StoreOpenTillMessageUi.StoreState.CLOSED_WILL_OPEN_NEXT_DAY
                    ) {
                        stringResource(id = R.string.store_locator_list_item_store_closed)
                    } else {
                        state.openingMessage?.hourMessage
                    } ?: ""
                    if (wording.isNotBlank()) {
                        TagLightenError(
                            text = wording,
                            modifier = Modifier.padding(4.dp),
                        )
                    }
                } else {
                    val wording = if (state.is24) {
                        stringResource(id = R.string.store_locator_list_item_gas_station_type)
                    } else {
                        state.openingMessage?.hourMessage ?: ""
                    }
                    if (wording.isNotBlank()) {
                        TagLightenPositive(
                            text = wording,
                            modifier = Modifier.padding(4.dp),
                        )
                    }
                }
            }
            Icon(
                painter = painterResource(id = R.drawable.chevron_right),
                tint = Color.Black,
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
    }
}

@Composable
fun StoreOnlineServicesCompose(
    storeServices: List<Store.StoreService>,
    onStoreServiceClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.service),
    ) {
        TextTitle1(
            labelRes = R.string.store_detail_online_services_title,
            modifier = Modifier.padding(top = 24.dp, start = 24.dp, end = 24.dp, bottom = 0.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(24.dp),
        ) {
            items(storeServices) { service ->
                StoreOnlineServiceItemCompose(service, { url ->
                    onStoreServiceClick(url)
                })
            }
        }
    }
}

@Composable
fun StoreOnlineServiceItemCompose(
    storeService: Store.StoreService,
    onStoreServiceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItmCard(
        modifier = modifier
            .size(264.dp),
        withElevation = true,
        onClick = {
            storeService.redirectionUrl?.let {
                onStoreServiceClick(it)
            }
        },
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            LoadImage(
                imageUrl = storeService.pictoUrl,
                imageOptions = ImageLoadingOptions(contentScale = ContentScale.Crop),
                imagePlaceholders = ImageLoadingPlaceholders(
                    previewPlaceHolder = R.drawable.ic_product_error,
                    error = R.drawable.ic_product_error,
                ),
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ItmColors.shadeBlack55),
                        ),
                    )
                    .padding(16.dp),
            ) {
                TextDisplay(
                    labelString = storeService.label,
                    color = ItmColors.white,
                    textAlign = TextAlign.Center,
                )
                TextContentMR(
                    labelString = storeService.description,
                    color = ItmColors.white,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun StoreServicesCompose(
    storeGroupedServices: List<Store.ServiceGroup>,
    onAction: (StoreDetailActions) -> Unit,
) {
    Column(
        Modifier
            .background(ItmColors.white)
            .fillMaxSize()
            .padding(vertical = 16.dp, horizontal = 24.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            TextTitle1(
                labelRes = R.string.store_services_sheet_title,
            )
            ItmTextButton(
                labelRes = R.string.close_dialog,
                onClick = {
                    onAction(
                        StoreDetailActions.ChangeBottomSheetState(
                            false,
                            BottomSheetContentType.STORE_SERVICES,
                        ),
                    )
                },
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(storeGroupedServices) { groupedService ->
                ServiceGroupCompose(groupedService, {
                    onAction.invoke(it)
                })
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ServiceGroupCompose(
    serviceGroup: Store.ServiceGroup,
    onAction: (StoreDetailActions) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth(),
    ) {
        SubtitleB(
            labelString = serviceGroup.title,
        )
        serviceGroup.serviceList.forEach { service ->
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    LoadImage(imageUrl = service.pictoUrl, modifier = Modifier.size(24.dp))
                    Spacer(modifier = modifier.width(8.dp))
                    Column(verticalArrangement = spacedBy(4.dp)) {
                        TextContentMR(
                            labelString = service.label,
                        )
                        service.description?.let {
                            TextContentSR(
                                labelString = it,
                            )
                        }
                        service.redirectionUrl?.let {
                            TextContentMB(
                                stringResource(id = R.string.know_more),
                                color = ItmColors.primary,
                                modifier = modifier.clickable(onClick = {
                                    onAction(StoreDetailActions.RedirectToServiceUrl(it))
                                }),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                ItmDivider(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun StoreOpeningDaysCompose(
    storeDetailUiState: StoreDetailUiState,
    onAction: (StoreDetailActions) -> Unit,
) {
    Column(
        Modifier
            .background(ItmColors.white)
            .fillMaxSize()
            .padding(vertical = 16.dp, horizontal = 24.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            TextTitle1(
                labelRes = R.string.opening_days_sheet_title,
            )
            ItmTextButton(
                labelRes = R.string.close_dialog,
                onClick = {
                    onAction(
                        StoreDetailActions.ChangeBottomSheetState(
                            false,
                            BottomSheetContentType.OPENING_DAYS,
                        ),
                    )
                },
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        storeDetailUiState.storeOpeningDatesSheetUi?.openingDaysUi?.forEach {
            Row(modifier = Modifier.fillMaxWidth()) {
                if (it.isBold) {
                    TextContentMB(
                        labelString = it.day,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 72.dp)
                            .weight(1f),
                    )
                    Row(modifier = Modifier.weight(2f)) {
                        it.times.forEach {
                            TextContentMB(labelString = it, modifier = Modifier.weight(1f))
                        }
                    }
                } else {
                    TextContentMR(
                        labelString = it.day,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 72.dp)
                            .weight(1f),
                    )
                    Row(modifier = Modifier.weight(2f)) {
                        it.times.forEach {
                            TextContentMR(labelString = it, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        storeDetailUiState.storeOpeningDatesSheetUi?.exceptionalOpenings?.let {
            if (it.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                SubtitleB(labelRes = R.string.exceptional_opening_days_sheet_title)
                it.forEach { text ->
                    TextContentMR(labelString = text)
                }
            }
        }
        storeDetailUiState.storeOpeningDatesSheetUi?.exceptionalClosures?.let {
            if (it.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                SubtitleB(labelRes = R.string.exceptional_closure_days_sheet_title)
                it.forEach { text ->
                    TextContentMR(labelString = text)
                }
            }
        }
    }
}

@Preview
@Composable
private fun StoreHeaderInfoPreview() {
    MonInterTheme {
        StoreInfoCompose(
            StoreDetailUiState(
                store = eCommerceStore,
                storeOpenTillMessageUi = StoreOpenTillMessageUi(
                    StoreOpenTillMessageUi.StoreState.OPEN,
                    "Ouvert jusqu’à 20H00",
                ),
            ),
            {},
        )
    }
}

private val eCommerceStore by lazy {
    Store(
        id = "storeId",
        storeCode = "storeCode",
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = Store.Contact("tel", "mail", "fax", "mobile"),
        address = Store.Address(
            "additional address",
            "address",
            LatLon(0.0, 0.0),
            "postCode",
            "townLabel",
            "region",
        ),
        services = listOf(Store.Service("serviceCode", "serviceName")),
        eCommerceServices = listOf(
            Store.ECommerceService(Store.AccessMode.DRIVE),
            Store.ECommerceService(Store.AccessMode.DRIVE24),
            Store.ECommerceService(Store.AccessMode.PICKUP),
            Store.ECommerceService(Store.AccessMode.SHIPPING),
        ),
        openingDays = emptyList(),
        distance = 1,
        exceptionalDates = emptyList(),
    )
}
