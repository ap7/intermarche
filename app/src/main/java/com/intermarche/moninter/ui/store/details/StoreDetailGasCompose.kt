@file:OptIn(ExperimentalLayoutApi::class)

package com.intermarche.moninter.ui.store.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.atoms.TagGasPrice
import com.intermarche.moninter.ui.designsystem.atoms.TagLightenPositive
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1

@Composable
fun GasStationDetailsCompose(
    detailsUiState: GasStationDetailsUi,
    onAction: (StoreDetailActions) -> Unit,
) {
    Column(
        verticalArrangement = spacedBy(16.dp),
        modifier = Modifier
            .background(ItmColors.white)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp, horizontal = 24.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            TextTitle1(labelRes = R.string.store_detail_gas_station_timeslot_title)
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
        detailsUiState.address?.takeIf { it.isNotBlank() }?.let { TextContentMR(it) }
        SecondaryOutlinedButtonBlack(
            label = stringResource(id = R.string.store_detail_cta_itinerary_label),
            iconRes = R.drawable.ic_itinerary_image,
            onClick = {
                onAction.invoke(StoreDetailActions.GoToGasStation)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        )
        detailsUiState.gasPricesForStation?.let {
            GasStationDetailsPrices(detailsUiState.gasPricesForStation, onAction)
        }
        GasStationDetailsOpenings(detailsUiState, Modifier.fillMaxWidth())
        if (detailsUiState.services.isNotEmpty()) {
            SubtitleB(labelRes = R.string.store_detail_services_title_details)
            detailsUiState.services.forEach {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                ) {
                    LoadImage(imageUrl = it.second, modifier = Modifier.size(24.dp))
                    TextContentMR(labelString = it.first)
                }
            }
        }
    }
}

@Composable
fun GasStationDetailsPrices(
    gasPricesForStation: GasStationDetailsPricesUi,
    onAction: (StoreDetailActions) -> Unit,
) {
    Column(
        verticalArrangement = spacedBy(16.dp),
    ) {
        TextTitle1(labelRes = R.string.home_gas_prices_title)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = spacedBy(16.dp),
            maxItemsInEachRow = 2,
        ) {
            gasPricesForStation.gasPrices.forEach { gasPrice ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    TagGasPrice(
                        text = gasPrice.label,
                        color = gasPrice.color,
                        modifier = Modifier.width(80.dp),
                    )
                    TextContentMR(gasPrice.price + "/L*")
                }
            }
        }
        Column {
            TextContentMR(
                stringResource(
                    id = R.string.store_detail_gas_update_text_1,
                    gasPricesForStation.update,
                ),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextContentMR(stringResource(id = R.string.store_detail_gas_update_text_2) + " ")
                TextContentMB(
                    labelRes = R.string.store_detail_gas_update_text_3,
                    modifier = Modifier.clickable {
                        onAction.invoke(StoreDetailActions.OnGasPriceInfoClicked)
                    },
                )
            }
        }
    }
}

@Composable
fun GasStationDetailsOpenings(detailsUiState: GasStationDetailsUi, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        SubtitleB(labelRes = R.string.store_detail_gas_station_hours_title)
        if (detailsUiState.is24) {
            TagLightenPositive(
                text = stringResource(id = R.string.store_locator_list_item_gas_station_type),
                modifier = Modifier.padding(4.dp),
            )
        }
    }
    Column {
        if (!detailsUiState.is24 && detailsUiState.isOpen) {
            detailsUiState.openingDaysUi.forEach {
                Row(Modifier.fillMaxWidth()) {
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
        }
    }
    if (detailsUiState.exceptionalOpenings.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        SubtitleB(labelRes = R.string.exceptional_opening_days_sheet_title)
        detailsUiState.exceptionalOpenings.forEach { text ->
            TextContentMR(labelString = text)
        }
    }
    if (detailsUiState.exceptionalClosures.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        SubtitleB(labelRes = R.string.exceptional_closure_days_sheet_title)
        detailsUiState.exceptionalClosures.forEach { text ->
            TextContentMR(labelString = text)
        }
    }
}
