package com.intermarche.moninter.ui.order.mkp.contact.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactFormFragment.Companion.MESSAGE_MAX_LENGTH
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactFormFragment.Companion.MESSAGE_SUBJECT_MIN_LENGTH
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactFormFragment.Companion.SUBJECT_MAX_LENGTH
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactFormViewModel
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactFormViewModel.ContactFormAction
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ContactFormScreen(
    viewModel: MkpSellerContactFormViewModel,
    action: (ContactFormAction) -> Unit,
) {
    MonInterTheme {
        ContactFormComposable(viewModel.state) {
            action(it)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormComposable(
    state: StateFlow<MkpSellerContactFormViewModel.ContactFormState>,
    action: (ContactFormAction) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val uiState = state.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize()) {
        SubjectCompose(
            subject = uiState.value.subject,
            isReadOnly = uiState.value.isReplyFlow,
            maxLength = SUBJECT_MAX_LENGTH,
            onSubjectChange = {
                action(ContactFormAction.ChangeSubject(it))
            },
        )
        TextField(
            value = uiState.value.message,
            onValueChange = {
                if (it.length <= MESSAGE_MAX_LENGTH) {
                    action(ContactFormAction.ChangeMessage(it))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1F),
            colors = TextFieldDefaults.textFieldColors(
                containerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
        )
        val message = uiState.value.message
        val subject = uiState.value.subject
        val isSendMessageEnabled = message.length >= MESSAGE_SUBJECT_MIN_LENGTH &&
            message.isNotBlank() && subject.length >= MESSAGE_SUBJECT_MIN_LENGTH &&
            subject.isNotBlank()
        ContactFormSubmitComposable(
            isEnabled = isSendMessageEnabled,
            currentLength = message.length,
            maxLength = MESSAGE_MAX_LENGTH,
        ) {
            focusManager.clearFocus(true)
            action(ContactFormAction.SendMessage(uiState.value))
        }
    }
    if (uiState.value.isLoading) {
        ItmLoaderLarge()
    } else if (uiState.value.isError) {
        action(ContactFormAction.ShowErrorDialog)
    }
    uiState.value.createdThreadId?.let {
        action(ContactFormAction.ShowCreatedDiscussionDetail(it))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectCompose(
    subject: String,
    maxLength: Int,
    isReadOnly: Boolean = false,
    onSubjectChange: (String) -> Unit,
) {
    ItmDivider()
    Row(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
    ) {
        TextContentMB(
            labelString = stringResource(id = R.string.order_mkp_contact_seller_subject_prefix),
            modifier = Modifier.align(Alignment.CenterVertically),
        )
        TextField(
            value = subject,
            singleLine = true,
            onValueChange = {
                if (it.length <= maxLength) {
                    onSubjectChange.invoke(it)
                }
            },
            modifier = Modifier.align(Alignment.CenterVertically),
            colors = TextFieldDefaults.textFieldColors(
                containerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
            readOnly = isReadOnly,
        )
    }
    ItmDivider()
}

@Composable
fun ContactFormSubmitComposable(
    isEnabled: Boolean,
    currentLength: Int,
    maxLength: Int,
    onSubmit: () -> Unit,
) {
    ItmDivider()
    Row(
        horizontalArrangement = Arrangement.End,
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        TextContentSR(
            labelString = stringResource(
                id = R.string.order_mkp_contact_seller_mail_length,
                currentLength,
                maxLength,
            ),
            modifier = Modifier.align(Alignment.CenterVertically),
        )
        Spacer(modifier = Modifier.width(16.dp))
        ItmFilledButton(
            labelRes = R.string.send,
            onClick = { onSubmit() },
            modifier = Modifier.align(Alignment.CenterVertically),
            enabled = isEnabled,
        )
    }
    ItmDivider()
}

@Preview
@Composable
fun PreviewContactFormSubmitComposable() {
    MonInterTheme {
        Column(verticalArrangement = Arrangement.SpaceEvenly) {
            ContactFormSubmitComposable(
                isEnabled = true,
                currentLength = 12,
                maxLength = 1000,
                onSubmit = {},
            )
            ContactFormSubmitComposable(
                isEnabled = false,
                currentLength = 0,
                maxLength = 1000,
                onSubmit = {},
            )
        }
    }
}

@Preview
@Composable
fun PreviewSubjectCompose() {
    MonInterTheme {
        Box(modifier = Modifier.padding(vertical = 16.dp)) {
            SubjectCompose(subject = "Commande N°OZF5PTDNE-2-A", 200, false, {})
        }
    }
}
