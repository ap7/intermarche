package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.shared.composable.ItmColors.blueGrey
import com.intermarche.moninter.ui.shared.composable.ItmColors.white
import com.intermarche.moninter.ui.shared.composable.PrimaryButton
import com.intermarche.moninter.ui.shared.composable.opensansFont

@Composable
fun AccountAdvantagesActivityCompose(
    listenerFidelity: (FidelityActions) -> Unit,
    viewModel: AccountAdvantagesViewModel
) {
    val loyaltyState = viewModel.loyaltyStatus.observeAsState()
    val loyaltyInfos = viewModel.loyaltyInfosData.observeAsState()
    val visitInfos = viewModel.visitsInfosData.observeAsState()
    val vouchers = viewModel.voucherInfosData.observeAsState()

    AccountAdvantagesCompose(
        loyaltyState.value,
        loyaltyInfos.value,
        visitInfos.value,
        vouchers.value,
        listenerFidelity
    )
}

@Composable
fun AccountAdvantagesCompose(
    status: LoyaltyStatus?,
    loyaltyInfo: LoyaltyInfosUIData?,
    visitsInfos: VisitDiscountUIData?,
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
            visitsInfos?.let {
                CreateMonthDiscount(it)
            }
        }
        CreateCardIncentive(this, status, listenerFidelity)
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
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold,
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
