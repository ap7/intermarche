package com.intermarche.moninter.ui.account.games.instant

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField

@Composable
fun InstantGameCompose(uiState: InstantGameUiState, listener: (InstantGameAction) -> Unit) {
    when (uiState.type) {
        InstantGameType.CARD -> {
            // Next US
        }
        InstantGameType.NO_CARD -> {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .background(ItmColors.blueGrey)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(4.dp))
                InstantGameNoCard(uiState, listener)
            }
        }
    }
}

@Composable
fun InstantGameNoCard(uiState: InstantGameUiState, listener: (InstantGameAction) -> Unit) {
    ItmCard(modifier = Modifier, withElevation = true) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            TextContentLB(
                labelRes = R.string.games_instant_no_card_title,
                modifier = Modifier.fillMaxWidth()
            )
            TextContentMR(
                labelRes = R.string.games_instant_no_card_desc,
                modifier = Modifier.fillMaxWidth()
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                ItmOutlinedTextField(
                    value = uiState.receiptNumber,
                    onValueChange = {
                        listener.invoke(InstantGameAction.ReceiptNumberUpdate(it))
                    },
                    labelRes = R.string.games_instant_no_card_input_title,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
                Icon(
                    painterResource(R.drawable.ic_search_barcode_scan),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 8.dp, end = 8.dp)
                        .align((Alignment.CenterEnd))
                        .clickable {
                            listener.invoke(InstantGameAction.ScanReceipt)
                        }
                )
            }
            ItmFilledButton(
                labelRes = R.string.games_instant_no_card_input_cta,
                onClick = { listener.invoke(InstantGameAction.ValidateReceipt) },
                enabled = !uiState.loading,
                isLoading = uiState.loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
fun InstantGameNoCardComposePreview() {
    MonInterTheme {
        InstantGameCompose(InstantGameUiState(InstantGameType.NO_CARD)) {
        }
    }
}
