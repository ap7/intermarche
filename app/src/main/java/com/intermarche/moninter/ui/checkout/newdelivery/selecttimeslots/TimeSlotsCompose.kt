package com.intermarche.moninter.ui.checkout.newdelivery.selecttimeslots

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumTouchTargetEnforcement
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.designsystem.TextButtonS
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.TagDisabled
import com.intermarche.moninter.ui.designsystem.atoms.TagLightenInformation
import com.intermarche.moninter.ui.designsystem.atoms.TagLightenPositive
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectTimeSlotsScreen(
    viewModel: SelectTimeSlotsViewModel,
) {
    val state: TimeSlotsUiState = viewModel.state.collectAsStateWithLifecycle().value
    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(ItmColors.white)) {
                TopAppBarBack(
                    onBack = viewModel::onClickBack,
                    titleRes = state.screenTitle,
                )
                state.shippingAddress?.let {
                    ShippingAddressHeader(
                        shippingAddress = it,
                        onClickChange = viewModel::onClickChangeShippingAddress,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ItmColors.blueGrey)
                .padding(paddingValues),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = spacedBy(16.dp),
            ) {
                item {
                    TextTitle1(
                        labelRes = state.title,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                var firstDayCard = true

                items(state.days) { day ->
                    if (day.full) {
                        DayFull(
                            state = day,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Day(
                            state = day,
                            accessMode = state.accessMode,
                            modifier = Modifier.fillMaxWidth(),
                            onClickTimeSlot = viewModel::onClickTimeSlot,
                            initialExpandedState = firstDayCard,
                            onDeliveryLegalNoticeClick = { viewModel.showLegalNoticeDialog() },
                        )
                        firstDayCard = false
                    }
                }
            }

            AnimatedVisibility(
                visible = state.shouldShowLegalNoticeDialog,
                modifier = Modifier
                    .wrapContentSize()
                    .align(Alignment.Center),
            ) {
                ItmDialog(
                    error = DialogUIState(
                        titleRes = R.string.delivery_shipping_legal_notice_dialog_title,
                        messageRes = R.string.delivery_shipping_legal_notice_dialog_desc,
                        primaryActionLabelRes = R.string.ok,
                        primaryAction = { viewModel.hideLegalNoticeDialog() },
                    ),
                )
            }
        }
    }
}

@Composable
private fun ShippingAddressHeader(
    shippingAddress: String,
    onClickChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(bottom = 2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            TextContentSR(
                labelRes = R.string.timeslots_shipping_header_address_subtile,
                color = ItmColors.grey600,
            )
            TextContentMR(
                labelString = shippingAddress,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(21.dp),
            )
            Spacer(modifier.height(13.dp))
        }

        TextButtonS(
            labelRes = R.string.checkout_change_address_cta,
            onClick = onClickChange,
            modifier = Modifier.height(48.dp),
        )
    }
}

@Composable
private fun DayFull(
    state: DayUiState,
    modifier: Modifier = Modifier,
) {
    ItmCard(
        modifier = modifier,
        containerColor = ItmColors.outline,
        withElevation = false,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(ItmColors.outline)
                .padding(16.dp),
        ) {
            TextContentMB(
                labelString = state.label,
                color = ItmColors.grey500,
                modifier = Modifier.weight(1f),
            )
            TagDisabled(stringResource(R.string.timeslots_full))
        }
    }
}

@Composable
fun Day(
    state: DayUiState,
    accessMode: Store.AccessMode,
    modifier: Modifier = Modifier,
    onClickTimeSlot: (Int) -> Unit,
    initialExpandedState: Boolean = false,
    onDeliveryLegalNoticeClick: (() -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    ItmCard(modifier = modifier, withElevation = true) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { expanded = !expanded },
                )
                .animateContentSize(),
            horizontalArrangement = spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextContentMB(
                labelString = state.label,
                modifier = Modifier.weight(1f),
            )
            state.remainingSlots?.let {
                TextContentMR(
                    labelResData = it,
                    color = ItmColors.warningColor,
                )
            }
            Icon(
                painterResource(
                    if (expanded) {
                        com.intermarche.moninter.design_system.R.drawable.ic_chevron_up
                    } else {
                        com.intermarche.moninter.design_system.R.drawable.ic_chevron_down
                    },
                ),
                null,
                modifier = Modifier.size(24.dp),
            )
        }
        if (expanded) {
            DayExpandedContent(
                accessMode = accessMode,
                state = state,
                onClickTimeSlot = onClickTimeSlot,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                onDeliveryLegalNoticeClick = onDeliveryLegalNoticeClick,
            )
        }
        LaunchedEffect(initialExpandedState) {
            // Apply initialExpandedState after first composition to play the expand animation.
            expanded = initialExpandedState
        }
    }
}

