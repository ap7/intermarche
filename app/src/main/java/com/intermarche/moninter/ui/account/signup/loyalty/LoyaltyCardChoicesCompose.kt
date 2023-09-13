package com.intermarche.moninter.ui.account.signup.loyalty

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCheckBoxWithClickableText
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.shared.views.form.Field.LoyaltyCardField.MAX_CARD_NUMBER_LENGTH
import kotlinx.coroutines.flow.StateFlow

@Composable
fun LoyaltyCardChoicesCompose(
    state: StateFlow<UiLoyaltyState>,
    event: (LoyaltySingleEvent) -> Unit,
    hideSubtitle: Boolean = false,
) {
    val uiLoyaltyState = state.collectAsStateWithLifecycle().value
    Column(Modifier.fillMaxWidth()) {
        if (!hideSubtitle) {
            SubtitleB(labelRes = R.string.signup_loyalty_card_section_title)
        }
        Spacer(modifier = Modifier.height(16.dp))
        LoyaltyAttachCardOptionCompose(
            uiLoyaltyState.attachCardOption,
            {
                event.invoke(it)
            },
        )
        LoyaltyCardCreationOptionCompose(
            uiLoyaltyState.createCardOption,
            {
                event.invoke(it)
            },
        )
        LoyaltyNoCardOptionCompose(
            uiLoyaltyState.noCardOption,
            {
                event.invoke(it)
            },
        )
        if (uiLoyaltyState.isError) {
            Spacer(modifier = Modifier.height(8.dp))
            TextContentMR(
                labelRes = R.string.signup_loyalty_global_warning,
                color = ItmColors.errorColor,
            )
        }
    }
}

