package com.intermarche.moninter.ui.home.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.core.StoreState
import com.intermarche.moninter.core.computeState
import com.intermarche.moninter.core.getLabel
import com.intermarche.moninter.core.getLabelFrom
import com.intermarche.moninter.core.getNextExceptionalDate
import com.intermarche.moninter.core.timeSlotCloseDate
import com.intermarche.moninter.core.timeSlotOpenDate
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.organisms.MoreMenu
import com.intermarche.moninter.ui.designsystem.utils.getContentDescriptionForAutomation
import com.intermarche.moninter.ui.designsystem.utils.htmlStringResource
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.TimeFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.uiFormat
import org.threeten.bp.format.DateTimeFormatter

@Composable
fun NextTimeSlotView(
    store: Store?,
    driveTimeSlot: NextTimeSlot?,
    ladTimeSlot: NextTimeSlot?,
    onClick: () -> Unit,
    onClickChangeStore: () -> Unit,
    onClickTimeSlots: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(ItmColors.white),
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .fillMaxWidth()
            .wrapContentHeight()
            .clickable(onClick = onClick)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            StoreStateRow(store, onClickChangeStore, onClickTimeSlots)

            if (store?.eCommerceIsAvailable() == true) {
                driveTimeSlot?.let { NextDriveTimeSlotRow(driveTimeSlot = it) }
                ladTimeSlot?.let { NextLADTimeSlotRow(ladTimeSlot = it) }

                // Error
                if (driveTimeSlot == null && ladTimeSlot == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 52.dp, end = 16.dp)
                    ) {
                        TextContentMB(labelRes = R.string.home_next_timeslot_error_title)
                        TextContentMR(labelRes = R.string.home_next_timeslot_error_message)
                    }
                }
            }
        }
    }
}

@Composable
private fun NextTimeSlotRow(
    @DrawableRes iconRes: Int,
    contentDescription: String? = null,
    rightContent: @Composable RowScope.() -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = ItmColors.grey900,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .size(24.dp)
        )
        rightContent()
    }
}

@Composable
private fun StoreStateRow(
    store: Store?,
    onClickChangeStore: () -> Unit,
    onClickTimeSlots: () -> Unit
) {
    NextTimeSlotRow(
        iconRes = R.drawable.ic_magasin,
        contentDescription = getContentDescriptionForAutomation(
            id = R.string.home_store_image_content_desc
        )
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            store?.let {
                val storeNameContentDesc = getContentDescriptionForAutomation(
                    id = R.string.home_store_name_content_desc
                )
                TextContentMB(
                    store.fullStoreName,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics {
                        contentDescription = storeNameContentDesc ?: store.fullStoreName
                    }
                )
                TextContentMR(labelAnnotatedString = storeOpenUntilText(store = store))
                StoreNextExceptionalDate(store = store)
            }
        }

        val actions = mutableListOf(
            stringResource(R.string.home_store_menu_change) to onClickChangeStore
        )
        if (store?.eCommerceIsAvailable() == true) {
            actions.add(stringResource(R.string.home_store_menu_time_slots) to onClickTimeSlots)
        }

        MoreMenu(
            actions,
            modifier = Modifier.align(Alignment.Top),
            contentDescription = getContentDescriptionForAutomation(
                id = R.string.home_store_menu_content_desc
            )
        )
    }
}

