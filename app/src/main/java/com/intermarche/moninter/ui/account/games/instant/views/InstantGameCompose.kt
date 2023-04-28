package com.intermarche.moninter.ui.account.games.instant.views

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.intermarche.moninter.ui.account.games.instant.InstantGameAction
import com.intermarche.moninter.ui.account.games.instant.InstantGameThemeUiState
import com.intermarche.moninter.ui.account.games.instant.InstantGameType
import com.intermarche.moninter.ui.account.games.instant.InstantGameUiState
import com.intermarche.moninter.ui.account.games.instant.RECEIPT_LENGTH
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField

@Composable
fun InstantGameCompose(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameUiState,
    listener: (InstantGameAction) -> Unit
) {
    InstantGameContainer(campaignState) {
        when (uiState.type) {
            InstantGameType.CARD -> {
                // Next US
            }

            InstantGameType.NO_CARD -> {
                InstantGameRewardContainer(campaignState) {
                    InstantGameNoCard(campaignState, uiState, listener)
                }
            }

            InstantGameType.REWARD_LOSE,
            InstantGameType.REWARD_WIN -> {
                InstantGameRewardResultContainer(campaignState, listener) {
                    if (uiState.type == InstantGameType.REWARD_WIN) InstantGameRewardWin()
                    else InstantGameRewardLose()
                }
            }
        }
    }
    BackHandler(enabled = uiState.backHandlerEnabled) {
        listener.invoke(InstantGameAction.GoBack)
    }
}

@Composable
fun InstantGameNoCard(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameUiState,
    listener: (InstantGameAction) -> Unit
) {
    ItmCard(modifier = Modifier, withElevation = true) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            TextSubtitle(
                labelRes = R.string.games_instant_no_card_title,
                modifier = Modifier.fillMaxWidth()
            )
            TextContentLR(
                labelRes = R.string.games_instant_no_card_desc,
                modifier = Modifier.fillMaxWidth()
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                ItmOutlinedTextField(
                    value = uiState.receiptInfos.first,
                    onValueChange = {
                        listener.invoke(InstantGameAction.ReceiptNumberUpdate(it))
                    },
                    labelRes = R.string.games_instant_no_card_input_title,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    maxChars = RECEIPT_LENGTH,
                    trailingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_search_barcode_scan),
                            contentDescription = null,
                            modifier = Modifier
                                .clickable {
                                    listener.invoke(InstantGameAction.ScanReceipt)
                                }
                        )
                    }
                )
            }
            InstantGameButtonPlay(
                campaignState,
                uiState.receiptInfos.second,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiState.receiptInfos.second) listener.invoke(InstantGameAction.ValidateReceipt)
            }
        }
    }
}

@Preview
@Composable
fun InstantGameNoCardComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(InstantGameType.NO_CARD)
        ) {
        }
    }
}
