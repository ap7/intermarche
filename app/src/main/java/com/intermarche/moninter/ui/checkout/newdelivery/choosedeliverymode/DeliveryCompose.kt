package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.cart.MessageWithMoreInfoUiState
import com.intermarche.moninter.ui.checkout.delivery.rectifyaddress.RectifyAddressDialog
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.cumbersomeitems.CumbersomeItems
import com.intermarche.moninter.ui.designsystem.TextButtonS
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButtonBlack
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.atoms.TagLightenPositive
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateFromModel
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.showMoreInfosOnClick
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.designsystem.utils.toString
import com.intermarche.moninter.ui.designsystem.warningUnderline
import com.intermarche.moninter.ui.utils.ItmSnackbarHost
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import com.intermarche.moninter.design_system.R as DSR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseDeliveryModeScreen(
    viewModel: ChooseDeliveryModeViewModel,
    snackbarData: Flow<SnackBarComposeDataHolder>,
) {
    Scaffold(
        topBar = {
            TopAppBarBack(
                onBack = viewModel::onClickBack,
                titleRes = R.string.delivery_mode_screen_title,
            )
        },
        snackbarHost = { ItmSnackbarHost(snackbarData) },
        modifier = Modifier.fillMaxSize(),

    ) { paddingValues ->
        ChooseDeliveryModeContent(
            viewModel = viewModel,
            modifier = Modifier.padding(paddingValues = paddingValues),
        )
    }
}

