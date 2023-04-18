package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.account.InvalidCardException
import com.intermarche.moninter.domain.account.InvalidCardException.Companion.ERROR_CARD_ALREADY_USED_CODE
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.domain.account.UpdateAccountException.Companion.ERROR_LINKED
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyCardActivationReceiver.Companion.ACTION_ACTIVATION_COLLAPSED
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LS_CARD_FLOW
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.tos.BaseTosFragment
import com.intermarche.moninter.ui.tos.ToSWebView.OnScrollListener
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.coroutines.launch
import timber.log.Timber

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
    private var isLinkingOperation = false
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
        if (isReadOnly || tosWithResult) {
            viewModel.shouldResetLoyaltyFlow = false
        }
        super.onCreate(savedInstanceState)
        isLinkingOperation = viewModel.flowType !is CREATION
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
                        is SingleEvent.DetachCardFailure -> onErrorLinkingCard(it.throwable)
                        SingleEvent.DetachCardSuccess -> {
                            tagManager.tagEvent(
                                getString(R.string.interaction_loyalty_new_card),
                                if (isCardOperational) getString(R.string.op_card)
                                else getString(R.string.ls_card),
                                eventPageName = getString(R.string.screen_sscard_has_card_choice)
                            )
                            onActivateCard(true)
                        }
                        is SingleEvent.AttachCardFailure -> {
                            button.revertAnimation()
                            onErrorLinkingCard(throwable = it.throwable)
                        }
                        SingleEvent.AttachCardSuccess, SingleEvent.CreateAccountWithCardSuccess,
                        SingleEvent.CreateCardSuccess -> {
                            button.revertAnimation()
                            manageSuccessRedirection()
                        }
                        is SingleEvent.CreateAccountWithCardFailure -> {
                            button.revertAnimation()
                            onErrorLinkingCard(throwable = it.throwable)
                        }
                        is SingleEvent.CreateCardFailure -> {
                            button.revertAnimation()
                            onErrorLinkingCard(throwable = it.throwable)
                        }
                    }
                }
            }
        }
    }

    private fun manageSuccessRedirection() {
        if (viewModel.userHasCardNumber())
            goTo(LoyaltySuccessActivity.createIntent(this))
        else {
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
                                    version = version
                                )
                            }
                        }
                        putExtra(TOS_EXTRA_KEY, tos)
                    }
                )
                finish()
            } else {
                submitLoyaltyCardRequest()
            }
        }
    }

    private fun submitLoyaltyCardRequest() {
        if (viewModel.userHasCardNumber()) {
            showConflictLoyatyDialog()
        } else {
            tagManager.tagEvent(
                getString(R.string.interaction_loyalty_cgu_validate),
                if (viewModel.flowType is LS_CARD_FLOW) getString(R.string.ls_card) else
                    getString(R.string.op_card)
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
        } else CARD_LINKING_SCREEN_NAME
    }

    private fun startActivationAlarm() {
        val alarmManager: AlarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent: PendingIntent = PendingIntent.getBroadcast(
            this,
            100,
            Intent().apply { action = ACTION_ACTIVATION_COLLAPSED },
            (
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_IMMUTABLE
                } else 0
                ).or(PendingIntent.FLAG_UPDATE_CURRENT)
        )
        alarmManager.set(
            AlarmManager.ELAPSED_REALTIME,
            SystemClock.elapsedRealtime() + IntermarcheLocalPreferences.LS_ATTACHMENT_DELAY,
            pendingIntent
        )
    }

    private fun activateCard(attach: Boolean = true) {
        compositeDisposable += viewModel.activateLsCard(attach)
            .doOnSubscribe { button.startAnimation() }
            .doFinally { button.revertAnimation() }
            .subscribe({
                onActivateCard(attach)
            }, { t ->
                Timber.e(t)
                onErrorLinkingCard(t)
            })
    }

    private fun onActivateCard(attach: Boolean) {
        goTo(LoyaltySuccessActivity.createIntent(this))
        if (attach) {
            startActivationAlarm()
        }
    }

    private fun onErrorLinkingCard(throwable: Throwable) {
        Timber.e(throwable)
        if (throwable is UserNotConnectedException) leaveFlow()
        val wording = when {
            throwable is UpdateAccountException && throwable.apiErrorCode == ERROR_LINKED -> {
                Pair(
                    R.string.loyalty_validate_error_already_linked_title,
                    R.string.loyalty_validate_error_already_linked
                )
            }
            (throwable is BadRequestException && throwable.code == ERROR_CARD_ALREADY_USED_CODE) ||
                throwable is InvalidCardException -> {
                Pair(
                    R.string.loyalty_validate_error_already_linked_title,
                    R.string.loyalty_validate_error_already_associated_title
                )
            }
            isLinkingOperation -> {
                Pair(
                    R.string.loyalty_form_error_dialog_unkown_title,
                    R.string.loyalty_linking_error_dialog_unkown_msg
                )
            }
            else -> {
                Pair(
                    R.string.loyalty_form_error_dialog_unkown_title,
                    R.string.loyalty_form_error_dialog_unkown_msg
                )
            }
        }
        alertDialog = showAlertDialog {
            setTitle(wording.first)
            setMessage(wording.second)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showConflictLoyatyDialog() {
        tagManager.tagScreenView(getString(R.string.screen_sscard_has_card_choice))
        showAlertDialog {
            setTitle(R.string.card_conflit_title_alert)
            setMessage(
                if (isCardOperational) R.string.card_conflit_msg_opreational_alert else
                    R.string.card_conflit_msg_ls_alert
            )
            setPositiveButton(R.string.card_conflit_attach_card) { dialogInterface, _ ->
                if (isCardOperational) {
                    dialogInterface.dismiss()
                    viewModel.submitRequest()
                } else {
                    viewModel.removeLoyaltyCard()
                }
            }
            setNegativeButton(R.string.card_conflit_keep_card) { dialogInterface, _ ->
                tagManager.tagEvent(
                    getString(R.string.interaction_loyalty_new_card),
                    if (isCardOperational) getString(R.string.op_card)
                    else getString(R.string.ls_card)
                )
                if (isCardOperational) {
                    dialogInterface.dismiss()
                    leaveFlow()
                } else {
                    if (viewModel.flowType is LS_CARD_FLOW) {
                        (viewModel.flowType as LS_CARD_FLOW).isActivationOnly = true
                    }
                    activateCard(false)
                }
            }
        }
    }

    private fun leaveFlow() {
        injector.releaseSignUpComponent()
        compositeDisposable.clear()
        if (viewModel.flowType.withAccountCreation) {
            val isLsCardFlow = viewModel.flowType is LS_CARD_FLOW
            setResult(Activity.RESULT_OK)
            goTo(
                EmailActivationActivity.createFirstStepIntent(
                    this,
                    viewModel.getUserEmail(),
                    isLsCardFlow
                )
            )
            finishAffinity()
        } else {
            goTo(AccountActivity.createIntent(this))
            finish()
        }
    }
}
