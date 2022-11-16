package com.intermarche.moninter.ui.account.management.credential.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountChangeMailForm(
    form: AccountChangeMailForm,
    onEmailInputChange: (String) -> Unit = {},
    onChangeMailClick: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            value = form.emailInput,
            onValueChange = onEmailInputChange,
            label = { Text(text = stringResource(id = R.string.account_credentials_email_new)) },
            isError = !form.isInputValid,
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(
                autoCorrect = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Send
            ),
            keyboardActions = KeyboardActions(onSend = {
                focusManager.clearFocus(true)
                if (!form.isLoading) {
                    onChangeMailClick()
                }
            }),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = ItmColors.grey500,
                focusedLabelColor = ItmColors.grey500

            )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            // Error message not yet supported
            form.errorMessage?.takeUnless { form.isInputValid }?.let {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 16.dp)
                        .padding(start = 16.dp, end = 12.dp)
                ) {
                    CompositionLocalProvider(
                        LocalTextStyle provides LocalTextStyle.current.copy(
                            fontSize = 12.sp,
                            color = if (!form.isInputValid) {
                                MaterialTheme.colorScheme.error
                            } else {
                                LocalTextStyle.current.color
                            }
                        )
                    ) {
                        Text(
                            stringResource(id = it),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            ItmFilledButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 72.dp, horizontal = 24.dp),
                onClick = {
                    if (!form.isLoading) {
                        focusManager.clearFocus()
                        onChangeMailClick()
                    }
                },
                labelString = stringResource(R.string.account_profile_cta).uppercase()
            )
        }
    }
}

@Composable
@Preview
private fun PreviewAccountChangeMailForm() {
    MonInterTheme {
        AccountChangeMailForm(AccountChangeMailForm(emailInput = "test@test.fr")) {}
    }
}

@Composable
@Preview
private fun PreviewAccountChangeMailFormError() {
    MonInterTheme {
        AccountChangeMailForm(
            AccountChangeMailForm(
                emailInput = "testTest",
                isInputValid = false,
                errorMessage = R.string.signup_error_invalid_email
            )
        )
    }
}

@Composable
@Preview
private fun PreviewAccountChangeMailFormLoading() {
    MonInterTheme {
        AccountChangeMailForm(
            AccountChangeMailForm(
                emailInput = "test@test.fr",
                isInputValid = true,
                isLoading = true
            )
        )
    }
}
