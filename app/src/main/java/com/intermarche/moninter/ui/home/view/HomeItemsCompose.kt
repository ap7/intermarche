package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.account.management.discount.HomeLoyaltyNoCard
import com.intermarche.moninter.ui.account.management.discount.HomeLoyaltyVisitCounter
import com.intermarche.moninter.ui.account.management.discount.MaxVisitBonus
import com.intermarche.moninter.ui.account.management.discount.MaxVisitNumber
import com.intermarche.moninter.ui.account.management.discount.VisitDiscountUIData
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmLoyaltyTheme
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.home.ConsumerPromotionBlocLoyaltyState
import com.intermarche.moninter.ui.home.ConsumerPromotionProductUiDataState
import com.intermarche.moninter.ui.home.HomeUiState
import com.intermarche.moninter.ui.home.LoyaltyBalanceUiState
import com.intermarche.moninter.ui.home.LoyaltyPortugalUiState
import com.intermarche.moninter.ui.home.LoyaltyType
import com.intermarche.moninter.ui.home.PromotionType
import com.intermarche.moninter.ui.home.v3.homepromotion.HomeTileProspectusComposable
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.utils.highLightPromotionBackground
import kotlinx.coroutines.flow.StateFlow

private const val IMAGE_SCALE = 2.5f
val HOME_HORIZONTAL_PADDING = 16.dp
private val HOME_GRADIENT_BG_OVERLAY_SIZE = 128.dp

@Composable
@Suppress("ComplexMethod", "LongParameterList")
fun StoreAndLastOrderCompose(
    state: StateFlow<HomeUiState>,
    onOrderClick: (OrderPlaced) -> Unit,
    onClickStoreDetails: () -> Unit,
    onClickChangeStore: () -> Unit,
    onClickTimeSlots: () -> Unit,
    onClickNoLoyalty: () -> Unit,
    onClickLoyatyOk: () -> Unit,
    onProspectusRedirection: () -> Unit,
    onClickPromotionProductBloc: (PromotionType) -> Unit,
    onClickLoyaltyBenefitsBloc: (LoyaltyType) -> Unit,
    onReceiptClick: () -> Unit = {}
) {
    val currentState = state.collectAsStateWithLifecycle()

    currentState.value.run {
        MonInterTheme {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ItmColors.blueGrey)
                    .drawWithCache {
                        val gradientHeight = HOME_GRADIENT_BG_OVERLAY_SIZE.toPx()
                        val gradient = Brush.verticalGradient(
                            colors = listOf(ItmColors.white, Color.Transparent),
                            endY = gradientHeight
                        )
                        onDrawBehind {
                            drawRect(
                                brush = gradient,
                                size = Size(
                                    width = size.width,
                                    height = gradientHeight
                                )
                            )
                        }
                    }
                    .padding(vertical = DP_16),
                verticalArrangement = Arrangement.spacedBy(HOME_HORIZONTAL_PADDING)
            ) {
                // Welcome message
                val welcomeMessage =
                    "${stringResource(headerState.messagePrefixRes)} ${headerState.userName}".trim()
                Text(
                    style = ItmTextStyles.subtitleR,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HOME_HORIZONTAL_PADDING),
                    text = welcomeMessage,
                    textAlign = TextAlign.Center
                )

                if (showReceipt) {
                    ReceiptHomePageBlocCompose(
                        Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING), onClick = onReceiptClick
                    )
                }
                orderInfo?.let {
                    LastOrderSection(
                        modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                        orderInfo = it,
                        onOrderClick = onOrderClick
                    )
                }

                StoreInformationView(
                    modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                    store = store,
                    ladTimeSlot = ladTimeSlot,
                    onClick = onClickStoreDetails,
                    onClickChangeStore = onClickChangeStore,
                    onClickTimeSlots = onClickTimeSlots
                )
                if (CellProductRenderChooser.isPromotionProductBlocEnabled) {
                    consumerPromotionProductUiDataState?.let {
                        ConsumerPromotionProductBloc(
                            modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                            dataState = consumerPromotionProductUiDataState,
                            consumerPromotionBlocLoyaltyState = consumerPromotionBlocLoyaltyState,
                            onClickPromotionProductBloc = onClickPromotionProductBloc,
                            onClickLoyaltyBenefitsBloc = onClickLoyaltyBenefitsBloc
                        )
                    }
                } else {
                    loyaltyState?.let { (loyaltyState, uiData, loyaltyPortugalUiState) ->
                        loyaltyState?.status?.let { status ->
                            when (status) {
                                LoyaltyState.Status.NO_LOYALTY, LoyaltyState.Status.NOT_CONNECTED -> {
                                    HomeLoyaltyNoCard {
                                        Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING)
                                        onClickNoLoyalty()
                                    }
                                }
                                LoyaltyState.Status.OK -> {
                                    uiData?.let {
                                        HomeLoyaltyVisitCounter(
                                            modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                                            uiData = it
                                        ) {
                                            onClickLoyatyOk()
                                        }
                                    }
                                    if (loyaltyPortugalUiState != null) {
                                        HomeLoyaltyPortugal(
                                            modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                                            loyaltyPortugalUiState =
                                            loyaltyPortugalUiState
                                        ) {
                                            onClickLoyatyOk()
                                        }
                                    }
                                }
                                else -> {
                                    // Display nothing
                                }
                            }
                        } ?: kotlin.run {
                            HomeLoyaltyNoCard {
                                Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING)
                                onClickNoLoyalty()
                            }
                        }
                    }
                }
                HomeTileProspectusComposable(
                    modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                    onProspectusRedirection = onProspectusRedirection
                )
            }
        }
    }
}