@Composable
fun LoyaltyCardCreationOptionCompose(
    cardOption: UiLoyaltyChoiceState.CardCreationOption,
    event: (LoyaltySingleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        ItmRadioButton(
            isSelected = cardOption.isChecked,
            labelRes = R.string.signup_loyalty_user_card_creation,
            onSelected = {
                event(
                    LoyaltySingleEvent.OnLoyaltyChoice(
                        cardOption.copy(
                            isChecked = true,
                            isError = cardOption.isCGUAccepted != true,
                        ),
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (cardOption.isChecked) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .border(
                        border = BorderStroke(width = 1.dp, color = ItmColors.outline),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .background(
                        color = ItmColors.blueGrey,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(16.dp),
            ) {
                Column {
                    TextContentMR(
                        labelRes = R.string.signup_loyalty_user_card_creation_title,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LoyaltyCardCreationTOSCompose(
                        cardOption.isCGUAccepted,
                        { event.invoke(LoyaltySingleEvent.OnCheckCGU(it)) },
                        { event.invoke(LoyaltySingleEvent.ShowCGU) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LoyaltyCardCreationTOSCompose(
    cguAccepted: Boolean?,
    checkCGU: (Boolean) -> Unit,
    seeTOS: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ItmCheckBoxWithClickableText(
            checked = cguAccepted == true,
            onCheckedChange = { checkCGU(cguAccepted?.not() ?: true) },
            labelAnnotatedString = buildAnnotatedString {
                val text =
                    stringResource(id = R.string.signup_loyalty_user_card_creation_description)
                val styledText =
                    stringResource(id = R.string.signup_loyalty_user_card_creation_link)
                append(text)
                addStyle(
                    SpanStyle(
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                    ),
                    start = text.indexOf(styledText),
                    end = text.indexOf(styledText) + styledText.length,
                )
            },
            onTextClick = { seeTOS() },
        )
        if (cguAccepted == false) {
            TextContentMR(
                labelRes = R.string.signup_loyalty_user_card_creation_warning,
                color = ItmColors.errorColor,
            )
        }
    }
}

@Composable
fun LoyaltyNoCardOptionCompose(
    noCardOption: UiLoyaltyChoiceState.NoCardOption,
    event: (LoyaltySingleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        ItmRadioButton(
            isSelected = noCardOption.isChecked,
            labelRes = R.string.signup_loyalty_user_not_interested,
            onSelected = {
                event(
                    LoyaltySingleEvent.OnLoyaltyChoice(
                        noCardOption.copy(
                            isChecked = true,
                        ),
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (noCardOption.isChecked) {
            Spacer(modifier = Modifier.height(8.dp))
            TextContentMR(
                labelRes = R.string.signup_loyalty_user_not_interested_description,
                modifier = Modifier
                    .border(
                        border = BorderStroke(width = 1.dp, color = ItmColors.outline),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .background(
                        color = ItmColors.blueGrey,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(16.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LoyaltyAttachCardOptionCompose(
    attachCardOption: UiLoyaltyChoiceState.AttachCardOption,
    event: (LoyaltySingleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        ItmRadioButton(
            isSelected = attachCardOption.isChecked,
            labelRes = R.string.signup_loyalty_user_has_card,
            onSelected = {
                event(
                    LoyaltySingleEvent.OnLoyaltyChoice(
                        attachCardOption.copy(
                            isChecked = true,
                            cardNumberError = AttachCardOptionErrors.EmptyCardNumber,
                            isError = attachCardOption.isCGUAccepted != true,
                        ),
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (attachCardOption.isChecked) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .border(
                        border = BorderStroke(width = 1.dp, color = ItmColors.outline),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .background(
                        color = ItmColors.blueGrey,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(16.dp),
            ) {
                ItmOutlinedTextField(
                    value = attachCardOption.cardNumber ?: "",
                    onValueChange = {
                        if (it.length <= MAX_CARD_NUMBER_LENGTH) {
                            event(LoyaltySingleEvent.OnCardNumberChange(it))
                        }
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { event(LoyaltySingleEvent.ScanCard) },
                            content = {
                                Icon(
                                    painter = painterResource(
                                        id = R.drawable.ic_search_barcode_scan,
                                    ),
                                    contentDescription = null,
                                )
                            },
                        )
                    },
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                attachCardOption.cardNumberError?.let {
                    val warningText = when (it) {
                        AttachCardOptionErrors.EmptyCardNumber ->
                            R.string.signup_loyalty_empty_card_number_warning

                        AttachCardOptionErrors.InvalidCardNumber ->
                            R.string.signup_loyalty_invalid_card_number_warning
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextContentMR(
                        labelRes = warningText,
                        color = ItmColors.errorColor,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LoyaltyCardCreationTOSCompose(
                    attachCardOption.isCGUAccepted,
                    { event.invoke(LoyaltySingleEvent.OnCheckCGU(it)) },
                    { event.invoke(LoyaltySingleEvent.ShowCGU) },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview
@Composable
fun LoyaltyNoCardOptionComposePreview() {
    MonInterTheme {
        Box(
            modifier = Modifier.fillMaxWidth(),
        ) {
            LoyaltyNoCardOptionCompose(
                UiLoyaltyChoiceState.NoCardOption(true),
                {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
fun LoyaltyCardCreationOptionComposePreview() {
    MonInterTheme {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            LoyaltyCardCreationOptionCompose(
                UiLoyaltyChoiceState.CardCreationOption(true, false),
                {},
                modifier = Modifier.padding(16.dp),
            )
            LoyaltyCardCreationOptionCompose(
                UiLoyaltyChoiceState.CardCreationOption(
                    true,
                    false,
                    true,
                ),
                {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
fun LoyaltyAttachCardOptionComposePreview() {
    MonInterTheme {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            LoyaltyAttachCardOptionCompose(
                UiLoyaltyChoiceState.AttachCardOption(true, "73762864"),
                {},
                modifier = Modifier.padding(16.dp),
            )

            LoyaltyAttachCardOptionCompose(
                UiLoyaltyChoiceState.AttachCardOption(
                    true,
                    "34",
                    AttachCardOptionErrors.InvalidCardNumber,
                ),
                {},
                modifier = Modifier.padding(16.dp),
            )

            LoyaltyAttachCardOptionCompose(
                UiLoyaltyChoiceState.AttachCardOption(
                    true,
                    "",
                    AttachCardOptionErrors.EmptyCardNumber,
                ),
                {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
