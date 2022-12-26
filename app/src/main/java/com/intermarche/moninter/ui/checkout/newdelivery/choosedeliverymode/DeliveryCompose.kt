package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterEnd
import androidx.compose.ui.Alignment.Companion.CenterStart
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.design_system.R as DSR
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.TextButtonS
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButtonBlack
import com.intermarche.moninter.ui.designsystem.atoms.TagPositive
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseDeliveryModeScreen(
    viewModel: ChooseDeliveryModeViewModel
) {
    Scaffold(
        topBar = {
            TopAppBarBack(
                onBack = viewModel::onClickBack,
                titleRes = R.string.delivery_mode_screen_title
            )
        },
        modifier = Modifier
            .fillMaxSize()

    ) { paddingValues ->
        val paddingModifier = Modifier.padding(paddingValues = paddingValues)
        Column(
            modifier = paddingModifier
                .fillMaxSize()
                .background(color = ItmColors.grey50)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = spacedBy(16.dp)
        ) {
            TextTitle1(
                labelRes = R.string.delivery_mode_title,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            )
            viewModel.deliveryModes.forEach { viewModel ->
                DeliveryModeCard(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun DeliveryModeCard(viewModel: DeliveryModeViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state.collectAsState()
    DeliveryModeCard(
        state = state.value,
        onClickSelect = viewModel::onClickSelect,
        onClickChangeUserAddress = (viewModel as? ShippingModeViewModel)?.let {
            it::onClickChangeUserAddress
        },
        modifier = modifier
    )
}

// Breakpoint at 360dp, minus Main column padding (16dp), minus Card inner padding (16dp)
private const val DELIVERY_MODE_CART_INNER_WIDTH_BREAKPOINT = 360 - 2 * 16 - 2 * 16

@Composable
private fun DeliveryModeCard(
    state: DeliveryModeUiState,
    onClickSelect: () -> Unit,
    onClickChangeUserAddress: (() -> Unit)?,
    modifier: Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .clip(shape = RoundedCornerShape(8.dp))
            .background(color = ItmColors.white)
            .padding(16.dp)
    ) {
        val showIcon = maxWidth >= DELIVERY_MODE_CART_INNER_WIDTH_BREAKPOINT.dp
        Column(modifier = Modifier.animateContentSize()) {
            Row(horizontalArrangement = spacedBy(12.dp)) {
                if (showIcon) {
                    Icon(
                        painterResource(state.iconRes),
                        contentDescription = "",
                        modifier = Modifier.size(40.dp),
                        tint = ItmColors.defaultTextColor
                    )
                }
                Column {
                    DeliveryModeMainContent(
                        state = state,
                        onClickChangeUserAddress = onClickChangeUserAddress
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ItmTextButtonBlack(
                            modifier = Modifier.align(CenterStart),
                            onClick = { expanded = !expanded },
                            labelRes = R.string.delivery_card_more_info_cta,
                            noMargins = true,
                            drawableEndRes = if (expanded)
                                DSR.drawable.ic_chevron_up
                            else
                                DSR.drawable.ic_chevron_down
                        )
                        ItmFilledButton(
                            labelRes = R.string.delivery_card_cta,
                            onClick = onClickSelect,
                            modifier = Modifier.align(CenterEnd)
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(16.dp))
                CardInfos(state = state)
            }
        }
    }
}

@Composable
private fun DeliveryModeMainContent(
    state: DeliveryModeUiState,
    onClickChangeUserAddress: (() -> Unit)?,
) {
    with(state) {
        TagOnRightOrBelowLayout(
            minHorizontalSpacing = 8.dp,
            verticalSpacing = 4.dp,
            leftContent = { TextTitle2(labelRes = titleRes) },
            rightContent = freeLabel?.let {
                {
                    TagPositive(
                        com.intermarche.moninter.ui.designsystem.utils.toString(
                            labelResData = it
                        )
                    )
                }
            }
        )
        Row(verticalAlignment = CenterVertically) {
            TextContentSR(
                labelString = deliveryAddress,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            onClickChangeUserAddress?.let {
                TextButtonS(
                    labelRes = R.string.delivery_card_change_address_cta,
                    onClick = it
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        TextContentMB(labelResData = timeslotsCountLabel)
        TextContentMR(labelResData = timeslotsStartLabel)
        TextContentMR(labelResData = timeslotsEndLabel)
    }
}

/*
 * Row layout, with right item aligned Right, when space is enough,
 * and Column, when horizontal space is missing.
 */
@Composable
private fun TagOnRightOrBelowLayout(
    modifier: Modifier = Modifier,
    minHorizontalSpacing: Dp = 0.dp,
    verticalSpacing: Dp = 0.dp,
    leftContent: @Composable () -> Unit,
    rightContent: (@Composable () -> Unit)?
) {
    if (rightContent == null) {
        leftContent()
    } else Layout(
        modifier = modifier,
        content = {
            leftContent()
            rightContent()
        }
    ) { measurables, constraints ->
        val placeableLeft = measurables.first().measure(constraints)
        val placeableRight = measurables.last().measure(constraints)

        if (
            (placeableLeft.width + placeableRight.width + minHorizontalSpacing.roundToPx())
            < constraints.maxWidth
        ) {
            val containerHeight = kotlin.math.max(placeableLeft.height, placeableRight.height)
            layout(constraints.maxWidth, containerHeight) {
                placeableLeft.place(0, (containerHeight - placeableLeft.height) / 2)
                placeableRight.place(
                    x = constraints.maxWidth - placeableRight.width,
                    y = (containerHeight - placeableRight.height) / 2
                )
            }
        } else {
            val containerHeight = (
                placeableLeft.height + placeableRight.height +
                    verticalSpacing.roundToPx()
                )
            layout(constraints.maxWidth, containerHeight) {
                placeableLeft.place(0, 0)
                placeableRight.place(0, placeableLeft.height + verticalSpacing.roundToPx())
            }
        }
    }
}

val driveDeliveryModeFixture = DeliveryModeUiState(
    accessMode = Store.AccessMode.DRIVE,
    iconRes = R.drawable.ic_drive_pieton,
    titleRes = R.string.delivery_card_title_shipping,
    deliveryAddress = "Intermarché Super Marseille",
    timeslotsCountLabel = quantityStringRes(R.plurals.delivery_card_timeslots_availables, 25, 25),
    timeslotsStartLabel = stringRes(R.string.delivery_card_timeslots_start, "aujourd'hui", "12h00"),
    timeslotsEndLabel = stringRes(R.string.delivery_card_timeslots_end, "vendredi 28 décembre", "20h00"),
    freeLabel = LabelHolder.StringData("Offerte dès 150 € d'achats"),
    infos = DriveCardInfosUiState(
        minAmount = stringRes(R.string.delivery_card_infos_conditions_no_min_amount),
        paymentModes = emptyList(),
        deliveryAmount = PricingDetailRowUiState(
            label = stringRes(R.string.delivery_card_drives_pricing),
            amount = stringRes(R.string.given_fee),
            amountColor = ItmColors.positiveColor
        )
    )
)

@Composable
@Preview
fun DeliveryModeCardPreview() {
    MonInterTheme {
        Column(verticalArrangement = spacedBy(16.dp)) {

            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(360.dp)
            )
            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(328.dp)
            )
            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(300.dp)
            )
        }
    }
}
