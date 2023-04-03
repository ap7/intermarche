package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.isFRFlavor
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButtonBlack
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.defaultTextColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.green50
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.home.view.LoyaltyBalanceItem
import com.intermarche.moninter.ui.offers.CustomOffersUIData
import com.intermarche.moninter.utils.isNullOrEmpty

@Composable
fun AccountAdvantagesPlaceholderActivityCompose(
    data: CustomOffersUIData,
    listenerPrefs: () -> Unit,
    listenerPromos: () -> Unit
) {
    if (data.optout) {
        EmptyState(
            titleRes = R.string.custom_offers_optout_empty_title,
            descRes = R.string.custom_offers_optout_empty_message,
            imageRef = R.drawable.ic_custom_offers_empty,
            primaryActionLabelRes = R.string.custom_offers_optout_empty_message_cta,
            primaryAction = { listenerPrefs.invoke() },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        EmptyState(
            titleRes = R.string.custom_offers_holidays_empty_title,
            descRes = R.string.custom_offers_holidays_empty_message,
            imageRef = R.drawable.ic_custom_offers_empty,
            primaryActionLabelRes = R.string.custom_offers_holidays_empty_message_cta,
            primaryAction = { listenerPromos.invoke() },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AccountAdvantagesActivityCompose(
    listenerFidelity: (FidelityActions) -> Unit,
    viewModel: AccountAdvantagesViewModel
) {
    val loyaltyState = viewModel.loyaltyStatus.collectAsState()
    val loyaltyInfos = viewModel.loyaltyState.collectAsState()
    val visitInfos = viewModel.visitsInfosData.observeAsState()
    val vouchers = viewModel.voucherInfosData.observeAsState()
    val listTiles = viewModel.listAdvantagesTiles.collectAsState()

    when (val uiState = loyaltyInfos.value) {
        is State.Success -> {
            val status = loyaltyState.value
            if (status !is LoyaltyStatus.Card && status != LoyaltyStatus.Pro) {
                val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
                    bottomSheetState = BottomSheetState(BottomSheetValue.Collapsed)
                )
                BottomSheetScaffold(
                    scaffoldState = bottomSheetScaffoldState,
                    sheetContent = {
                        AccountAdvantagesBottomSheetContent(
                            status,
                            { listenerFidelity.invoke(FidelityActions.CardCreate) },
                            { listenerFidelity.invoke(FidelityActions.CardLink) },
                            { listenerFidelity.invoke(FidelityActions.SeeFidelityAdvantagesLink) }
                        )
                    },
                    sheetPeekHeight = 144.dp
                ) {
                    AccountAdvantagesCompose(
                        loyaltyState.value,
                        uiState.data,
                        visitInfos.value,
                        vouchers.value,
                        listTiles.value,
                        listenerFidelity
                    )
                }
            } else {
                AccountAdvantagesCompose(
                    loyaltyState.value,
                    uiState.data,
                    visitInfos.value,
                    vouchers.value,
                    listTiles.value,
                    listenerFidelity
                )
            }
        }
        is State.Error -> {
            ErrorState(
                titleRef = R.string.error_title,
                descRef = R.string.error_tech_message,
                onClickPrimaryAction = { listenerFidelity.invoke(FidelityActions.Retry) }
            )
        }
        is State.Loading -> {
            ItmLoaderLarge()
        }
    }
}

@Composable
fun AccountAdvantagesBottomSheetContent(
    status: LoyaltyStatus,
    listenerCreate: () -> Unit,
    listenerAssociate: () -> Unit,
    listenerAdvantages: () -> Unit,
    reverseCTA: Boolean = false
) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        ItmCard(
            modifier = Modifier.fillMaxWidth(),
            false
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                ItmDivider(
                    modifier = Modifier.width(64.dp)
                )
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_fid_card),
                        contentDescription = "",
                        modifier = Modifier
                            .size(width = 108.dp, height = 70.dp)
                            .padding(bottom = 8.dp)
                    )
                    if (status != LoyaltyStatus.Activating) {
                        if (!reverseCTA) {
                            ItmFilledButton(
                                labelRes = R.string.loyalty_create_card,
                                onClick = { listenerCreate.invoke() }
                            )
                        } else {
                            ItmFilledButton(
                                labelRes = R.string.loyalty_setup_linking_cta_primary,
                                onClick = { listenerAssociate.invoke() }
                            )
                        }
                    }
                }
                val wording = if (status != LoyaltyStatus.Activating) {
                    if (!reverseCTA) {
                        R.string.loyalty_setup_linking_cta
                    } else {
                        R.string.loyalty_create_card_secondary
                    }
                } else R.string.loyalty_setup_activating
                ItmTextButtonBlack(
                    labelRes = wording,
                    onClick = {
                        if (status != LoyaltyStatus.Activating) {
                            if (!reverseCTA) {
                                listenerAssociate.invoke()
                            } else {
                                listenerCreate.invoke()
                            }
                        }
                    }
                )
            }
        }
        if (isFRFlavor()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(white)
                    .padding(16.dp)
            ) {
                TextContentLB(labelRes = R.string.advantages_explanation_bottom_sheet_title)
                TextContentSR(labelRes = R.string.advantages_explanation_bottom_sheet_desc)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(green50)
                    .padding(16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                TextContentLB(labelRes = R.string.advantages_explanation_text_title)
                Spacer(modifier = Modifier.height(8.dp))
                val listAdvantages =
                    listOf(
                        R.string.advantages_explanation_text1_v2,
                        R.string.advantages_explanation_text2_v2,
                        R.string.advantages_explanation_text3_v2,
                        R.string.advantages_explanation_text4_v2,
                        R.string.advantages_explanation_text5_v2
                    )
                listAdvantages.forEach {
                    AdvantagesExplanationText(it)
                }
                Text(
                    stringResource(id = R.string.advantages_explanation_cta),
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .padding(horizontal = 40.dp, vertical = 18.dp)
                        .fillMaxWidth()
                        .clickable {
                            listenerAdvantages.invoke()
                        }
                )
            }
        }
    }
}

