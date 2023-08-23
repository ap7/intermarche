package com.intermarche.moninter.ui.account.management.accountinfo

import android.content.Context
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.PaylineNotConfiguredException
import com.intermarche.moninter.ui.BaseActivity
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
import kotlinx.coroutines.launch
import javax.inject.Inject

class AccountInfoActivity : BaseActivity(R.layout.account_info_activity) {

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
            AccountInfoCompose(
                actionListener = actionListener,
                loading = viewModel.isLoading,
                accountInfoEntries = AccountInfoEntries.values().filter { it.isVisible }.toList(),
            )
        }
        collectEvents()
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        is AccountInfoViewModel.SingleEvent.FetchWalletFailure -> {
                            val message = if (it.throwable is PaylineNotConfiguredException) {
                                resources.getString(R.string.error_pel_not_configured)
                            } else {
                                it.throwable.toCommonErrorString(resources)
                            }
                            displaySnackbar(
                                messageString = message,
                                duration = Snackbar.LENGTH_LONG,
                                view = rootView,
                            )
                        }

                        is AccountInfoViewModel.SingleEvent.FetchWalletSuccess -> {
                            tagManager.tagScreenView(MEANS_OF_PAYMENT_SCREEN_NAME)
                            openCustomTab(it.url)
                        }
                    }
                }
            }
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
                    AccountProfileActivity.createIntent(this),
                )
            }

            AccountInfoEntries.ADDRESS -> {
                goTo(
                    AccountAddressesActivity.createIntent(this),
                )
            }

            AccountInfoEntries.CREDENTIALS -> {
                goTo(
                    AccountCredentialsInfosActivity.createIntent(this),
                )
            }

            AccountInfoEntries.CONSENT -> {
                goTo(
                    NotificationsActivity.createIntent(this),
                )
            }

            AccountInfoEntries.PAYMENT -> {
                viewModel.fetchAccountMeansOfPayment()
            }
        }
    }

    private val accountProfileActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                RESULT_OK -> displaySnackbar(
                    messageRes = R.string.account_profile_update_success,
                    duration = Snackbar.LENGTH_LONG,
                    view = rootView,
                )
            }
        }

    // TAGS
    private fun tagInteractions(label: String) {
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_sous_rubrique_mon_compte),
            eventLabel = label,
        )
    }
}
