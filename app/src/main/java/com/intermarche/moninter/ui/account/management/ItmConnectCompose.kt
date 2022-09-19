package com.intermarche.moninter.ui.account.management

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.runtime.Composable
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
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlinedRadioButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.organisms.Loader
import com.intermarche.moninter.utils.dialPhoneNumber

@Composable
fun ItmConnectScreen(
    state: ItmConnectUiState,
    onSelectOption: (ItmConnectUiState.LocalCartOptions) -> Unit,
    onValidateLocalCartChoice: () -> Unit,
    onUserBlocked: () -> Unit
) {
    state.apply {
        if (checkLocalCart) {
            ItmDialogCustomContent(
                onDismissRequest = {},
                titleRes = R.string.delete_local_cart_before_auth_dialog_title,
                primaryActionLabelRes = R.string.validate,
                primaryAction = onValidateLocalCartChoice
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    TextContentMR(labelRes = R.string.delete_local_cart_before_auth_dialog_msg)
                    options.forEach { (option, label) ->
                        ItmOutlinedRadioButton(
                            isSelected = selectedLocalCartOption == option,
                            labelRes = label,
                            onSelected = { onSelectOption(option) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        if (isLoading) {
            Loader()
        }
        error?.let { errorState ->
            ItmDialog(error = errorState)
        }
        if (showAccountBlockedDialog) {
            AccountBlockedComposeDialog(onUserBlocked)
        }
    }
}

@Composable
fun AccountBlockedComposeDialog(onUserBlocked: () -> Unit) {
    val context = LocalContext.current
    ItmDialogCustomContent(
        onDismissRequest = onUserBlocked,
        titleRes = R.string.account_login_blocked_title,
        primaryActionLabelRes = R.string.understood
    ) {
        val annotatedText = buildAnnotatedString {
            append(stringResource(id = R.string.account_login_blocked_message_prefix))
            pushStringAnnotation(
                tag = SAV_TEL_TAG,
                annotation = stringResource(id = R.string.account_sav_phone_number_uri)
            )
            withStyle(
                style = SpanStyle(
                    color = ItmColors.red500,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(stringResource(id = R.string.account_sav_phone_number))
            }
            pop()
            append(stringResource(id = R.string.account_login_blocked_message_suffix))
        }

        ClickableText(
            text = annotatedText,
            style = ItmTextStyles.contentMR.copy(color = ItmColors.grey900),
            onClick = { offset ->
                annotatedText.getStringAnnotations(
                    tag = SAV_TEL_TAG,
                    start = offset,
                    end = offset
                ).firstOrNull()?.let { annotation ->
                    context.dialPhoneNumber(annotation.item.toUri())
                }
            },
            modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 16.dp)
        )
    }
}

private const val SAV_TEL_TAG = "SAV_PHONE_NUMBER"