@Composable
fun ChooseDeliveryModeContent(
    viewModel: ChooseDeliveryModeViewModel,
    modifier: Modifier,
) {
    val uiState = viewModel.state.collectAsStateWithLifecycle().value
    when {
        uiState.isLoading ->
            ItmLoaderLarge(modifier = modifier, withContaner = true)
        uiState.emptyState != null ->
            EmptyStateFromModel(modifier = modifier, emptyStateModel = uiState.emptyState)
        else ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(color = ItmColors.blueGrey)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = spacedBy(16.dp),
            ) {
                TextTitle1(
                    labelRes = R.string.delivery_mode_title,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                )

                viewModel.deliveryModes.forEach { viewModel ->
                    DeliveryModeCard(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
    }
}

@Composable
fun DeliveryModeCard(viewModel: DeliveryModeViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state.collectAsStateWithLifecycle()

    val shippingModeViewModel = viewModel as? ShippingModeViewModel

    shippingModeViewModel?.let {
        RectifyAddressDialog(it.rectifyAddressViewModel)
    }

    (viewModel as? Drive24ModeViewModel)?.let {
        CumbersomeItems(it.cumbersomeProductsDialogViewModel)
    }

    DeliveryModeCard(
        state = state.value,
        onClickSelect = viewModel::onClickSelect,
        onClickChangeUserAddress = shippingModeViewModel?.let {
            it::onClickChangeUserAddress
        },
        modifier = modifier,
    )
}

// Breakpoint at 360dp, minus Main column padding (16dp), minus Card inner padding (16dp)
private const val DELIVERY_MODE_CART_INNER_WIDTH_BREAKPOINT = 360 - 2 * 16 - 2 * 16

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DeliveryModeCard(
    state: DeliveryModeUiState,
    onClickSelect: () -> Unit,
    onClickChangeUserAddress: (() -> Unit)?,
    modifier: Modifier,
) {
    val scope = rememberCoroutineScope()
    val autoScroller = remember { BringIntoViewRequester() }
    var expanded by remember { mutableStateOf(false) }

    ItmCard(
        modifier = modifier.bringIntoViewRequester(autoScroller),
        withElevation = !(state.error?.isBlocking == true),
        containerColor = if (state.error?.isBlocking == true) ItmColors.grey100 else ItmColors.white,
    ) {
        BoxWithConstraints(modifier = Modifier.padding(16.dp)) {
            val showIcon = maxWidth > DELIVERY_MODE_CART_INNER_WIDTH_BREAKPOINT.dp
            Column(
                modifier = Modifier.animateContentSize(
                    finishedListener = { initialValue, targetValue ->
                        if (initialValue.height < targetValue.height) {
                            scope.launch {
                                autoScroller.bringIntoView()
                            }
                        }
                    },
                ),
            ) {
                Row(horizontalArrangement = spacedBy(12.dp)) {
                    if (showIcon) {
                        Icon(
                            painterResource(state.iconRes),
                            contentDescription = "",
                            modifier = Modifier.size(40.dp),
                            tint = ItmColors.defaultTextColor,
                        )
                    }
                    DeliveryModeContent(
                        state = state,
                        expanded = expanded,
                        onClickExpand = { expanded = !expanded },
                        onClickSelect = onClickSelect,
                        onClickChangeUserAddress = onClickChangeUserAddress,
                    )
                }

                if (expanded) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CardInfos(state = state.infos)
                }
            }
        }
    }
}

@Composable
private fun DeliveryModeContent(
    state: DeliveryModeUiState,
    expanded: Boolean,
    onClickExpand: () -> Unit,
    onClickSelect: () -> Unit,
    onClickChangeUserAddress: (() -> Unit)?,
) {
    Column {
        ResponsiveLeftRightContentLayout(
            minHorizontalSpacing = 8.dp,
            verticalSpacing = 4.dp,
            leftContent = { TextTitle2(labelRes = state.titleRes) },
            rightContent = state.freeLabel?.let {
                {
                    TagLightenPositive(
                        toString(labelResData = it.message),
                        hasMoreInfos = true,
                        modifier = Modifier.showMoreInfosOnClick(
                            activated = true,
                            title = it.moreInfosTitle,
                            message = it.moreInfosMessage,
                        ),
                    )
                }
            },
        )

        when {
            state.error == null ->
                DeliveryModeMainContent(
                    state = state,
                    onClickChangeUserAddress = onClickChangeUserAddress,
                )
            state.error.isAddressError ->
                DeliveryModeAddressErrorContent(
                    state = state.error,
                    modifier = Modifier.let {
                        if (state.freeLabel != null) it.padding(top = 8.dp) else it
                    },
                )
            else ->
                DeliveryModeErrorContent(state = state.error)
        }
        Spacer(Modifier.height(16.dp))

        if (state.error?.isBlocking != true) {
            ResponsiveLeftRightContentLayout(
                minHorizontalSpacing = 8.dp,
                verticalSpacing = 8.dp,
                leftContent = {
                    ItmTextButtonBlack(
                        onClick = onClickExpand,
                        labelRes = R.string.delivery_card_more_info_cta,
                        noMargins = true,
                        drawableEndRes = if (expanded) {
                            DSR.drawable.ic_chevron_up
                        } else {
                            DSR.drawable.ic_chevron_down
                        },
                    )
                },
                alternateLeftContents = listOf(
                    {
                        ItmTextButtonBlack(
                            onClick = onClickExpand,
                            labelRes = R.string.delivery_card_more_info_cta_narrow,
                            noMargins = true,
                            drawableEndRes = if (expanded) {
                                DSR.drawable.ic_chevron_up
                            } else {
                                DSR.drawable.ic_chevron_down
                            },
                        )
                    },
                    { Spacer(Modifier) },
                ),
                rightContent = {
                    state.error?.let {
                        SecondaryOutlinedButtonBlack(
                            label = com.intermarche.moninter.ui.designsystem.utils.toString(
                                labelRes = it.cta,
                            ),
                            onClick = onClickSelect,
                        )
                    } ?: run {
                        ItmFilledButton(
                            labelRes = R.string.delivery_card_cta,
                            onClick = onClickSelect,
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun DeliveryModeMainContent(
    state: DeliveryModeUiState,
    onClickChangeUserAddress: (() -> Unit)?,
) {
    with(state) {
        Row(verticalAlignment = CenterVertically) {
            TextContentSR(
                labelString = deliveryAddress,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            onClickChangeUserAddress?.let {
                TextButtonS(
                    labelRes = R.string.checkout_change_address_cta,
                    onClick = it,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        TextContentMB(labelResData = timeslotsCountLabel)
        TextContentMR(labelResData = timeslotsStartLabel)
        TextContentMR(labelResData = timeslotsEndLabel)
    }
}

@Composable
private fun DeliveryModeErrorContent(
    state: DeliveryModeErrorUiState,
) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(horizontalArrangement = spacedBy(4.dp)) {
            Icon(
                painterResource(id = DSR.drawable.ic_information_system),
                contentDescription = null,
                tint = ItmColors.warningColor,
                modifier = Modifier.padding(top = 2.dp).size(16.dp),
            )
            TextContentMSB(
                labelResData = state.title,
                color = ItmColors.warningColor,
            )
        }
        TextContentMR(labelResData = state.message)
    }
}

@Composable
private fun DeliveryModeAddressErrorContent(
    state: DeliveryModeErrorUiState,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = spacedBy(2.dp),
    ) {
        if (!state.isAddressRectificationError) {
            Icon(
                painterResource(id = R.drawable.ic_location_warning),
                contentDescription = null,
                tint = ItmColors.warningColor,
                modifier = Modifier.size(16.dp),
            )
        }

        TextContentSR(
            labelResData = state.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.warningUnderline(),
        )
    }
    Spacer(Modifier.height(12.dp))
    TextContentMR(labelResData = state.message)
}

/*
 * Row layout, with right item aligned Right, when space is enough,
 * and Column, when horizontal space is missing.
 */
@Composable
private fun ResponsiveLeftRightContentLayout(
    modifier: Modifier = Modifier,
    minHorizontalSpacing: Dp = 0.dp,
    verticalSpacing: Dp = 0.dp,
    leftContent: @Composable () -> Unit,
    alternateLeftContents: List<(@Composable () -> Unit)> = emptyList(),
    rightContent: (@Composable () -> Unit)?,
) {
    if (rightContent == null) {
        leftContent()
    } else {
        Layout(
            modifier = modifier,
            content = {
                leftContent()
                rightContent()
                alternateLeftContents.forEach { it() }
            },
        ) { measurables, constraints ->
            val placeableLeft = measurables.first().measure(constraints)
            val placeableRight = measurables[1].measure(constraints)

            val placeableLefts = mutableListOf(placeableLeft)
            placeableLefts.addAll(
                measurables.subList(fromIndex = 2, toIndex = measurables.size)
                    .map { it.measure(constraints) },
            )

            placeableLefts.firstOrNull { placeableLeft ->
                (
                    placeableLeft.width + placeableRight.width + minHorizontalSpacing.roundToPx()
                    ) < constraints.maxWidth
            }?.let { placeableLeft ->
                val containerHeight = kotlin.math.max(placeableLeft.height, placeableRight.height)
                layout(constraints.maxWidth, containerHeight) {
                    placeableLeft.place(0, (containerHeight - placeableLeft.height) / 2)
                    placeableRight.place(
                        x = constraints.maxWidth - placeableRight.width,
                        y = (containerHeight - placeableRight.height) / 2,
                    )
                }
            } ?: run {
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
}

val driveDeliveryModeFixture = DeliveryModeUiState(
    accessMode = Store.AccessMode.DRIVE,
    iconRes = R.drawable.ic_drive_pieton,
    titleRes = R.string.delivery_card_title_shipping,
    deliveryAddress = "Centre Commercial Villevert 6030 Senlis",
    timeslotsCountLabel = quantityStringRes(R.plurals.delivery_card_timeslots_availables, 25, 25),
    timeslotsStartLabel = stringRes(R.string.delivery_card_timeslots_start, "aujourd'hui", "12h00"),
    timeslotsEndLabel = stringRes(R.string.delivery_card_timeslots_end, "vendredi 28 décembre", "20h00"),
    freeLabel =
    MessageWithMoreInfoUiState(
        message = LabelHolder.StringData("Offerte dès 150 € d'achats"),
        moreInfosTitle = stringRes(R.string.delivery_card_shipping_offered_more_info_title),
        moreInfosMessage = stringRes(R.string.delivery_card_shipping_offered_more_info_message),
    ),
    infos = mockDeliveryInfoShipping,
    error = null,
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
                modifier = Modifier.width(360.dp),
            )
            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(328.dp),
            )
            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(300.dp),
            )
        }
    }
}

@Composable
@Preview
fun DeliveryModeCardErrorPreview() {
    MonInterTheme {
        Column(verticalArrangement = spacedBy(16.dp)) {
            DeliveryModeCard(
                state = driveDeliveryModeFixture.copy(
                    error = DeliveryModeErrorUiState(
                        title = LabelHolder.StringData("Minimum de commande 40 €"),
                        message = LabelHolder.StringData(
                            "Plus que X,XX € d’achats de produits Intermarché pour" +
                                " profiter du Drive Piéton.",
                        ),
                        cta = R.string.delivery_card_error_cta_continue_shopping,
                        isBlocking = false,
                    ),
                ),
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(360.dp),
            )

            DeliveryModeCard(
                state = driveDeliveryModeFixture.copy(
                    error = DeliveryModeErrorUiState(
                        title = LabelHolder.StringData("Minimum de commande 40 €"),
                        message = LabelHolder.StringData(
                            "Plus que X,XX € d’achats de produits Intermarché pour " +
                                "profiter du Drive Piéton.",
                        ),
                        cta = R.string.delivery_card_error_cta_continue_shopping,
                        isBlocking = false,
                    ),
                ),
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(328.dp),
            )
            DeliveryModeCard(
                state = driveDeliveryModeFixture.copy(
                    error = DeliveryModeErrorUiState(
                        title = LabelHolder.StringData("Adresse de livraison non renseignée"),
                        message = LabelHolder.StringData("Veuillez utiliser un autre mode de livraison."),
                        cta = R.string.delivery_card_cta,
                        isBlocking = true,
                    ),
                ),
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(328.dp),
            )
        }
    }
}
