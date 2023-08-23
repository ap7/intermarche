package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.domain.account.UpdateAccountException.Companion.ERROR_LINKED
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.domain.loyalty.shouldRedirectToSav
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LsCardFlow
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.tos.BaseTosFragment
import com.intermarche.moninter.ui.tos.ToSWebView.OnScrollListener
import com.intermarche.moninter.ui.utils.error.toMessageRes
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.launch
import javax.inject.Inject

class LoyaltyTosFragment : BaseTosFragment<LoyaltyFlowViewModel>() {
    @Inject
    override lateinit var viewModel: LoyaltyFlowViewModel
    override fun inject() {
        injector.signUpComponent().inject(this)
    }
}

class LoyaltyTosActivity : LoyaltyFlowActivity(R.layout.loyalty_tos_activity), OnScrollListener {

    companion object {
        private const val READ_ONLY_KEY = "READ_ONLY_KEY"
        private const val TOS_WITH_RESULT_KEY = "TOS_WITH_RESULT_KEY"
        const val TOS_EXTRA_KEY = "TOS_EXTRA_KEY"
        private const val CARD_CREATION_SCREEN_NAME = "creation_carte_fid_cgu_carte_fid"
        private const val CARD_LINKING_SCREEN_NAME = "rattachement_carte_fid_cgu_carte_fid"
        fun createIntent(source: Context, readOnly: Boolean = false, withResult: Boolean = false) =
            source.intentFor<LoyaltyTosActivity>().apply {
                putExtra(READ_ONLY_KEY, readOnly)
                putExtra(TOS_WITH_RESULT_KEY, withResult)
            }
    }

    // ================================================
    // Fields
    // ================================================

