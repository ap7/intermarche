package com.intermarche.moninter.ui.home.view.bloc

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.BLOC_LOYALTY
import com.intermarche.moninter.core.analytics.ConsumerLoyaltyCardType.WITHOUT_LOYALTY_CARD
import com.intermarche.moninter.core.analytics.ConsumerLoyaltyCardType.WITH_LOYALTY_CARD
import com.intermarche.moninter.core.analytics.SCREEN_IMPRESSION_BLOC_HOME_RECEIPT
import com.intermarche.moninter.tools.analytics.LocalTagManager
import com.intermarche.moninter.tools.analytics.impression
import com.intermarche.moninter.ui.account.management.discount.HomeLoyaltyNoCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmLoyaltyTheme
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.designsystem.utils.DP_24
import com.intermarche.moninter.ui.home.EmptyLoyaltyPortugalUiData
import com.intermarche.moninter.ui.home.EmptyLoyaltyUiData
import com.intermarche.moninter.ui.home.HomeLoyaltyUiData
import com.intermarche.moninter.ui.home.HomePortugalLoyaltyUiData
import com.intermarche.moninter.ui.home.LoyaltyBalanceUiState
import com.intermarche.moninter.ui.home.LoyaltyCardUiData
import com.intermarche.moninter.ui.home.LoyaltyPortugalUiState
import com.intermarche.moninter.ui.home.UndefinedHomeLoyaltyUiData
import com.intermarche.moninter.ui.home.UndefinedLoyaltyPortugalUiData
import com.intermarche.moninter.ui.home.UserProLoyaltyUiData
import com.intermarche.moninter.ui.home.view.HOME_HORIZONTAL_PADDING
import com.intermarche.moninter.ui.home.view.ReceiptHomePageBlocCompose
import com.intermarche.moninter.ui.home.view.bloc.HomeLoyaltyUiConfig.LOYALTY_BLOC_WIDTH_WEIGHT
import com.intermarche.moninter.ui.home.view.bloc.HomeLoyaltyUiConfig.RECEIPT_BLOC_WIDTH_WEIGHT

// region  LoyalTy AndReceipt

private object HomeLoyaltyUiConfig {
    const val LOYALTY_BLOC_WIDTH_WEIGHT = 2.15f
    const val RECEIPT_BLOC_WIDTH_WEIGHT = 1f
}

@Composable
fun HomeLoyaltyAndReceiptBlocCompose(
    modifier: Modifier = Modifier,
    loyaltyUiData: HomeLoyaltyUiData,
    onLoyaltyClick: (HomeLoyaltyUiData) -> Unit,
    onReceiptClick: () -> Unit = {},
) {
    if (loyaltyUiData != UndefinedHomeLoyaltyUiData) {
        val tagManager = LocalTagManager.current
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(intrinsicSize = IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (loyaltyUiData) {
                UserProLoyaltyUiData -> {
                    UserProLoyaltyItemCompose(
                        modifier = Modifier
                            .weight(LOYALTY_BLOC_WIDTH_WEIGHT)
                            .impression(key = loyaltyUiData) { _ ->
                                tagManager?.tagScreenBlocView(
                                    technicalLabel = BLOC_LOYALTY,
                                    overrideTagName = WITHOUT_LOYALTY_CARD.value,
                                )
                            }
                            .fillMaxHeight(),
                        onClick = { onLoyaltyClick(loyaltyUiData) },
                    )
                }
                else -> {
                    HomeLoyaltyItemCompose(
                        modifier = Modifier
                            .impression(key = loyaltyUiData) { data ->
                                val type = when (data) {
                                    EmptyLoyaltyUiData -> WITHOUT_LOYALTY_CARD
                                    is LoyaltyCardUiData -> WITH_LOYALTY_CARD
                                    UserProLoyaltyUiData, UndefinedHomeLoyaltyUiData -> null
                                }
                                type?.let {
                                    tagManager?.tagScreenBlocView(
                                        technicalLabel = BLOC_LOYALTY,
                                        overrideTagName = it.value,
                                    )
                                }
                            }
                            .weight(LOYALTY_BLOC_WIDTH_WEIGHT)
                            .fillMaxHeight(),
                        loyaltyUiData = loyaltyUiData,
                        onClickLoyaltyBenefitsBloc = onLoyaltyClick,
                    )
                }
            }
            ReceiptHomePageBlocCompose(
                modifier = Modifier
                    .impression(SCREEN_IMPRESSION_BLOC_HOME_RECEIPT) {
                        tagManager?.tagScreenBlocView(it)
                    }
                    .weight(RECEIPT_BLOC_WIDTH_WEIGHT)
                    .fillMaxHeight(),
                onClick = onReceiptClick,
            )
        }
    }
}

@Composable
private fun HomeLoyaltyItemCompose(
    modifier: Modifier = Modifier,
    loyaltyUiData: HomeLoyaltyUiData,
    onClickLoyaltyBenefitsBloc: (HomeLoyaltyUiData) -> Unit,
) {
    when (loyaltyUiData) {
        EmptyLoyaltyUiData -> BaseHomeHomeLoyaltyItemCompose(
            modifier = modifier,
            onClick = { onClickLoyaltyBenefitsBloc(loyaltyUiData) },
        ) {
            EmptyHomeLoyaltyBlocCompose()
        }

        is LoyaltyCardUiData -> BaseHomeHomeLoyaltyItemCompose(
            modifier = modifier,
            onClick = { onClickLoyaltyBenefitsBloc(loyaltyUiData) },
        ) {
            HomeUserLoyaltyCardBlocCompose(uiData = loyaltyUiData)
        }
        UserProLoyaltyUiData, UndefinedHomeLoyaltyUiData -> Unit
    }
}

