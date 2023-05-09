package com.intermarche.moninter.ui.account.games.instant.views

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.games.instant.InstantGameAction
import com.intermarche.moninter.ui.account.games.instant.InstantGameThemeUiState
import com.intermarche.moninter.ui.account.games.instant.InstantGameType
import com.intermarche.moninter.ui.account.games.instant.InstantGameUiState
import com.intermarche.moninter.ui.account.games.instant.RECEIPT_LENGTH
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyAttachCardOptionCompose
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyCardCreationOptionCompose
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltySingleEvent
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonWhite
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.gamesDesignSystem.GameTextTitle2

@Composable
fun InstantGameCompose(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameUiState,
    cardUiState: UiLoyaltyState,
    listener: (InstantGameAction) -> Unit,
    event: (LoyaltySingleEvent) -> Unit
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

            InstantGameType.CARD_CREATION -> {
                InstantGameContainer(campaignState) {
                    InstantGameCardCreation(campaignState, uiState, cardUiState, event, listener)
                }
            }

            InstantGameType.CARD_CREATED -> {
                InstantGameContainer(campaignState) {
                    InstantGameCardCreated(listener)
                }
            }
        }
        BackHandler(enabled = uiState.backHandlerEnabled) {
            listener.invoke(InstantGameAction.GoBack)
        }
    }
}

@Composable
fun InstantGameCardCreation(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameUiState,
    cardUiState: UiLoyaltyState,
    event: (LoyaltySingleEvent) -> Unit,
    listener: (InstantGameAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(128.dp))
        ItmCard(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
            withElevation = true
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 16.dp)
            ) {
                TextTitle1(
                    labelRes = R.string.games_instant_reward_no_card_cta,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    painter = painterResource(id = R.drawable.img_fid_card),
                    contentDescription = "",
                    modifier = Modifier.width(96.dp)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    LoyaltyAttachCardOptionCompose(
                        cardUiState.attachCardOption,
                        {
                            event.invoke(it)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LoyaltyCardCreationOptionCompose(
                        cardUiState.createCardOption,
                        {
                            event.invoke(it)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                InstantGameRegularButton(
                    R.string.games_instant_reward_no_card_cta,
                    campaignState,
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    enabled = uiState.cardCreationValid
                ) {
                    listener.invoke(InstantGameAction.AddCardToAccount)
                }
            }
        }
    }
}

@Composable
fun InstantGameCardCreated(
    listener: (InstantGameAction) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
        ) {
            GameTextTitle2(stringResource(id = R.string.games_instant_card_created_title))
            Spacer(modifier = Modifier.height(32.dp))
            TextDisplay(
                labelRes = R.string.games_instant_card_created_subtitle,
                color = ItmColors.white,
                textAlign = TextAlign.Center
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            SecondaryOutlinedButtonWhite(
                stringResource(id = R.string.games_instant_card_created_account), {
                    listener.invoke(InstantGameAction.GoAccount)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )
            TextSubtitle(
                labelRes = R.string.games_instant_reward_no_card_play_again,
                textAlign = TextAlign.Center,
                color = ItmColors.white,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .clickable {
                        listener.invoke(InstantGameAction.ResetStep)
                    }
            )
        }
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
private fun InstantGameNoCardComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(InstantGameType.NO_CARD),
            UiLoyaltyState(), {}, {}
        )
    }
}

@Preview
@Composable
private fun InstantGameRewardLoseComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(InstantGameType.REWARD_LOSE),
            UiLoyaltyState(), {}, {}
        )
    }
}

@Preview
@Composable
private fun InstantGameRewardWinComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(InstantGameType.REWARD_WIN),
            UiLoyaltyState(), {}, {}
        )
    }
}

@Preview
@Composable
private fun InstantGameCardCreationComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(InstantGameType.CARD_CREATION),
            UiLoyaltyState(), {}, {}
        )
    }
}

@Preview
@Composable
private fun InstantGameCardCreatedComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(InstantGameType.CARD_CREATED),
            UiLoyaltyState(), {}, {}
        )
    }
}
