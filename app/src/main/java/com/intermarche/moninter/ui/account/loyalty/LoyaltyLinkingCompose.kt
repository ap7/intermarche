package com.intermarche.moninter.ui.account.loyalty

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkUiConfig.CARD_LENGTH
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyCardCreationTOSCompose
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField

@Composable
fun LoyaltyLinkingCompose(
    viewModel: LoyaltyLinkingViewModel,
    listener: (LoyaltyLinkingAction) -> Unit,
) {
    val uiState = viewModel.loyaltyFieldsState.collectAsState().value
    Column(
        verticalArrangement = spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.white)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ItmOutlinedTextField(
            value = uiState.cardNumber.value,
            onValueChange = { viewModel.updateCard(it) },
            labelRes = R.string.loyalty_linking_card_number,
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next,
            maxChars = CARD_LENGTH,
            singleLine = true,
            isError = uiState.cardNumber.isError,
            errorMessageRes = uiState.cardNumber.errorMessage,
            trailingIcon = {
                Icon(
                    painterResource(R.drawable.ic_search_barcode_scan),
                    contentDescription = null,
                    modifier = Modifier
                        .clickable { listener.invoke(LoyaltyLinkingAction.ScanCard) },
                )
            },
        )
        ItmOutlinedTextField(
            value = uiState.firstName.value,
            onValueChange = { viewModel.updateFirstName(it) },
            labelRes = R.string.full_form_field_firstname,
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            singleLine = true,
            isError = uiState.firstName.isError,
            errorMessageRes = uiState.firstName.errorMessage,
        )
        ItmOutlinedTextField(
            value = uiState.lastName.value,
            onValueChange = { viewModel.updateLastName(it) },
            labelRes = R.string.full_form_field_lastname,
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            singleLine = true,
            isError = uiState.lastName.isError,
            errorMessageRes = uiState.lastName.errorMessage,
        )
        ItmOutlinedTextField(
            value = uiState.birthDate.value,
            onValueChange = { },
            readOnly = true,
            onClick = { listener.invoke(LoyaltyLinkingAction.BirthDateChange) },
            labelRes = R.string.full_form_field_birthdate,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = uiState.birthDate.isError,
            errorMessageRes = uiState.birthDate.errorMessage,
        )
        LoyaltyCardCreationTOSCompose(
            uiState.tosChecked,
            { listener.invoke(LoyaltyLinkingAction.CheckTOS(it)) },
            { listener.invoke(LoyaltyLinkingAction.SeeTOS) },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ItmCard(
                modifier = Modifier,
                containerColor = ItmColors.grey100,
                withElevation = false,
            ) {
                Column(
                    verticalArrangement = spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    TextContentMB(labelRes = R.string.loyalty_linking_info_title)
                    TextContentMR(labelRes = R.string.loyalty_linking_info_message)
                    if (uiState.globalHelpAllowed) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    listener.invoke(LoyaltyLinkingAction.GoToFaq)
                                },
                        ) {
                            TextContentMB(
                                labelRes = R.string.loyalty_linking_faq_redirection,
                            )
                            Icon(
                                modifier = Modifier.size(16.dp),
                                painter = painterResource(id = R.drawable.chevron_right),
                                contentDescription = null,
                            )
                        }
                    }
                }
            }
            TextContentSR(
                labelRes = R.string.loyalty_linking_info_mandatory,
                textAlign = TextAlign.End,
                color = ItmColors.grey700,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        ItmFilledButton(
            labelRes = R.string.loyalty_linking_validate,
            enabled = uiState.ctaEnabled,
            onClick = { listener.invoke(LoyaltyLinkingAction.Validate) },
            modifier = Modifier.fillMaxWidth(),
            isLoading = uiState.ctaLoading,
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

object LoyaltyLinkUiConfig {
    const val CARD_LENGTH = 19
}
