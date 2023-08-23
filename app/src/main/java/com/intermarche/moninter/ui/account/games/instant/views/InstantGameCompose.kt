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
import com.intermarche.moninter.ui.account.games.instant.InstantGameCardState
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
    gameState: InstantGameUiState,
    loyaltyCardState: UiLoyaltyState,
    cardSessionsState: InstantGameCardState,
    listener: (InstantGameAction) -> Unit,
    event: (LoyaltySingleEvent) -> Unit,
) {
    InstantGameContainer(campaignState, gameState, listener) {
        when (gameState.type) {
            InstantGameType.CARD -> {
                InstantGameRewardContainer(campaignState, listener) {
                    InstantGameCardSessions(campaignState, gameState, cardSessionsState, listener)
                }
            }

            InstantGameType.INPUT -> {
                InstantGameRewardContainer(campaignState, listener) {
                    if (gameState.playError) {
                        InstantGameErrorNoCard()
                    } else {
                        InstantGameNoCard(campaignState, gameState, listener)
                    }
                }
            }

            InstantGameType.REWARD -> {
                InstantGameRewardResultContainer(
                    campaignState,
                    gameState,
                    cardSessionsState,
                    loyaltyCardState,
                    listener,
                    event,
                ) {
                    if (gameState.winnerStatus) InstantGameRewardWin() else InstantGameRewardLose()
                }
            }

            InstantGameType.CARD_CREATED -> {
                InstantGameCardCreated(listener)
            }
        }
        BackHandler(enabled = gameState.backHandlerEnabled) {
            listener.invoke(InstantGameAction.ResetStep)
        }
    }
}

@Composable
fun InstantGameCardCreation(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameUiState,
    cardUiState: UiLoyaltyState,
    event: (LoyaltySingleEvent) -> Unit,
    listener: (InstantGameAction) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize(),
    ) {
        ItmCard(
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 24.dp),
            withElevation = true,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 16.dp),
            ) {
                TextTitle1(
                    labelRes = R.string.games_instant_reward_no_card_cta,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    painter = painterResource(id = R.drawable.img_fid_card),
                    contentDescription = "",
                    modifier = Modifier.width(96.dp),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    LoyaltyAttachCardOptionCompose(
                        cardUiState.attachCardOption,
                        {
                            event.invoke(it)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LoyaltyCardCreationOptionCompose(
                        cardUiState.createCardOption,
                        {
                            event.invoke(it)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                InstantGameRegularButton(
                    R.string.games_instant_reward_no_card_cta_wording,
                    campaignState,
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    enabled = uiState.cardCreationValid,
                ) {
                    listener.invoke(InstantGameAction.AddCardToAccount)
                }
            }
        }
    }
}

@Composable
fun InstantGameCardCreated(
    listener: (InstantGameAction) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 24.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
        ) {
            GameTextTitle2(stringResource(id = R.string.games_instant_card_created_title))
            Spacer(modifier = Modifier.height(32.dp))
            TextDisplay(
                labelRes = R.string.games_instant_card_created_subtitle,
                color = ItmColors.white,
                textAlign = TextAlign.Center,
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
        ) {
            SecondaryOutlinedButtonWhite(
                stringResource(id = R.string.games_instant_card_created_account),
                {
                    listener.invoke(InstantGameAction.GoAccount)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
        }
    }
}

@Composable
fun InstantGameNoCard(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameUiState,
    listener: (InstantGameAction) -> Unit,
) {
    ItmCard(modifier = Modifier, withElevation = true) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            TextSubtitle(
                labelRes = R.string.games_instant_no_card_title,
                modifier = Modifier.fillMaxWidth(),
            )
            TextContentLR(
                labelRes = R.string.games_instant_no_card_desc,
                modifier = Modifier.fillMaxWidth(),
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                ItmOutlinedTextField(
                    value = uiState.receiptInfos.receiptValue,
                    onValueChange = {
                        listener.invoke(InstantGameAction.ReceiptNumberUpdate(it))
                    },
                    labelRes = R.string.games_instant_no_card_input_title,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    maxChars = RECEIPT_LENGTH,
                    singleLine = true,
                    isError = uiState.receiptInfos.hasInputErrorMessage(),
                    errorMessageRes = R.string.games_instant_error_input,
                    trailingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_search_barcode_scan),
                            contentDescription = null,
                            modifier = Modifier
                                .clickable {
                                    listener.invoke(InstantGameAction.ScanReceipt)
                                },
                        )
                    },
                )
            }
            InstantGameButtonPlay(
                campaignState,
                !uiState.receiptInfos.hasError(),
                uiState.playLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                listener.invoke(InstantGameAction.ValidateReceipt())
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
            InstantGameUiState(type = InstantGameType.INPUT),
            UiLoyaltyState(),
            InstantGameCardState(),
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun InstantGameRewardLoseComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(type = InstantGameType.REWARD),
            UiLoyaltyState(),
            InstantGameCardState(),
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun InstantGameRewardWinComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(type = InstantGameType.REWARD, winnerStatus = true),
            UiLoyaltyState(),
            InstantGameCardState(),
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun InstantGameCardCreatedComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(type = InstantGameType.CARD_CREATED),
            UiLoyaltyState(),
            InstantGameCardState(),
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun InstantGameErrorCampaignPreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(error = true),
            InstantGameUiState(type = InstantGameType.CARD_CREATED),
            UiLoyaltyState(),
            InstantGameCardState(),
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun InstantGameLoadingCampaignPreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(loading = true),
            InstantGameUiState(type = InstantGameType.CARD_CREATED),
            UiLoyaltyState(),
            InstantGameCardState(),
            {},
            {},
        )
    }
}
