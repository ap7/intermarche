package com.intermarche.moninter.ui.account.management.credential.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import kotlinx.coroutines.flow.StateFlow
import com.intermarche.moninter.ui.State as UiState

@Composable
fun AccountCredentialsInfosScreenCompose(
    uiStateFlow: StateFlow<UiState<List<AccountCredentialItem>>>,
    actionListener: (AccountCredentialInfosAction) -> Unit = {},
) {
    val uiData: State<UiState<List<AccountCredentialItem>>> = uiStateFlow.collectAsStateWithLifecycle()

    MonInterTheme {
        when (val uiState = uiData.value) {
            is UiState.Success -> AccountCredentialsContent(uiState.data, actionListener)
            else -> ItmLoaderLarge()
        }
    }
}

@Composable
fun AccountCredentialsContent(
    accountCredentialItems: List<AccountCredentialItem>,
    actionListener: (AccountCredentialInfosAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        accountCredentialItems.forEach { entry ->
            AccountCredentialsItemContent(entry) {
                actionListener(entry.actionType)
            }
        }
    }
}

@Composable
fun AccountCredentialsItemContent(
    item: AccountCredentialItem,
    actionListener: (AccountCredentialInfosAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(),
    ) {
        Row(
            modifier = Modifier
                .background(ItmColors.grey50)
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = stringResource(item.title), style = MaterialTheme.typography.bodyLarge)
            ItmTextButton(
                labelRes = item.actionLabel,
                onClick = { actionListener.invoke(item.actionType) },
            )
        }
        Text(
            modifier = Modifier.padding(16.dp),
            text = item.description,
            style = MaterialTheme.typography.bodyLarge.copy(color = ItmColors.shadeBlack55),
        )
        Divider(color = ItmColors.outline)
    }
}

@Preview
@Composable
fun PreviewAccountCredentialInfosItem() {
    val fakeData = AccountCredentialItem(
        title = R.string.account_creadential_infos_email_title,
        actionLabel = R.string.account_creadential_infos_email_cta_label,
        description = "test@test.fr",
        actionType = AccountCredentialInfosAction.NavigateToChangeMail,
    )
    MonInterTheme {
        AccountCredentialsItemContent(fakeData) {
        }
    }
}