private const val DRIVE_COLUMNS_COUNT = 3
private const val SHIPPING_COLUMNS_COUNT = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayExpandedContent(
    accessMode: Store.AccessMode,
    state: DayUiState,
    onClickTimeSlot: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onDeliveryLegalNoticeClick: (() -> Unit)? = null,
) {
    CompositionLocalProvider(LocalMinimumTouchTargetEnforcement provides false) {
        if (accessMode == Store.AccessMode.DRIVE24) {
            Column(
                verticalArrangement = spacedBy(16.dp),
                modifier = modifier.fillMaxWidth(),
            ) {
                state.timeSlots.forEach {
                    TimeSlotDrive24(
                        state = it,
                        onClickTimeSlot = onClickTimeSlot,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Grid(
                items = state.timeSlots,
                itemComposable = if (accessMode == Store.AccessMode.SHIPPING) {
                    { t, m ->
                        TimeSlotShipping(t, onClickTimeSlot, m)
                    }
                } else {
                    { t, m -> TimeSlotDrive(t, onClickTimeSlot, m) }
                },
                columnCount = if (accessMode == Store.AccessMode.SHIPPING) {
                    SHIPPING_COLUMNS_COUNT
                } else {
                    DRIVE_COLUMNS_COUNT
                },
                modifier = modifier.fillMaxWidth(),
                accessMode = accessMode,
                onDeliveryLegalNoticeClick = onDeliveryLegalNoticeClick,
            )
        }
    }
}

@SuppressWarnings("UnusedPrivateMember")
@Composable
private fun <T> Grid(
    items: List<T>,
    itemComposable: @Composable (T, Modifier) -> Unit,
    columnCount: Int,
    modifier: Modifier = Modifier,
    accessMode: Store.AccessMode,
    onDeliveryLegalNoticeClick: (() -> Unit)? = null,
) {
    val itemsByRows = items
        .foldIndexed(mutableListOf<MutableList<T?>>()) { index, acc, item ->
            if (index % columnCount == 0) {
                acc.add(mutableListOf(item))
            } else {
                acc.last().add(item)
            }
            acc
        }

    val lastRow = itemsByRows.last()
    for (i in lastRow.size until columnCount) {
        lastRow.add(null)
    }

    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(16.dp),
    ) {
        itemsByRows.forEach { itemsRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = spacedBy(16.dp),
            ) {
                itemsRow.forEach { item ->
                    if (item == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        itemComposable(item, Modifier.weight(1f))
                    }
                }
            }
        }
        if (accessMode == Store.AccessMode.SHIPPING) {
            DeliveryLegalNotice(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDeliveryLegalNoticeClick?.invoke()
                    },
            )
        }
    }
}

@Composable
private fun DeliveryLegalNotice(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start,
    ) {
        TextContentSR(labelRes = R.string.delivery_shipping_legal_notice_first)
        Row(
            modifier = Modifier.wrapContentWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextContentSR(
                labelRes = R.string.delivery_shipping_legal_notice_second,
                modifier = Modifier.padding(end = 4.dp),
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_information_filled),
                contentDescription = "MoreInfo",
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeSlotCard(
    available: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val containerColor = if (available) ItmColors.white else ItmColors.grey50
    val outlineColor = if (available) ItmColors.defaultTextColor else ItmColors.grey50

    OutlinedCard(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, color = outlineColor),
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        content = content,
    )
}

@Composable
private fun TimeSlotDrive(
    state: TimeSlotUiState,
    onClickTimeSlot: (Int) -> Unit,
    modifier: Modifier,
) {
    TimeSlotCard(
        available = state.available,
        onClick = { onClickTimeSlot(state.id) },
        modifier = modifier,
    ) {
        Text(
            text = toAnnotatedString(labelResData = state.label),
            fontFamily = opensansFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = if (state.available) ItmColors.defaultTextColor else ItmColors.grey300,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
        )
    }
}

@Composable
private fun TimeSlotShipping(
    state: TimeSlotUiState,
    onClickTimeSlot: (Int) -> Unit,
    modifier: Modifier,
) {
    TimeSlotCard(
        available = state.available,
        onClick = { onClickTimeSlot(state.id) },
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            TextContentMR(
                labelResData = state.label,
                color = if (state.available) ItmColors.defaultTextColor else ItmColors.grey300,
            )
            when {
                !state.available -> TagDisabled(stringResource(R.string.timeslots_full))
                state.offered -> TagLightenPositive(stringResource(R.string.timeslots_offered))
                else -> TagLightenInformation(toString(labelResData = state.cost))
            }
        }
    }
}

@Composable
private fun TimeSlotDrive24(
    state: TimeSlotUiState,
    onClickTimeSlot: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    TimeSlotCard(
        available = state.available,
        onClick = { onClickTimeSlot(state.id) },
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            TextContentMR(
                labelResData = state.label,
                color = if (state.available) ItmColors.defaultTextColor else ItmColors.grey300,
                textAlign = TextAlign.Center,
            )
            state.cost?.let {
                if (!state.available) {
                    TagDisabled(stringResource(R.string.timeslots_full))
                } else {
                    TagLightenInformation(toString(labelResData = it))
                }
            }
        }
    }
}
