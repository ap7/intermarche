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
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes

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
        if (uiState.isReturn) {
            TicketDetailCreditHeader(uiState, listener)
            TicketDetailCreditDownload(uiState, listener)
        } else {
            TicketDetailHeader(uiState, listener)
            TicketDetailDownload(uiState, listener)
            uiState.content?.let {
                TextContentLR(
                    it,
                    modifier = Modifier.padding(start = 16.dp, top = 32.dp)
                )
            }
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
                if (store.storeLabel.isNotEmpty()) {
                    withStyle(style = SpanStyle(color = ItmColors.primary)) {
                        append("${store.storeLabel} ")
                    }
                }
                if (store.storeCity.isEmpty()) {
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
            ItmFilledButton(
                labelRes = R.string.account_ticket_download_receipt,
                onClick = { listener.invoke(TicketDetailActions.DownloadReceipt) },
                enabled = uiState.details.success,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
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
        uiState.storeDetails?.let { store ->
            Box(modifier = Modifier.fillMaxWidth()) {
                TextTitle2(
                    labelRes = R.string.account_tickets_return_detail,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                uiState.amount?.let {
                    TextDisplay(it, modifier = Modifier.align(Alignment.CenterEnd))
                }
            }
            if (uiState.isReturn && uiState.linkDetails.creditExpiration.isNotBlank()) {
                TagWarrnig(
                    stringResource(
                        id = R.string.account_ticket_download_entry_expire_at,
                        uiState.linkDetails.creditExpiration
                    ),
                    Modifier
                )
            }
            ItmFilledButton(
                labelRes = R.string.account_ticket_download_credit,
                onClick = { listener.invoke(TicketDetailActions.DownloadCredit) },
                enabled = uiState.details.success,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
            TextContentMR(labelRes = R.string.account_ticket_download_credit_store)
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
                if (uiState.extraDownload) {
                    TextContentMB(labelRes = R.string.account_ticket_download_subtitle)
                    if (uiState.linkDetails.cardReceipt) {
                        TicketDetailDownloadEntry(
                            stringRes(R.string.account_ticket_download_entry_card),
                            null,
                            null
                        ) { listener.invoke(TicketDetailActions.DownloadCardReceipt) }
                    }
                    if (uiState.linkDetails.creditReceipt) {
                        TicketDetailDownloadEntry(
                            uiState.linkDetails.creditAmount,
                            R.string.account_ticket_download_entry_store_subtitle,
                            if (uiState.isReturn) null else uiState.linkDetails.creditExpiration
                        ) { listener.invoke(TicketDetailActions.DownloadCredit) }
                    }
                    if (uiState.linkDetails.voucherReceipt) {
                        TicketDetailDownloadEntry(
                            uiState.linkDetails.voucherAmount,
                            R.string.account_ticket_download_entry_store_subtitle,
                            uiState.linkDetails.voucherExpiration
                        ) { listener.invoke(TicketDetailActions.DownloadVoucher) }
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
fun TicketDetailCreditDownload(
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
                TextContentMB(labelRes = R.string.account_ticket_download_subtitle)
                TicketDetailDownloadEntry(
                    stringRes(R.string.account_ticket_download_entry_receipt),
                    null,
                    null
                ) { listener.invoke(TicketDetailActions.DownloadReceipt) }
            }
            is State.Error -> {
                ErrorState(
                    titleRef = R.string.error_title,
                    descRef = R.string.error_tech_message,
                    onClickPrimaryAction = { listener.invoke(TicketDetailActions.Retry) }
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
    title: LabelHolder,
    subtitle: Int?,
    expiration: String?,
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
            TextContentMB(labelResData = title)
            subtitle?.let { TextContentSR(labelRes = it) }
            if (expiration?.isNotBlank() == true) {
                TagWarrnig(
                    stringResource(
                        id = R.string.account_ticket_download_entry_expire_at,
                        expiration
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
                TicketDetailLinksUiState(true, true, true),
                true,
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
                TicketDetailLinksUiState(),
                false,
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
                TicketDetailLinksUiState(),
                false,
                State.Error(Throwable(""))
            )
        ) {
        }
    }
}
