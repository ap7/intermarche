package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.TagWarrnig
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState

@Composable
fun TicketDetailScreen(
    uiState: TicketDetailUiState,
    listener: (action: TicketDetailActions) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
            .verticalScroll(rememberScrollState())
    ) {
        when (uiState.returnType) {
            TicketDetailReturnType.NONE -> TicketDetailHeader(uiState, listener)
            TicketDetailReturnType.CREDIT -> TicketDetailCreditHeader(uiState, listener)
            TicketDetailReturnType.PAID -> TicketDetailPaidHeader(uiState)
        }
        TicketDetailDownload(uiState, listener)
        uiState.content?.let {
            TextContentLR(
                it,
                modifier = Modifier.padding(start = 16.dp, top = 32.dp)
            )
        }
    }
}

@Composable
fun TicketDetailHeader(
    uiState: TicketDetailUiState,
    listener: (action: TicketDetailActions) -> Unit
) {
    Column(
        verticalArrangement = spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .padding(16.dp)
    ) {
        uiState.storeDetails?.let { store ->
            val annotatedPdv = buildAnnotatedString {
                if (store.storeLabel.isNotBlank()) {
                    withStyle(style = SpanStyle(color = ItmColors.primary)) {
                        append("${store.storeLabel} ")
                    }
                }
                if (store.storeCity.isBlank()) {
                    append(stringResource(id = R.string.account_tickets_no_tickets_no_data))
                } else {
                    append(store.storeCity)
                }
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                TextTitle2(
                    labelAnnotatedString = annotatedPdv,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                uiState.amount?.let {
                    TextDisplay(it, modifier = Modifier.align(Alignment.CenterEnd))
                }
            }
            if (store.storeCity.isNotBlank()) {
                TextContentMR(
                    "${store.storeAddress}\n" + "${store.storeZipcode} ${store.storeCity}"
                )
                Spacer(modifier = Modifier.height(8.dp))
                ItmDivider(modifier = Modifier.fillMaxWidth())
            }
            uiState.headerDetail?.let {
                ItmFilledButton(
                    labelRes = R.string.account_ticket_download_receipt,
                    onClick = { listener.invoke(TicketDetailActions.DownloadTicket(it.source)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun TicketDetailCreditHeader(
    uiState: TicketDetailUiState,
    listener: (action: TicketDetailActions) -> Unit
) {
    Column(
        verticalArrangement = spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .padding(16.dp)
    ) {
        uiState.amount?.let {
            TextTitle2(
                labelString = stringResource(id = R.string.account_tickets_return_detail, it)
            )
        }
        uiState.headerDetail?.expiration?.let {
            TagWarrnig(
                stringResource(
                    id = R.string.account_ticket_download_entry_expire_at,
                    it
                )
            )
        }
        uiState.headerDetail?.let {
            ItmFilledButton(
                labelRes = R.string.account_ticket_download_credit,
                onClick = { listener.invoke(TicketDetailActions.DownloadTicket(it.source)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        }
        TextContentMR(labelRes = R.string.account_ticket_download_credit_store)
    }
}

@Composable
fun TicketDetailPaidHeader(uiState: TicketDetailUiState) {
    Column(
        verticalArrangement = spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .padding(16.dp)
    ) {
        uiState.amount?.let {
            TextTitle2(
                labelString = stringResource(id = R.string.account_tickets_return_paid_detail, it)
            )
        }
        uiState.storeDetails?.let { store ->
            val annotatedPdv = buildAnnotatedString {
                if (store.storeLabel.isNotBlank()) {
                    withStyle(style = SpanStyle(color = ItmColors.primary)) {
                        append("${store.storeLabel} ")
                    }
                }
                if (store.storeCity.isNotBlank()) {
                    append(store.storeCity)
                }
            }
            if (annotatedPdv.text.isNotBlank()) {
                TextContentMR(labelAnnotatedString = annotatedPdv)
            }
            if (store.storeCity.isNotBlank()) {
                TextContentMR(
                    "${store.storeAddress}\n" + "${store.storeZipcode} ${store.storeCity}"
                )
                Spacer(modifier = Modifier.height(8.dp))
                ItmDivider(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun TicketDetailDownload(
    uiState: TicketDetailUiState,
    listener: (action: TicketDetailActions) -> Unit
) {
    Column(
        verticalArrangement = spacedBy(32.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        when (uiState.details) {
            is State.Success -> {
                if (uiState.linkDetails.isNotEmpty()) {
                    TextContentMB(labelRes = R.string.account_ticket_download_subtitle)
                    uiState.linkDetails.forEach {
                        TicketDetailDownloadEntry(
                            it
                        ) { listener.invoke(TicketDetailActions.DownloadTicket(it.source)) }
                    }
                }
            }
            is State.Error -> {
                ErrorState(
                    titleRef = R.string.error_title,
                    descRef = R.string.error_tech_message,
                    imageRef = null,
                    onClickPrimaryAction = { listener.invoke(TicketDetailActions.Retry) },
                    modifier = Modifier.background(ItmColors.blueGrey)
                )
            }
            is State.Loading -> {
                ItmLoaderLarge()
            }
        }
    }
}

@Composable
fun TicketDetailDownloadEntry(
    uiState: TicketDetailReceiptUiState,
    listener: () -> Unit
) {
    Row(
        horizontalArrangement = spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
            .clickable { listener.invoke() }
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_download_receipts),
            contentDescription = null,
            colorFilter = ColorFilter.tint(ItmColors.grey900)
        )
        Column {
            TextContentMB(labelResData = uiState.name)
            if (uiState.storeOnly) {
                TextContentSR(labelRes = R.string.account_ticket_download_entry_store_subtitle)
            }
            if (uiState.expiration?.isNotBlank() == true) {
                TagWarrnig(
                    stringResource(
                        id = R.string.account_ticket_download_entry_expire_at,
                        uiState.expiration
                    ),
                    Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun TicketDetailScreenPreview() {
    MonInterTheme {
        TicketDetailScreen(
            TicketDetailUiState(
                TicketDetailStoreUiState(
                    "Hyper",
                    "Amberieu en Bugey",
                    "Centre Commercial de l'aviation",
                    "01500"
                ),
                "21,57€",
                emptyList(),
                State.Success(emptyList())
            )
        ) {
        }
    }
}

@Preview
@Composable
fun TicketDetailScreenLoadingPreview() {
    MonInterTheme {
        TicketDetailScreen(
            TicketDetailUiState(
                TicketDetailStoreUiState(
                    "Hyper",
                    "Amberieu en Bugey",
                    "Centre Commercial de l'aviation",
                    "01500"
                ),
                "21,57€",
                emptyList(),
                State.Loading()
            )
        ) {
        }
    }
}

@Preview
@Composable
fun TicketDetailScreenErrorPreview() {
    MonInterTheme {
        TicketDetailScreen(
            TicketDetailUiState(
                TicketDetailStoreUiState(
                    "Hyper",
                    "Amberieu en Bugey",
                    "Centre Commercial de l'aviation",
                    "01500"
                ),
                "21,57€",
                emptyList(),
                State.Error(Throwable(""))
            )
        ) {
        }
    }
}