@Composable
private fun NextDriveTimeSlotRow(driveTimeSlot: NextTimeSlot) {
    NextTimeSlotRow(iconRes = driveTimeSlot.accessMode.toImageRes()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
        ) {
            TextContentMB(
                labelRes = R.string.home_next_timeslot,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextContentMR(
                driveTimeSlot.timeSlot.start.format(
                    DateTimeFormatter.ofPattern(
                        stringResource(R.string.home_next_timeslot_date_format),
                        countryLocale
                    )
                ).capitalize(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun storeOpenUntilText(store: Store): AnnotatedString {
    val (state, timeSlot, wording) = store.computeState(System.currentTimeMillis())
    val closureTimeLabel = TimeFormatter.format(timeSlotCloseDate(timeSlot))
    val openingTimeLabel = TimeFormatter.format(timeSlotOpenDate(timeSlot))
    return when (state) {
        StoreState.OPEN -> htmlStringResource(
            R.string.store_locator_cell_open_till_msg_with_font,
            closureTimeLabel
        )
        StoreState.CLOSED_WILL_OPEN_SAME_DAY -> htmlStringResource(
            R.string.store_locator_cell_closed_will_open_same_day_msg_with_font,
            openingTimeLabel
        )
        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS -> htmlStringResource(
            R.string.store_locator_cell_closed_will_open_next_days_msg_with_font,
            wording,
            openingTimeLabel
        )
        StoreState.UNDEFINED ->
            AnnotatedString(stringResource(R.string.home_next_timeslot_error_message))
    }
}

@Composable
private fun StoreNextExceptionalDate(store: Store) {
    store.getNextExceptionalDate()?.let {
        val dateLabel = (
            if (it.date?.from == it.date?.to) it.date?.getLabelFrom(
                true,
                true,
                forceShowYear = true
            )
            else it.date?.getLabel(forceShowYear = true)
            ).toString()
        var slotLabel = it.slots
            ?.filterNotNull()
            ?.sortedBy { s -> s.from }
            ?.joinToString(
                separator = ", ",
                transform = { s -> "${s.from.uiFormat()} - ${s.to.uiFormat()}" }
            ) ?: ""

        if (slotLabel.isNotBlank()) slotLabel = "\n$slotLabel"

        Text(
            if (it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING) {
                htmlStringResource(
                    id = R.string.store_detail_exceptional_opening,
                    dateLabel,
                    slotLabel
                )
            } else {
                htmlStringResource(
                    R.string.store_detail_exceptional_closing,
                    dateLabel,
                    slotLabel
                )
            },

            color = if (it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING) {
                ItmColors.green500
            } else ItmColors.orange500
        )
    }
}

@Composable
private fun NextLADTimeSlotRow(ladTimeSlot: NextTimeSlot) {
    NextTimeSlotRow(
        iconRes = ladTimeSlot.accessMode.toImageRes()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
        ) {
            TextContentMB(
                labelRes = R.string.home_next_lad_timeslot,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextContentMR(
                ladTimeSlot.timeSlot.start.format(
                    DateTimeFormatter.ofPattern(
                        stringResource(R.string.home_next_timeslot_date_format),
                        countryLocale
                    )
                ).capitalize(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            FreeDelivery(ladTimeSlot)
        }
    }
}

@Suppress("ComplexMethod")
@Composable
private fun FreeDelivery(timeSlot: NextTimeSlot?, modifier: Modifier = Modifier) {
    timeSlot?.apply {
        freeDeliveryThresholdAmount?.let { thresholdAmount ->
            val threshold =
                PriceFormatter.itmPriceFormat(price = thresholdAmount, fractionDigits = 0)
            val hasTreshold = thresholdAmount > 0.0
            val res = when {
                firstOrderFreeDelivery && hasTreshold ->
                    R.string.home_store_free_delivery_first_order_cart_threshold
                firstOrderFreeDelivery ->
                    R.string.home_store_free_delivery_first_order
                existExtraCost && existIncreasedPricing && hasTreshold ->
                    R.string.home_store_free_delivery_extra_costs_depend_timeslot_cart_threshold
                existExtraCost && existIncreasedPricing ->
                    R.string.home_store_free_delivery_extra_costs_depend_timeslot
                existExtraCost && hasTreshold ->
                    R.string.home_store_free_delivery_extra_costs_cart_threshold
                existExtraCost ->
                    R.string.home_store_free_delivery_extra_costs
                existIncreasedPricing && hasTreshold ->
                    R.string.home_store_free_delivery_depend_timeslot_cart_threshold
                existIncreasedPricing ->
                    R.string.home_store_free_delivery_depend_timeslot
                hasTreshold ->
                    R.string.home_store_free_delivery_cart_threshold
                else ->
                    R.string.home_store_free_delivery
            }

            TextContentMR(
                labelAnnotatedString = htmlStringResource(res, threshold),
                modifier = modifier
            )
        }
    }
}
