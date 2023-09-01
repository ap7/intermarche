package com.intermarche.moninter.ui.home.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.intermarche.moninter.core.toOpenings
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.organisms.MoreMenu
import com.intermarche.moninter.ui.designsystem.utils.getContentDescriptionForAutomation
import com.intermarche.moninter.ui.designsystem.utils.htmlStringResource
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.TimeFormatter
import com.intermarche.moninter.utils.uiFormat

@Composable
fun StoreInformationView(
    modifier: Modifier = Modifier,
    store: Store?,
    ladTimeSlot: NextTimeSlot?,
    driveTimeSlot: NextTimeSlot? = null,
    onClick: () -> Unit,
    onClickChangeStore: () -> Unit,
    onClickTimeSlots: () -> Unit,
) {
    ItmCard(
        withElevation = true,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            StoreStateRow(store, onClickChangeStore)
            if (store?.eCommerceIsAvailable() == true) {
                ladTimeSlot?.freeDeliveryThresholdAmount?.let {
                    ItmDivider()
                    LADFreeDeliveryRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                onClick = {},
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        ladTimeSlot = ladTimeSlot,
                    )
                }
                ItmDivider()
                when {
                    ladTimeSlot != null || driveTimeSlot != null -> {
                        TextContentMSB(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onClickTimeSlots.invoke()
                                }
                                .padding(vertical = 8.dp),
                            labelRes = R.string.home_see_next_slots_message,
                            textAlign = TextAlign.Center,
                        )
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            TextContentMB(labelRes = R.string.home_next_timeslot_error_title)
                            TextContentMR(labelRes = R.string.home_next_timeslot_error_message)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NextTimeSlotRow(
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int,
    contentDescription: String? = null,
    rightContent: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = ItmColors.defaultTextColor,
            modifier = Modifier
                .padding(end = 8.dp)
                .size(16.dp),
        )
        rightContent()
    }
}

@Composable
private fun StoreStateRow(
    store: Store?,
    onClickChangeStore: () -> Unit,
) {
    store?.let { currentStore ->
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            ) {
                HomeStoreNameCompose(currentStore)
                TextContentMR(labelAnnotatedString = storeOpenUntilText(store = currentStore))
                StoreNextExceptionalDate(store = currentStore)
            }
            val actions = mutableListOf(
                stringResource(R.string.home_store_menu_change) to onClickChangeStore,
            )
            MoreMenu(
                actions = actions,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp),
                contentDescription = getContentDescriptionForAutomation(
                    id = R.string.home_store_menu_content_desc,
                ),
                iconModifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun HomeStoreNameCompose(store: Store) {
    val storeNameContentDesc = getContentDescriptionForAutomation(
        id = R.string.home_store_name_content_desc,
    )
    Text(
        text = buildAnnotatedString {
            withStyle(
                style =
                ItmTextStyles
                    .subtitleB
                    .toSpanStyle()
                    .copy(color = ItmColors.primary),
            ) {
                append(store.modelLabel)
                append(" ")
            }
            withStyle(
                style = ItmTextStyles.subtitleB.toSpanStyle()
                    .copy(color = ItmColors.defaultTextColor),
            ) {
                append(store.address.townLabel ?: "")
            }
        },
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.semantics {
            contentDescription = storeNameContentDesc ?: store.fullStoreName
        },
    )
}

@Composable
private fun storeOpenUntilText(store: Store): AnnotatedString {
    val (state, timeSlot, wording) = store.toOpenings(System.currentTimeMillis()).computeState()
    val closureTimeLabel = TimeFormatter.format(timeSlotCloseDate(timeSlot))
    val openingTimeLabel = TimeFormatter.format(timeSlotOpenDate(timeSlot))
    return when (state) {
        StoreState.OPEN, StoreState.CLOSING_SOON -> htmlStringResource(
            R.string.store_locator_cell_open_till_msg_with_font,
            closureTimeLabel,
        )

        StoreState.CLOSED_WILL_OPEN_SAME_DAY -> htmlStringResource(
            R.string.store_locator_cell_closed_will_open_same_day_msg_with_font,
            openingTimeLabel,
        )

        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS -> htmlStringResource(
            R.string.store_locator_cell_closed_will_open_next_days_msg_with_font,
            wording,
            openingTimeLabel,
        )

        StoreState.UNDEFINED ->
            AnnotatedString(stringResource(R.string.home_next_timeslot_error_message))
    }
}

@Composable
private fun StoreNextExceptionalDate(store: Store) {
    store.getNextExceptionalDate()?.let {
        val dateLabel = (
            if (it.date?.from == it.date?.to) {
                it.date?.getLabelFrom(
                    showMonth = true,
                    canShowYear = false,
                )
            } else {
                it.date?.getLabel()
            }
            ).toString()
        var slotLabel = it.slots
            ?.filterNotNull()
            ?.sortedBy { s -> s.from }
            ?.joinToString(
                separator = ", ",
                transform = { s -> "${s.from.uiFormat()} - ${s.to.uiFormat()}" },
            ) ?: ""

        if (slotLabel.isNotBlank()) slotLabel = "\n$slotLabel"

        TextContentMR(
            labelAnnotatedString =
            if (it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING) {
                htmlStringResource(
                    id = R.string.store_detail_exceptional_opening,
                    dateLabel,
                    slotLabel,
                )
            } else {
                htmlStringResource(
                    R.string.store_detail_exceptional_closing,
                    dateLabel,
                    slotLabel,
                )
            },
            color = if (it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING) {
                ItmColors.positiveColor
            } else {
                ItmColors.warningColor
            },
        )
    }
}

@Composable
private fun LADFreeDeliveryRow(modifier: Modifier = Modifier, ladTimeSlot: NextTimeSlot) {
    NextTimeSlotRow(
        modifier = modifier,
        iconRes = ladTimeSlot.accessMode.toImageRes(),
    ) {
        FreeDelivery(
            modifier = Modifier
                .fillMaxWidth(),
            timeSlot = ladTimeSlot,
        )
    }
}

@Suppress("CyclomaticComplexMethod")
@Composable
private fun FreeDelivery(timeSlot: NextTimeSlot, modifier: Modifier = Modifier) {
    timeSlot.run {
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
                modifier = modifier,
            )
        }
    }
}
