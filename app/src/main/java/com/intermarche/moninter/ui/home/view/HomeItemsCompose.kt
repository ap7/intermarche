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
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import com.intermarche.moninter.ui.home.ConsumerPromotionProductUiDataState
import com.intermarche.moninter.ui.home.HomeUiState
import com.intermarche.moninter.ui.home.LoyaltyBalanceUiState
import com.intermarche.moninter.ui.home.LoyaltyPortugalUiState
import com.intermarche.moninter.ui.home.v3.homepromotion.HomeTileProspectusComposable
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.utils.highLightPromotionBackground
import kotlinx.coroutines.flow.StateFlow

private const val IMAGE_SCALE = 2.5f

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
    onClickPromotionProductBloc: (Boolean) -> Unit
) {
    val currentState = state.collectAsState()

    currentState.value.run {
        MonInterTheme {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ItmColors.blueGrey)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                orderInfo?.let {
                    LastOrderSection(
                        orderInfo = it,
                        onOrderClick = onOrderClick
                    )
                }

                StoreInformationView(
                    store = store,
                    ladTimeSlot = ladTimeSlot,
                    onClick = onClickStoreDetails,
                    onClickChangeStore = onClickChangeStore,
                    onClickTimeSlots = onClickTimeSlots
                )

                // Welcome message
                val welcomeMessage =
                    headerState.userName?.trim().orEmpty().let { name ->
                        "${stringResource(headerState.messagePrefixRes)} $name"
                    }
                Text(
                    style = ItmTextStyles.title2.copy(fontWeight = FontWeight.Normal),
                    modifier = Modifier
                        .padding(top = 16.dp, bottom = 8.dp)
                        .fillMaxWidth(),
                    text = welcomeMessage
                )

                if (CellProductRenderChooser.isPromotionProductBlocEnabled) {
                    consumerPromotionProductUiDataState?.let {
                        ConsumerPromotionProductBloc(
                            dataState = it,
                            onClickPromotionProductBloc = onClickPromotionProductBloc
                        )
                    }
                } else {
                    loyaltyState?.let { (loyaltyState, uiData, loyaltyPortugalUiState) ->
                        loyaltyState?.status?.let { status ->
                            when (status) {
                                LoyaltyState.Status.NO_LOYALTY, LoyaltyState.Status.NOT_CONNECTED -> {
                                    HomeLoyaltyNoCard {
                                        onClickNoLoyalty()
                                    }
                                }
                                LoyaltyState.Status.OK -> {
                                    uiData?.let {
                                        HomeLoyaltyVisitCounter(it) {
                                            onClickLoyatyOk()
                                        }
                                    }
                                    if (loyaltyPortugalUiState != null) {
                                        HomeLoyaltyPortugal(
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
                                onClickNoLoyalty()
                            }
                        }
                    }
                }
                HomeTileProspectusComposable(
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
fun HomeLoyaltyPortugal(loyaltyPortugalUiState: LoyaltyPortugalUiState, onClick: () -> Unit) {
    ItmLoyaltyTheme {
        ItmCard(
            modifier = Modifier.fillMaxWidth(),
            withElevation = false,
            containerColor = ItmColors.loyaltyColor,
            onClick = onClick
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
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
    dataState: ConsumerPromotionProductUiDataState,
    onClickPromotionProductBloc: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .height(intrinsicSize = IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ItmCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            withElevation = true,
            onClick = { onClickPromotionProductBloc.invoke(dataState.hasPromotions) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = 16.dp)
            ) {
                if (dataState.hasPromotions) {
                    Text(
                        text = dataState.highLightText,
                        style = ItmTextStyles.subtitleB,
                        modifier = Modifier
                            .highLightPromotionBackground(ItmColors.benefitColor)
                    )
                } else {
                    Column {
                        val highLightText = stringResource(id = R.string.home_high_light_message_disconnected_user)
                        val lines = highLightText.split("\n")

                        lines.forEach { line ->
                            Text(
                                text = line,
                                modifier = Modifier
                                    .highLightPromotionBackground(color = ItmColors.benefitColor),
                                style = ItmTextStyles.subtitleB
                            )
                        }
                    }
                }
                TextContentSR(
                    labelString = dataState.secondaryText
                )
            }
        }

        // This part should be process with an another tickets SHOP-4204
        ItmCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            containerColor = ItmColors.loyaltyColor,
            withElevation = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.home_no_loyalty_desc_bold_new_bloc),
                    color = ItmColors.white,
                    style = ItmTextStyles.subtitleB
                )
                TextContentSR(
                    labelString = stringResource(id = R.string.home_no_loyalty_desc_regular_new_bloc),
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

@Preview
@Composable
fun PreviewConsumerPromotionProductBloc() {
    val consumerPromotionProductUiFakeData =
        ConsumerPromotionProductUiDataState(
            highLightText = "Découvrir nos promotions",
            secondaryText = "sur une large sélection de produits",
        )
    ConsumerPromotionProductBloc(
        consumerPromotionProductUiFakeData
    ) {}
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
        listVisits = arrayListOf(),
    )

    HomeLoyaltyVisitCounter(visitDiscountInfosUIData) {}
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
        ),
    ) {
    }
}