@Composable
fun AccountAdvantagesCompose(
    status: LoyaltyStatus?,
    loyaltyInfo: LoyaltyInfosUIData?,
    visitsInfos: VisitDiscountUIData?,
    voucherInfos: VoucherInfosUIData?,
    listTiles: List<AdvantageTileTypeUI>?,
    listenerFidelity: (FidelityActions) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            GridCells.Fixed(VerticalGridMaxRow),
            modifier = Modifier
                .fillMaxSize()
                .background(blueGrey)
        ) {
            item(span = { GridItemSpan(VerticalGridMaxRow) }) {
                if (status != null && status != LoyaltyStatus.Pro) {
                    LoyaltyAmount(status, loyaltyInfo, listenerFidelity)
                } else {
                    Spacer(
                        modifier = Modifier
                            .height(20.dp)
                            .fillMaxWidth()
                            .background(white)
                    )
                }
            }
            if (!loyaltyInfo?.balanceUiState.isNullOrEmpty()) {
                item(span = { GridItemSpan(VerticalGridMaxRow) }) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(white)
                            .padding(start = 32.dp, end = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        loyaltyInfo?.balanceUiState?.forEach {
                            LoyaltyBalanceItem(loyaltyBalanceUiState = it)
                        }
                    }
                }
            }

            item(span = { GridItemSpan(VerticalGridMaxRow) }) {
                VoucherAmount(voucherInfos)
            }

            if (status is LoyaltyStatus.Card && visitsInfos != null) {
                item(span = { GridItemSpan(VerticalGridMaxRow) }) {
                    CreateMonthDiscount(visitsInfos)
                }
            }

            listTiles?.let {
                items(listTiles.size) {
                    AdvantagesGridTiles(listTiles[it], listenerFidelity)
                }
                // In case of odd number in grid view, we add an empty item to achieve even number
                if (listTiles.size % 2 != 0) {
                    item {
                        Spacer(
                            modifier = Modifier
                                .size(155.dp)
                                .fillMaxWidth()
                        )
                    }
                }
            }
            if (status is LoyaltyStatus.Card && isFRFlavor()) {
                item(span = { GridItemSpan(VerticalGridMaxRow) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(green50)
                    ) {
                        Spacer(
                            modifier = Modifier
                                .height(24.dp)
                                .fillMaxWidth()
                                .background(blueGrey)
                        )
                        Text(
                            stringResource(
                                id = R.string.advantages_explanation_title
                            ),
                            fontFamily = intermarcheFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 16.dp,
                                bottom = 8.dp
                            )
                        )
                        val listAdvantages =
                            listOf(
                                R.string.advantages_explanation_text1_v2,
                                R.string.advantages_explanation_text2_v2,
                                R.string.advantages_explanation_text3_v2,
                                R.string.advantages_explanation_text4_v2,
                                R.string.advantages_explanation_text5_v2
                            )
                        listAdvantages.forEach {
                            AdvantagesExplanationText(it)
                        }
                        ItmTextButtonBlack(
                            stringResource(
                                id = R.string.advantages_explanation_cta
                            ),
                            onClick = {
                                listenerFidelity.invoke(
                                    FidelityActions.SeeFidelityAdvantagesLink
                                )
                            },
                            modifier = Modifier
                                .padding(horizontal = 32.dp, vertical = 18.dp)
                                .align(Alignment.End)
                        )
                    }
                }
            } else {
                item { Spacer(modifier = Modifier.height(150.dp)) }
            }
        }
        CreateCardIncentive(this, status, listenerFidelity)
    }
}

@Composable
private fun AdvantagesExplanationText(stringId: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_advantages_check),
            contentDescription = null,
            modifier = Modifier.padding(
                start = 12.dp,
                top = 4.dp,
                bottom = 4.dp,
                end = 4.dp
            )
        )
        Text(
            stringResource(
                id = stringId
            ),
            fontFamily = opensansFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            modifier = Modifier.padding(
                start = 4.dp,
                top = 4.dp,
                bottom = 4.dp,
                end = 8.dp
            )
        )
    }
}

@Composable
private fun CreateCardIncentive(
    boxScope: BoxScope,
    status: LoyaltyStatus?,
    listenerFidelity: (FidelityActions) -> Unit
) {
    boxScope.apply {
        if (status == LoyaltyStatus.None || status == LoyaltyStatus.Activating) {
            Card(
                elevation = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_fid_card),
                            contentDescription = "",
                            modifier = Modifier
                                .size(width = 108.dp, height = 70.dp)
                                .padding(bottom = 8.dp)
                        )
                        if (status != LoyaltyStatus.Activating) {
                            ItmFilledButton(
                                labelRes = R.string.loyalty_create_card,
                                onClick = { listenerFidelity.invoke(FidelityActions.CardCreate) }
                            )
                        }
                    }
                    val wording =
                        if (status != LoyaltyStatus.Activating) R.string.loyalty_setup_linking_cta
                        else R.string.loyalty_setup_activating
                    val size = if (status != LoyaltyStatus.Activating) 14.sp else 12.sp
                    Text(
                        stringResource(id = wording),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = size,
                        color = defaultTextColor,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clickable {
                                if (status != LoyaltyStatus.Activating) {
                                    listenerFidelity.invoke(FidelityActions.CardLink)
                                }
                            }
                    )
                }
            }
        }
    }
}
