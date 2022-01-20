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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.shared.composable.ItmColors.blueGrey
import com.intermarche.moninter.ui.shared.composable.ItmColors.conifer100
import com.intermarche.moninter.ui.shared.composable.ItmColors.conifer500
import com.intermarche.moninter.ui.shared.composable.ItmColors.white
import com.intermarche.moninter.ui.shared.composable.PrimaryButton
import com.intermarche.moninter.ui.shared.composable.RegularOpen
import com.intermarche.moninter.ui.shared.composable.boldIntermarche
import com.intermarche.moninter.ui.shared.composable.boldOpen

@Composable
fun AccountAdvantagesActivityCompose(
    listenerFidelity: (FidelityActions) -> Unit,
    viewModel: AccountAdvantagesViewModel
) {
    val loyaltyState = viewModel.loyaltyStatus.observeAsState()
    val loyaltyInfos = viewModel.loyaltyInfosData.observeAsState()
    val vouchers = viewModel.voucherInfosData.observeAsState()

    AccountAdvantagesCompose(
        loyaltyState.value,
        loyaltyInfos.value,
        vouchers.value,
        listenerFidelity
    )
}

@Composable
fun AccountAdvantagesCompose(
    status: LoyaltyStatus?,
    loyaltyInfo: LoyaltyInfosUIData?,
    voucherInfos: VoucherInfosUIData?,
    listenerFidelity: (FidelityActions) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .background(blueGrey)
                .fillMaxSize()
        ) {
            LoyaltyAmount(status, loyaltyInfo, listenerFidelity)
            VoucherAmount(voucherInfos)
            Spacer(
                modifier = Modifier
                    .height(8.dp)
                    .fillMaxWidth()
                    .background(white)
            )
        }
        CreateCardIncentive(this, status, listenerFidelity)
    }
}

@Suppress("LongMethod")
@Composable
fun LoyaltyAmount(
    status: LoyaltyStatus?,
    infos: LoyaltyInfosUIData?,
    listenerFidelity: (FidelityActions) -> Unit
) {
    Card(
        modifier = Modifier
            .background(white)
            .padding(16.dp)
            .clickable {
                if (status is LoyaltyStatus.Card)
                    listenerFidelity.invoke(FidelityActions.CardRedirect)
            }
            .fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(conifer500)
                    .padding(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                stringResource(id = R.string.loyalty_balance_title),
                                fontFamily = boldIntermarche,
                                fontSize = 18.sp,
                                color = white
                            )
                        }
                        infos?.computedDate?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                stringResource(
                                    id = R.string.loyalty_updated_date,
                                    it
                                ),
                                fontFamily = RegularOpen,
                                fontSize = 12.sp,
                                color = white,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    Text(
                        infos?.amount ?: "",
                        textAlign = TextAlign.End,
                        color = white,
                        fontFamily = boldIntermarche,
                        fontSize = 24.sp,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }
            CreateLoyaltyRemainingAmount(infos)
        }
    }
}

@Composable
private fun CreateLoyaltyRemainingAmount(infos: LoyaltyInfosUIData?) {
    if (infos?.resetAmount != null) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(conifer100)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    infos.resetUseDate?.let {
                        Text(
                            stringResource(
                                id = R.string.loyalty_date_temp_amount,
                                it
                            ),
                            fontFamily = RegularOpen,
                            fontSize = 12.sp
                        )
                    }
                }
                Text(
                    infos.resetAmount,
                    fontFamily = boldIntermarche,
                    fontSize = 18.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun VoucherAmount(vouchers: VoucherInfosUIData?) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(white)
            .padding(start = 32.dp, end = 32.dp, top = 8.dp, bottom = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(id = R.string.loyalty_voucher_title),
                        fontFamily = boldIntermarche,
                        fontSize = 18.sp
                    )
                }
                vouchers?.store?.let {
                    Text(
                        it,
                        fontFamily = RegularOpen,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Text(
                text = vouchers?.amount ?: "",
                textAlign = TextAlign.End,
                fontFamily = boldIntermarche,
                fontSize = 24.sp,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun CreateCardIncentive(
    boxScope: BoxScope,
    status: LoyaltyStatus?,
    listenerFidelity: (FidelityActions) -> Unit
) {
    boxScope.apply {
        if (status == LoyaltyStatus.None) {
            Card(
                elevation = 32.dp,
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
                            painter = painterResource(id = R.drawable.img_kiwi_itm),
                            contentDescription = "",
                            modifier = Modifier
                                .size(width = 108.dp, height = 70.dp)
                                .padding(bottom = 8.dp)
                        )
                        PrimaryButton(
                            R.string.loyalty_create_card,
                            { listenerFidelity.invoke(FidelityActions.CardCreate) }
                        )
                    }
                    Text(
                        stringResource(id = R.string.loyalty_setup_linking_cta),
                        fontFamily = boldOpen,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clickable { listenerFidelity.invoke(FidelityActions.CardLink) }
                    )
                }
            }
        }
    }
}
