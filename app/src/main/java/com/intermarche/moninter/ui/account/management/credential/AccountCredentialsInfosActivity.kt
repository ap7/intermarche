package com.intermarche.moninter.ui.account.management.credential

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.credential.ui.AccountCredentialInfosAction
import com.intermarche.moninter.ui.account.management.credential.ui.AccountCredentialsInfosScreenCompose
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountCredentialsInfosActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountCredentialsInfosActivity>()
    }

    @Inject
    lateinit var viewModelFactory: AccountCredentialInfosViewModelFactory
    private val viewModel by viewModels<AccountCredentialInfosViewModel> { viewModelFactory }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            AccountCredentialsInfosScreenCompose(viewModel.uiState) { action ->
                when (action) {
                    AccountCredentialInfosAction.NavigateToChangeMail -> goTo(
                        AccountChangeMailActivity.createIntent(this)
                    )
                    AccountCredentialInfosAction.NavigateToChangePassword -> goTo(
                        AccountChangePasswordActivity.createIntent(this)
                    )
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
