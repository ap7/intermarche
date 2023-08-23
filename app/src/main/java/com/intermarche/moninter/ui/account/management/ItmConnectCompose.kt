package com.intermarche.moninter.ui.account.management

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlinedRadioButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.utils.dialPhoneNumber

@Composable
fun ItmConnectScreen(
    state: ItmConnectUiState,
    onSelectOption: (MergeCartsOnAuthUseCase.MergeOptions) -> Unit,
    onValidateLocalCartChoice: () -> Unit,
    onUserBlocked: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        state.apply {
            if (checkLocalCart) {
                if (isLegacyMergeCarts) {
                    CheckLocalCartDialogLegacy(
                        state = state,
                        onSelectOption = onSelectOption,
                        onValidateLocalCartChoice = onValidateLocalCartChoice,
                    )
                } else {
                    CheckLocalCartDialog(
                        state = state,
                        onSelectOption = onSelectOption,
                        onValidateLocalCartChoice = onValidateLocalCartChoice,
                    )
                }
            }
            if (isLoading) {
                ItmLoaderLarge()
            }
            error?.let { errorState ->
                ItmDialog(error = errorState)
            }
            if (showAccountBlockedDialog) {
                AccountBlockedComposeDialog(onUserBlocked)
            }
        }
    }
}

@Composable
private fun CheckLocalCartDialogLegacy(
    state: ItmConnectUiState,
    onSelectOption: (MergeCartsOnAuthUseCase.MergeOptions) -> Unit,
    onValidateLocalCartChoice: () -> Unit,
) {
    with(state) {
        ItmDialogCustomContent(
            onDismissRequest = {},
            titleRes = R.string.delete_local_cart_before_auth_dialog_title,
            primaryActionLabelRes = R.string.validate,
            primaryAction = onValidateLocalCartChoice,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                TextContentMR(labelRes = R.string.delete_local_cart_before_auth_dialog_msg)
                options.forEach { option ->
                    ItmOutlinedRadioButton(
                        isSelected = selectedLocalCartOption == option.type,
                        labelRes = option.label,
                        onSelected = { onSelectOption(option.type) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckLocalCartDialog(
    state: ItmConnectUiState,
    onSelectOption: (MergeCartsOnAuthUseCase.MergeOptions) -> Unit,
    onValidateLocalCartChoice: () -> Unit,
) {
    with(state) {
        ItmDialogCustomContent(
            onDismissRequest = {},
            titleRes = R.string.merge_carts_on_auth_dialog_title,
            primaryActionLabelRes = R.string.validate,
            primaryAction = onValidateLocalCartChoice,
        ) {
            Column(
                verticalArrangement = spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                TextContentMR(labelRes = R.string.merge_carts_on_auth_dialog_msg)
                options.forEach { option ->
                    ItmOutlinedRadioButton(
                        isSelected = selectedLocalCartOption == option.type,
                        onSelected = { onSelectOption(option.type) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.CenterVertically),
                            verticalArrangement = spacedBy(2.dp),
                        ) {
                            TextContentMSB(
                                labelRes = option.label,
                            )
                            option.details?.let { TextContentMR(labelResData = it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountBlockedComposeDialog(onUserBlocked: () -> Unit) {
    val context = LocalContext.current
    ItmDialogCustomContent(
        onDismissRequest = onUserBlocked,
        titleRes = R.string.account_login_blocked_title,
        primaryActionLabelRes = R.string.understood,
    ) {
        val annotatedText = buildAnnotatedString {
            append(stringResource(id = R.string.account_login_blocked_message_prefix))
            pushStringAnnotation(
                tag = SAV_TEL_TAG,
                annotation = stringResource(id = R.string.account_sav_phone_number_uri),
            )
            withStyle(
                style = SpanStyle(
                    color = ItmColors.primary,
                    fontWeight = FontWeight.Bold,
                ),
            ) {
                append(stringResource(id = R.string.account_sav_phone_number))
            }
            pop()
            append(stringResource(id = R.string.account_login_blocked_message_suffix))
        }

        ClickableText(
            text = annotatedText,
            style = ItmTextStyles.contentMR.copy(color = ItmColors.defaultTextColor),
            onClick = { offset ->
                annotatedText.getStringAnnotations(
                    tag = SAV_TEL_TAG,
                    start = offset,
                    end = offset,
                ).firstOrNull()?.let { annotation ->
                    context.dialPhoneNumber(annotation.item.toUri())
                }
            },
            modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 16.dp),
        )
    }
}

private const val SAV_TEL_TAG = "SAV_PHONE_NUMBER"
