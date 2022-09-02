package com.intermarche.moninter.ui.account.management.credential

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.credential.ui.AccountChangeMailForm
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.molecules.ItmRetrySnackbarHost
import com.intermarche.moninter.ui.designsystem.molecules.ShowGenericErrorSnackBar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountChangeMailActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountChangeMailActivity>()
    }

    @Inject
    lateinit var viewModelFactory: AccountChangeMailViewModelFactory
    private val viewModel by viewModels<AccountChangeMailViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            val scaffoldState = rememberScaffoldState()
            MonInterTheme {
                Scaffold(
                    modifier = Modifier,
                    scaffoldState = scaffoldState,
                    snackbarHost = ItmRetrySnackbarHost()
                ) {
                    val uiDataState: State<AccountChangeMailForm> =
                        viewModel.uiState.collectAsState()
                    uiDataState.value.let { uiData ->
                        AccountChangeMailForm(form = uiData, onEmailInputChange = {
                            viewModel.updateUserInput(it)
                        }, onChangeMailClick = {
                            viewModel.changeAccountEmail()
                        })
                        ShowMailChangedDialog(uiData)
                        ShowUsedEmailErrorDialog(uiData = uiData)
                        ShowGlobalErrorSnackBar(uiData, scaffoldState)
                    }
                }
            }
        }
    }

    private fun tagEMailChangeStatus(isSuccess: Boolean) {
        tagManager.tagEvent(
            getString(R.string.interaction_change_email),
            getString(if (isSuccess) R.string.interaction_success else R.string.interaction_error)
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
                primaryActionLabelRes = R.string.understood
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
                primaryActionLabelRes = R.string.account_credentials_used_email_error_action
            )
        }
    }

    @Composable
    private fun ShowGlobalErrorSnackBar(
        uiData: AccountChangeMailForm,
        scaffoldState: ScaffoldState
    ) {
        if (uiData.hasGlobalError) {
            tagEMailChangeStatus(false)
            ShowGenericErrorSnackBar(
                scaffoldState,
                onDismiss = {
                    viewModel.onErrorMessageDismissed()
                },
                onRetry = {
                    viewModel.onErrorMessageDismissed()
                    viewModel.changeAccountEmail()
                }
            )
        }
    }
}
