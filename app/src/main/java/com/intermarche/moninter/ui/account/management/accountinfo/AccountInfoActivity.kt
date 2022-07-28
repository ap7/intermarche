package com.intermarche.moninter.ui.account.management.accountinfo

import android.content.Context
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.PaylineNotConfiguredException
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.address.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.credential.AccountCredentialsInfosActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

class AccountInfoActivity : NavigableActivity(R.layout.account_info_activity, Type.ACCOUNT) {

    companion object {
        const val MEANS_OF_PAYMENT_SCREEN_NAME = "screen_means_of_payment"
        fun createIntent(source: Context) = source.intentFor<AccountInfoActivity>()
    }

    @Inject
    lateinit var viewModelFactory: AccountInfoViewModelFactory
    private val viewModel by viewModels<AccountInfoViewModel> { viewModelFactory }

    private val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.account_info_layout).setContent {
            AccountInfoCompose(actionListener = actionListener, viewModel.isLoading)
        }
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

    private val actionListener: (AccountInfoEntries) -> Unit = { entry ->
        tagInteractions(entry.interactionLabel)
        when (entry) {
            AccountInfoEntries.PROFILE -> {
                accountProfileActivityLauncher.launch(
                    AccountProfileActivity.createIntent(this)
                )
            }
            AccountInfoEntries.ADDRESS -> {
                goTo(
                    AccountAddressesActivity.createIntent(this)
                )
            }
            AccountInfoEntries.CREDENTIALS -> {
                goTo(
                    AccountCredentialsInfosActivity.createIntent(this)
                )
            }
            AccountInfoEntries.CONSENT -> {
                goTo(
                    NotificationsActivity.createIntent(this)
                )
            }
            AccountInfoEntries.PAYMENT -> {
                openWallet()
            }
        }
    }

    private fun openWallet() {
        disposable += viewModel.observeAccountMeansOfPayment()
            .subscribe({
                tagManager.tagScreenView(MEANS_OF_PAYMENT_SCREEN_NAME)
                openCustomTab(it.redirectURL)
            }, {
                val message = if (it is PaylineNotConfiguredException) {
                    resources.getString(R.string.error_pel_not_configured)
                } else {
                    it.toCommonErrorString(resources)
                }
                displaySnackbar(
                    messageString = message,
                    duration = Snackbar.LENGTH_LONG,
                    view = contentView
                )
            })
    }

    private val accountProfileActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                RESULT_OK -> displaySnackbar(
                    messageRes = R.string.account_profile_update_success,
                    duration = Snackbar.LENGTH_LONG,
                    view = contentView
                )
            }
        }

    // TAGS
    private fun tagInteractions(label: String) {
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_sous_rubrique_mon_compte),
            eventLabel = label
        )
    }
}
