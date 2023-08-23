package com.intermarche.moninter.ui.account.management.credential

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.credential.ui.AccountChangeMailForm
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.utils.ItmSnackbarHost
import com.intermarche.moninter.ui.utils.ShowGenericErrorSnackBar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountChangeMailActivity :
    BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountChangeMailActivity>()
    }

    @Inject
    lateinit var viewModelFactory: AccountChangeMailViewModelFactory
    private val viewModel by viewModels<AccountChangeMailViewModel> { viewModelFactory }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                Scaffold(
                    modifier = Modifier,
                    snackbarHost = { ItmSnackbarHost(snackbarHostState) },
                ) {
                    val uiDataState: State<AccountChangeMailForm> =
                        viewModel.uiState.collectAsStateWithLifecycle()
                    uiDataState.value.let { uiData ->
                        AccountChangeMailForm(form = uiData, onEmailInputChange = {
                            viewModel.updateUserInput(it)
                        }, onChangeMailClick = {
                            viewModel.changeAccountEmail()
                        })
                        ShowMailChangedDialog(uiData)
                        ShowUsedEmailErrorDialog(uiData = uiData)
                        ShowGlobalErrorSnackBar(uiData, snackbarHostState)
                    }
                }
            }
        }
    }

    private fun tagEMailChangeStatus(isSuccess: Boolean) {
        tagManager.tagEvent(
            getString(R.string.interaction_change_email),
            getString(if (isSuccess) R.string.interaction_success else R.string.interaction_error),
        )
    }

    @Composable
    fun ShowMailChangedDialog(uiData: AccountChangeMailForm) {
        if (uiData.showConfirmationDialog) {
            tagEMailChangeStatus(true)
            ItmDialog(
                onDismissRequest = {
                    finish()
                },
                titleRes = R.string.account_credentials_modify_email_title,
                messageRes = R.string.account_credentials_modify_email_desc,
                primaryActionLabelRes = R.string.understood,
            )
        }
    }

    @Composable
    fun ShowUsedEmailErrorDialog(uiData: AccountChangeMailForm) {
        if (uiData.showUsedEmailErrorDialog) {
            ItmDialog(
                onDismissRequest = {
                    viewModel.onErrorMessageDismissed()
                },
                titleRes = R.string.account_credentials_used_email_error_title,
                messageRes = R.string.account_credentials_used_email_error_desc,
                primaryActionLabelRes = R.string.account_credentials_used_email_error_action,
            )
        }
    }

    @Composable
    private fun ShowGlobalErrorSnackBar(
        uiData: AccountChangeMailForm,
        scaffoldState: SnackbarHostState,
    ) {
        if (uiData.hasGlobalError) {
            tagEMailChangeStatus(false)
            ShowGenericErrorSnackBar(
                scaffoldState,
                messageLabel = R.string.error_ws,
                actionLabel = R.string.retry,
                onDismiss = {
                    viewModel.onErrorMessageDismissed()
                },
                onRetry = {
                    viewModel.onErrorMessageDismissed()
                    viewModel.changeAccountEmail()
                },
            )
        }
    }
}