    @Inject
    override lateinit var viewModel: LoyaltyFlowViewModel

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    private val button by bindView<LoadingButton>(R.id.loyalty_tos_accept_button)
    private var alertDialog: AlertDialog? = null
    private var isCardOperational = false
    private val compositeDisposable = CompositeDisposable()
    private var isReadOnly = false
    private var tosWithResult = false

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        isReadOnly = intent.getBooleanExtra(READ_ONLY_KEY, false)
        tosWithResult = intent.getBooleanExtra(TOS_WITH_RESULT_KEY, false)
        super.onCreate(savedInstanceState)
        isCardOperational = viewModel.flowType is LINKING
        supportFragmentManager.commit {
            add(R.id.tos_container, LoyaltyTosFragment())
        }
        initViews()
        manageSingleEvent()
    }

    private fun manageSingleEvent() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        is SingleEvent.DetachCardFailure -> onError(it.throwable)
                        SingleEvent.DetachCardSuccess -> {
                            tagManager.tagEvent(
                                getString(R.string.interaction_loyalty_new_card),
                                if (isCardOperational) {
                                    getString(R.string.op_card)
                                } else {
                                    getString(R.string.ls_card)
                                },
                                eventPageName = getString(R.string.screen_sscard_has_card_choice),
                            )
                            viewModel.submitRequest()
                        }

                        is SingleEvent.AttachCardFailure -> {
                            button.revertAnimation()
                            onError(throwable = it.throwable)
                        }

                        SingleEvent.AttachCardSuccess, SingleEvent.CreateAccountWithCardSuccess,
                        SingleEvent.CreateCardSuccess,
                        -> {
                            button.revertAnimation()
                            manageSuccessRedirection()
                        }

                        is SingleEvent.CreateAccountWithCardFailure -> {
                            button.revertAnimation()
                            onError(throwable = it.throwable)
                        }

                        is SingleEvent.CreateCardFailure -> {
                            button.revertAnimation()
                            onError(throwable = it.throwable)
                        }
                    }
                }
            }
        }
    }

    private fun manageSuccessRedirection() {
        if (viewModel.userHasCardNumber()) {
            goTo(LoyaltySuccessActivity.createIntent(this))
        } else {
            leaveFlow()
        }
    }

    override fun onPause() {
        alertDialog?.dismiss()
        super.onPause()
    }

    override fun onStop() {
        compositeDisposable.clear()
        super.onStop()
    }

    override fun onDestroy() {
        button.dispose()
        super.onDestroy()
    }

    override fun onResume() {
        initScreenTagName()
        super.onResume()
    }

    // ================================================
    // WebView Scroll Listener
    // ================================================

    override fun onBottomReached() {
        enableButton()
    }

    private fun enableButton() {
        button.isEnabled = true
        button.alpha = 1F
    }

    // ================================================
    // Private
    // ================================================

    private fun initViews() {
        if (isReadOnly) {
            button.go()
            return
        }
        button.setOnClickListener {
            if (tosWithResult) {
                setResult(
                    RESULT_OK,
                    Intent().apply {
                        val tos = viewModel.tosCode?.let { code ->
                            viewModel.tosVersion?.let { version ->
                                LoyaltyTosData(
                                    code = code,
                                    version = version,
                                )
                            }
                        }
                        putExtra(TOS_EXTRA_KEY, tos)
                    },
                )
                finish()
            } else {
                submitLoyaltyCardRequest()
            }
        }
    }

    private fun submitLoyaltyCardRequest() {
        if (viewModel.userHasCardNumber()) {
            showConflictLoyaltyDialog()
        } else {
            tagManager.tagEvent(
                getString(R.string.interaction_loyalty_cgu_validate),
                if (viewModel.flowType is LsCardFlow) {
                    getString(R.string.ls_card)
                } else {
                    getString(R.string.op_card)
                },
            )
            button.startAnimation()
            viewModel.submitRequest()
        }
    }

    private fun initScreenTagName() {
        if (isReadOnly) {
            return
        }
        screenName = if (viewModel.flowType is CREATION) {
            CARD_CREATION_SCREEN_NAME
        } else {
            CARD_LINKING_SCREEN_NAME
        }
    }

    private fun onError(throwable: Throwable) {
        if (throwable is UserNotConnectedException) leaveFlow()
        val error = generateErrorBody(throwable)
        alertDialog = showAlertDialog {
            setTitle(error.first)
            setMessage(error.second)
            if ((throwable as? LoyaltyException)?.shouldRedirectToSav() == true) {
                setPositiveButton(R.string.loyalty_error_dialog_contact_sav) { dialog, _ ->
                    dialog.dismiss()
                    goTo(AccountHelpActivity.createIntent(this@LoyaltyTosActivity))
                }
                setNegativeButton(R.string.close_dialog) { dialog, _ -> dialog.dismiss() }
            } else {
                setPositiveButton(R.string.understood) { dialog, _ -> dialog.dismiss() }
            }
        }
    }

    private fun generateErrorBody(throwable: Throwable): Pair<Int, Int> {
        val title = when (viewModel.flowType) {
            is LINKING, is LsCardFlow -> R.string.loyalty_error_dialog_card_linking_title
            is CREATION -> R.string.loyalty_error_dialog_card_creation_title
        }
        val message = when {
            throwable is UpdateAccountException && throwable.apiErrorCode == ERROR_LINKED ->
                R.string.loyalty_validate_error_already_linked

            throwable is LoyaltyException -> {
                throwable.toMessageRes()
            }

            else -> {
                R.string.loyalty_error_dialog_general_error
            }
        }
        return Pair(title, message)
    }

    private fun showConflictLoyaltyDialog() {
        tagManager.tagScreenView(getString(R.string.screen_sscard_has_card_choice))
        showAlertDialog {
            setTitle(R.string.card_conflit_title_alert)
            setMessage(R.string.card_conflit_msg_opreational_alert)
            setPositiveButton(R.string.card_conflit_attach_card) { dialogInterface, _ ->
                dialogInterface.dismiss()
                viewModel.removeLoyaltyCard()
            }
            setNegativeButton(R.string.card_conflit_keep_card) { dialogInterface, _ ->
                dialogInterface.dismiss()
                leaveFlow()
            }
        }
    }

    private fun leaveFlow() {
        injector.releaseSignUpComponent()
        compositeDisposable.clear()
        if (viewModel.flowType.withAccountCreation) {
            setResult(Activity.RESULT_OK)
            goTo(
                EmailActivationActivity.createFirstStepIntent(
                    this,
                    viewModel.getUserEmail(),
                ),
            )
            finishAffinity()
        } else {
            goTo(AccountActivity.createIntent(this))
            finish()
        }
    }
}
