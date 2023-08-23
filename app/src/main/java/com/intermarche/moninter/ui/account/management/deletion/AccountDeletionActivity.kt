package com.intermarche.moninter.ui.account.management.deletion

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.launch
import javax.inject.Inject

class AccountDeletionActivity : BaseActivity(R.layout.account_deletion_activity) {

    companion object {
        fun createIntent(source: Context): Intent {
            return source.intentFor<AccountDeletionActivity>()
        }
    }

    @Inject
    lateinit var factory: AccountDeletionViewModelFactory
    private val viewModel by viewModels<AccountDeletionViewModel> { factory }

    private val button by bindView<LoadingButton>(R.id.account_deletion_action)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        button.setOnClickListener {
            viewModel.deleteAccount()
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect {
                    when (it) {
                        is AccountDeletionUiState.FinishWithSuccess -> {
                            tagManager.tagEvent(
                                appellant = getString(R.string.interaction_delete_account),
                                eventLabel = getString(R.string.event_label_succes),
                            )
                            button.revertAnimation()
                            setResult(RESULT_OK)
                            finish()
                        }
                        is AccountDeletionUiState.Loading ->
                            button.startAnimation()
                        is AccountDeletionUiState.ShowError -> {
                            tagManager.tagEvent(
                                appellant = getString(R.string.interaction_delete_account),
                                eventLabel = getString(R.string.event_label_fail),
                            )
                            button.revertAnimation()
                            displaySnackbar(
                                messageRes = R.string.error_ws,
                                actionLabelRes = R.string.retry,
                                duration = Snackbar.LENGTH_LONG,
                            ) { viewModel.deleteAccount() }
                        }
                        is AccountDeletionUiState.Init -> Unit
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }
}