@Composable
private fun BaseHomeHomeLoyaltyItemCompose(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ItmCard(
        modifier = modifier.defaultMinSize(minHeight = 80.dp),
        withElevation = true,
        containerColor = ItmColors.loyaltyColor,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .paint(
                    painter = painterResource(id = R.drawable.img_home_kiwi_loyalty),
                    contentScale = ContentScale.Crop,
                )
                .padding(DP_16),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
private fun UserProLoyaltyItemCompose(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    ItmCard(
        modifier = modifier.defaultMinSize(minHeight = 80.dp),
        withElevation = true,
        containerColor = ItmColors.white,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DP_16),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_pro_stars),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = ItmColors.loyaltyColor,
            )
            Spacer(modifier = Modifier.size(2.dp))
            SubtitleB(
                modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
                labelRes = R.string.home_pro_no_loyalty_desc_regular_new_bloc,
                textAlign = TextAlign.Center,
                color = ItmColors.defaultTextColor,
            )
        }
    }
}

@Composable
private fun ColumnScope.HomeUserLoyaltyCardBlocCompose(uiData: LoyaltyCardUiData) {
    SubtitleB(
        modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
        labelRes = R.string.home_high_light_message_connected_user_fid,
        textAlign = TextAlign.Center,
        color = ItmColors.white,
    )
    TextContentSR(
        modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
        labelString = LocalContext.current.getString(
            R.string.home_secondary_message_connected_user_fid,
            uiData.lastUpdateDate,
        ),
        textAlign = TextAlign.Center,
        color = ItmColors.white,
    )
    SubtitleB(
        modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
        labelString = uiData.balance,
        textAlign = TextAlign.Center,
        color = ItmColors.white,
    )
}

@Composable
private fun ColumnScope.EmptyHomeLoyaltyBlocCompose() {
    SubtitleB(
        modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
        labelRes = R.string.home_no_loyalty_desc_bold_new_bloc,
        textAlign = TextAlign.Center,
        color = ItmColors.white,
    )
    TextContentSR(
        modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
        labelRes = R.string.home_no_loyalty_desc_regular_new_bloc,
        textAlign = TextAlign.Center,
        color = ItmColors.white,
    )
}

@Preview
@Composable
private fun PreviewHomeLoyaltyItemCompose() {
    val widthWeight = 0.7f
    val loyaltyCardUiFakeData =
        LoyaltyCardUiData(balance = "25,99 €", lastUpdateDate = "28/06/2023")

    MonInterTheme {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            HomeLoyaltyItemCompose(
                modifier = Modifier
                    .fillMaxWidth(widthWeight)
                    .padding(DP_16),
                loyaltyUiData = EmptyLoyaltyUiData,
                onClickLoyaltyBenefitsBloc = {},
            )
            Spacer(modifier = Modifier.size(DP_24))
            HomeLoyaltyItemCompose(
                modifier = Modifier
                    .fillMaxWidth(widthWeight)
                    .padding(horizontal = DP_16),
                loyaltyUiData = loyaltyCardUiFakeData,
                onClickLoyaltyBenefitsBloc = {},
            )
        }
    }
}
//endregion

// region  LoyalTy Portugal

@Composable
fun HomeLoyaltyPortugalBlocCompose(
    modifier: Modifier = Modifier,
    portugalLoyaltyUiData: HomePortugalLoyaltyUiData,
    onPortugalLoyaltyClicked: (hasValidLoyaltyCard: Boolean) -> Unit,
) {
    when (portugalLoyaltyUiData) {
        EmptyLoyaltyPortugalUiData -> {
            HomeLoyaltyNoCard(
                modifier = modifier,
            ) {
                onPortugalLoyaltyClicked(false)
            }
        }

        is LoyaltyPortugalUiState -> {
            HomeLoyaltyCardPortugalBlocCompose(
                modifier = modifier,
                loyaltyPortugalUiState = portugalLoyaltyUiData,
            ) {
                onPortugalLoyaltyClicked(true)
            }
        }

        UndefinedLoyaltyPortugalUiData -> Unit
    }
}

@Composable
private fun HomeLoyaltyCardPortugalBlocCompose(
    modifier: Modifier = Modifier,
    loyaltyPortugalUiState: LoyaltyPortugalUiState,
    onClick: () -> Unit,
) {
    ItmLoyaltyTheme {
        ItmCard(
            modifier = modifier.fillMaxWidth(),
            withElevation = false,
            containerColor = ItmColors.loyaltyColor,
            onClick = onClick,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(HOME_HORIZONTAL_PADDING),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_fid_card),
                        contentDescription = "",
                        Modifier.width(width = 40.dp),
                    )
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.loyalty_balance_title),
                            style = ItmTextStyles.subtitleB,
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
fun LoyaltyBalanceItem(loyaltyBalanceUiState: LoyaltyBalanceUiState) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = loyaltyBalanceUiState.description,
            style = ItmTextStyles.contentSR,
        )
        Text(
            text = loyaltyBalanceUiState.balance,
            style = ItmTextStyles.contentSB,
        )
    }
}

@Preview
@Composable
private fun PreviewHomePortugalLoyatyNoCard() {
    HomeLoyaltyNoCard {}
}

@Preview
@Composable
private fun PreviewPortugalLoyaty() {
    HomeLoyaltyCardPortugalBlocCompose(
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
//endregion
