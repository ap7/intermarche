package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

@Composable
fun TicketDetaiScreen(
    uiState: TicketDetailUiState,
    listener: (action: TicketDetailActions) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TicketDetailHeader(uiState, listener)
        TicketDetailDownload(uiState, listener)
    }
}

@Composable
fun TicketDetailHeader(
    uiState: TicketDetailUiState,
    listener: (action: TicketDetailActions) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .padding(16.dp)
    ) {
        uiState.storeDetails?.let { store ->
            val annotatedPdv = buildAnnotatedString {
                withStyle(style = SpanStyle(color = ItmColors.primary)) {
                    append("${store.storeLabel} ")
                }
                append(store.storeCity)
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                TextTitle2(labelAnnotatedString = annotatedPdv)
                TextTitle2(uiState.storeDetails.amount, modifier = Modifier.align(Alignment.CenterEnd))
            }
            TextContentSR(store.storeAddress)
            TextContentSR("${store.storeZipcode} ${store.storeCity}")
            Spacer(modifier = Modifier.height(8.dp))
            ItmDivider(
                modifier = Modifier
                    .fillMaxWidth()
            )
            ItmFilledButton(
                labelRes = R.string.account_ticket_download_receipt,
                onClick = { listener.invoke(TicketDetailActions.DownloadReceipt) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun TicketDetailDownload(
    uiState: TicketDetailUiState,
    listener: (action: TicketDetailActions) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
            .padding(16.dp)
    ) {
        if (uiState.extraDownload) {
            TextContentMB(
                labelRes = R.string.account_ticket_download_subtitle,
                modifier = Modifier.clickable {
                    listener.invoke(TicketDetailActions.DownloadCardReceipt)
                }
            )
        }
    }
}

@Preview
@Composable
fun TicketDetailScreenPreview() {
    MonInterTheme {
        TicketDetaiScreen(
            TicketDetailUiState(
                TicketDetailStoreUiState(
                    "Hyper",
                    "Amberieu en Bugey",
                    "Centre Commercial de l'aviation",
                    "01500",
                    "21,57€"
                ),
                true
            )
        ) {
        }
    }
}