@Composable
fun LoyaltyBalanceItem(loyaltyBalanceUiState: LoyaltyBalanceUiState) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = loyaltyBalanceUiState.description,
            style = ItmTextStyles.contentSR
        )
        Text(
            text = loyaltyBalanceUiState.balance,
            style = ItmTextStyles.contentSB
        )
    }
}

@Composable
fun HomeLoyaltyPortugal(
    modifier: Modifier = Modifier,
    loyaltyPortugalUiState: LoyaltyPortugalUiState,
    onClick: () -> Unit
) {
    ItmLoyaltyTheme {
        ItmCard(
            modifier = modifier.fillMaxWidth(),
            withElevation = false,
            containerColor = ItmColors.loyaltyColor,
            onClick = onClick
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(HOME_HORIZONTAL_PADDING)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_fid_card),
                        contentDescription = "",
                        Modifier.width(width = 40.dp)
                    )
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.loyalty_balance_title),
                            style = ItmTextStyles.subtitleB
                        )
                        LoyaltyBalanceItem(loyaltyPortugalUiState.mainBalanceUiState)
                    }
                }
                if (loyaltyPortugalUiState.loyaltyBalancesUiState.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = ItmColors.white)
                    Spacer(modifier = Modifier.height(16.dp))

                    loyaltyPortugalUiState.loyaltyBalancesUiState.forEachIndexed { index, loyaltyBalanceUiState ->
                        LoyaltyBalanceItem(loyaltyBalanceUiState)
                        if (index != loyaltyPortugalUiState.loyaltyBalancesUiState.lastIndex) {
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConsumerPromotionProductBloc(
    modifier: Modifier = Modifier,
    dataState: ConsumerPromotionProductUiDataState,
    consumerPromotionBlocLoyaltyState: ConsumerPromotionBlocLoyaltyState,
    onClickPromotionProductBloc: (PromotionType) -> Unit,
    onClickLoyaltyBenefitsBloc: (LoyaltyType) -> Unit
) {
    Row(
        modifier = modifier
            .height(intrinsicSize = IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(HOME_HORIZONTAL_PADDING)
    ) {
        ItmCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            withElevation = true,
            onClick = { onClickPromotionProductBloc.invoke(dataState.blocType) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = HOME_HORIZONTAL_PADDING)
            ) {
                HighLightText(highLightText = dataState.highLightText)
                TextContentSR(
                    labelString = dataState.secondaryText
                )
            }
        }

        // Fid Card
        ItmCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            containerColor = if (consumerPromotionBlocLoyaltyState.loyaltyType == LoyaltyType.WITH_LOYALTY_CARD) {
                null
            } else {
                ItmColors.loyaltyColor
            },
            withElevation = true,
            onClick = { onClickLoyaltyBenefitsBloc.invoke(consumerPromotionBlocLoyaltyState.loyaltyType) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                if (consumerPromotionBlocLoyaltyState.loyaltyType == LoyaltyType.WITH_LOYALTY_CARD) {
                    Text(
                        text = stringResource(id = R.string.home_high_light_message_connected_user_fid),
                        style = ItmTextStyles.subtitleB
                    )
                    TextContentSR(
                        labelString = LocalContext.current.getString(
                            R.string.home_secondary_message_connected_user_fid,
                            consumerPromotionBlocLoyaltyState.blocLoyaltySecondaryText
                        )
                    )
                    Text(
                        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                        text = consumerPromotionBlocLoyaltyState.blocLoyaltyHighLightText,
                        style = ItmTextStyles.title2,
                        color = ItmColors.positiveColor
                    )
                } else {
                    Text(
                        text = consumerPromotionBlocLoyaltyState.blocLoyaltyHighLightText,
                        color = ItmColors.white,
                        style = ItmTextStyles.subtitleB
                    )
                    TextContentSR(
                        labelString = consumerPromotionBlocLoyaltyState.blocLoyaltySecondaryText,
                        color = ItmColors.white
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Image(
                        painter = painterResource(R.drawable.img_fid_card_home_v2),
                        contentDescription = null,
                        modifier = Modifier
                            .height(32.dp)
                            .align(Alignment.CenterHorizontally)
                            .scale(IMAGE_SCALE)
                    )
                }
            }
        }
    }
}

@Composable
private fun HighLightText(modifier: Modifier = Modifier, highLightText: String) {
    val lines = highLightText.split("\n")
    lines.forEach { line ->
        Text(
            text = line,
            modifier = modifier
                .highLightPromotionBackground(color = ItmColors.benefitColor),
            style = ItmTextStyles.subtitleB
        )
    }
}

@Preview
@Composable
fun PreviewConsumerPromotionProductBloc() {
    val consumerPromotionProductUiFakeData =
        ConsumerPromotionProductUiDataState(
            highLightText = "Découvrir nos promotions",
            secondaryText = "sur une large sélection de produits",
            blocType = PromotionType.WITHOUT_PROMOTION
        )
    val consumerLoyaltyUiFakeData =
        ConsumerPromotionBlocLoyaltyState(
            blocLoyaltyHighLightText = "Profitez des avantages fidélité",
            blocLoyaltySecondaryText = "en activant la carte gratuite",
            loyaltyType = LoyaltyType.WITHOUT_LOYALTY_CARD
        )

    ConsumerPromotionProductBloc(
        Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
        consumerPromotionProductUiFakeData,
        consumerLoyaltyUiFakeData,
        {},
        {}
    )
}

@Preview
@Composable
fun PreviewHomeLoyatyNoCard() {
    HomeLoyaltyNoCard {}
}

@Preview
@Composable
fun PreviewHomeLoyaltyVisitCounter() {
    val visitDiscountInfosUIData = VisitDiscountUIData(
        month = 7,
        currentVisits = 7,
        maxVisit = MaxVisitNumber,
        maxVisitBonus = MaxVisitBonus,
        remainingOrderOnline = 3,
        remainingVisitStore = 4,
        listVisits = arrayListOf()
    )

    HomeLoyaltyVisitCounter(Modifier.padding(horizontal = 16.dp), visitDiscountInfosUIData) {}
}

@Preview
@Composable
fun PreviewPortugalLoyaty() {
    HomeLoyaltyPortugal(
        loyaltyPortugalUiState = LoyaltyPortugalUiState(
            mainBalanceUiState = LoyaltyBalanceUiState(
                "Saldo disponivel",
                "1,32 $",
            ),
            listOf(
                LoyaltyBalanceUiState("Disponível loja de 18/03/2023 a 19/03/2023", "12,0 $"),
                LoyaltyBalanceUiState("Disponível loja de 17/03/2023 a 11/03/2023", "13,0 $"),
            ),
        )
    ) {
    }
}
