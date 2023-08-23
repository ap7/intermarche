package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.conifer100
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.loyaltyColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

@Suppress("LongMethod")
@Composable
fun LoyaltyAmount(
    status: LoyaltyStatus?,
    infos: LoyaltyInfosUIData?,
    listenerFidelity: (FidelityActions) -> Unit,
) {
    Card(
        modifier = Modifier
            .background(white)
            .padding(16.dp)
            .clickable {
                if (status is LoyaltyStatus.Card) {
                    listenerFidelity.invoke(FidelityActions.CardRedirect)
                }
            }
            .fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(ItmColors.white),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(loyaltyColor)
                    .padding(16.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                stringResource(id = R.string.loyalty_balance_title),
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = white,
                            )
                        }
                        infos?.computedDate?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                stringResource(
                                    id = R.string.loyalty_updated_date,
                                    it,
                                ),
                                fontFamily = opensansFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = white,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                    Text(
                        infos?.amount ?: "",
                        textAlign = TextAlign.End,
                        color = white,
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,

                        fontSize = 24.sp,
                        modifier = Modifier.align(Alignment.CenterEnd),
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    infos.resetUseDate?.let {
                        Text(
                            stringResource(
                                id = R.string.loyalty_date_temp_amount,
                                it,
                            ),
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                        )
                    }
                }
                Text(
                    infos.resetAmount,
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(),
                )
            }
        }
    }
}
