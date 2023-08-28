package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.shouldRedirectToSav
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.CUSTOM_CONTEXT
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LsCardFlow
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormThemesActivity
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toMessageRes
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showDatePicker
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import javax.inject.Inject

class LoyaltyLinkingActivity : LoyaltyFlowActivity(R.layout.generic_activity_nocart_compose) {

    // ================================================
    // Companion Object
    // ================================================

    companion object {
        const val BARCODE_REQUEST_CODE = 1002
        fun createIntent(
            source: Activity,
            flowAccountCreation: Boolean? = null,
            credentialsBundle: Bundle? = null,
            customContext: NavigableActivity.Type? = null,
        ) = source.intentFor<LoyaltyLinkingActivity>().apply {
            flowAccountCreation?.let {
                putExtra(IS_FLOW_ACCOUNT_CREATION, flowAccountCreation)
            }
            customContext?.let {
                putExtra(CUSTOM_CONTEXT, it)
            }
            credentialsBundle?.let {
                putExtra(
                    SignUpCredentialsActivity.EMAIL_ARG,
                    it.getString(SignUpCredentialsActivity.EMAIL_ARG, ""),
                )
                putExtra(
                    SignUpCredentialsActivity.PASSWORD_ARG,
                    it.getString(SignUpCredentialsActivity.PASSWORD_ARG, ""),
                )
            }
        }
    }

    // ================================================
    // Fields
    // ================================================

    @Inject
    override lateinit var viewModel: LoyaltyFlowViewModel

    private val compositeDisposable = CompositeDisposable()
    private var alertDialog: AlertDialog? = null
    private var datePickerDialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        val emailExtra = intent.extras?.getString(SignUpCredentialsActivity.EMAIL_ARG, "")
        emailExtra?.let {
            if (it.isNotEmpty()) viewModel.newEmail = it
        }
        val passwordExtra = intent.extras?.getString(SignUpCredentialsActivity.PASSWORD_ARG, "")
        passwordExtra?.let {
            if (it.isNotEmpty()) viewModel.newPassword = it
        }
        val flowAccountCreationExtra = intent?.extras?.getBoolean(IS_FLOW_ACCOUNT_CREATION)
        flowAccountCreationExtra?.let {
            viewModel.flowType = LINKING(it)
        } ?: kotlin.run {
            viewModel.flowType = LINKING(false)
        }
        if (intent.extras?.containsKey(CUSTOM_CONTEXT) == true) {
            viewModel.customContext =
                intent.extras?.getSerializable(CUSTOM_CONTEXT) as? NavigableActivity.Type
        }
        super.onCreate(savedInstanceState)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                LoyaltyLinkingCompose(
                    viewModel,
                    actions,
                )
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.event.collect {
                    when (it) {
                        is LoyaltyLinkingEvent.GoToTOS -> {
                            attemptIdentification()
                        }

                        LoyaltyLinkingEvent.ErrorUpdateAccount -> {
                            showAlertDialog {
                                setTitle(R.string.error_title)
                                setMessage(R.string.error_tech_message)
                                setPositiveButton(R.string.understood) { dialog, _ ->
                                    dialog.dismiss()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) injector.releaseSignUpComponent()
        return super.onOptionsItemSelected(item)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == BARCODE_REQUEST_CODE && resultCode == RESULT_OK) {
            viewModel.updateCard(
                data?.extras?.getString(BaseBarCodeScannerActivity.EXTRA_BARCODE) ?: "",
            )
        }
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
        datePickerDialog?.dismiss()
    }

    private val actions: (LoyaltyLinkingAction) -> Unit = {
        when (it) {
            LoyaltyLinkingAction.BirthDateChange -> {
                viewModel.loyaltyFieldsState.value.birthDate?.let {
                    datePickerDialog = showDatePicker(
                        { _, year, monthOfYear, dayOfMonth ->
                            val date = LocalDate.of(year, monthOfYear + 1, dayOfMonth)
                            viewModel.updateBirthDate(date)
                        },
                        it,
                    )
                }
            }

            LoyaltyLinkingAction.GoToFaq -> {
                goTo(AccountContactFormThemesActivity.createIntent(this))
            }

            LoyaltyLinkingAction.ScanCard -> {
                startBarcodeScanner()
            }

            LoyaltyLinkingAction.Validate -> {
                viewModel.validateAndUpdatedAccountIfNeeded()
            }
        }
    }

    @Suppress("LongMethod")
    private fun attemptIdentification() {
        if (viewModel.loyaltyFieldsState.value.ctaEnabled) {
            compositeDisposable += viewModel.verifyLoyaltyCard()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    {
                        val isCardOperational = it.infos?.operational ?: false
                        tagManager.sendAdjustFidLinkingEvent()
                        val flowAccountCreation = viewModel.flowType.withAccountCreation
                        if (!isCardOperational) {
                            viewModel.flowType = LsCardFlow(flowAccountCreation)
                            viewModel.lsCardPdvId = it.infos?.storeId
                        } else {
                            viewModel.operationalCardStoreId = it.infos?.storeId
                        }
                        if (viewModel.isAccountMinimal() || flowAccountCreation) {
                            goTo(LoyaltyFormActivity.createIntent(this))
                        } else {
                            goTo(LoyaltyTosActivity.createIntent(this))
                        }
                        tagManager.tagEvent(
                            if (viewModel.flowType is LsCardFlow) {
                                getString(
                                    R.string.interaction_ss_card_activate_card,
                                )
                            } else {
                                getString(
                                    R.string.interaction_loyalty_link_validate,
                                )
                            },
                            getString(R.string.event_label_succes),
                        )
                    },
                    { error ->
                        tagManager.tagEvent(
                            if (viewModel.flowType is LsCardFlow) {
                                getString(
                                    R.string.interaction_ss_card_activate_card,
                                )
                            } else {
                                getString(
                                    R.string.interaction_loyalty_link_validate,
                                )
                            },
                            getString(R.string.event_label_fail),
                        )
                        alertDialog = showAlertDialog {
                            val title = when (viewModel.flowType) {
                                is LINKING, is LsCardFlow ->
                                    R.string.loyalty_error_dialog_card_linking_title

                                is LoyaltyFlowViewModel.FlowType.CREATION ->
                                    R.string.loyalty_error_dialog_card_creation_title
                            }
                            setTitle(title)
                            if (error is LoyaltyException) {
                                setMessage(error.toMessageRes())
                                if (error.shouldRedirectToSav()) {
                                    setPositiveButton(
                                        R.string.loyalty_error_dialog_contact_sav,
                                    ) { dialog, _ ->
                                        dialog.dismiss()
                                        goTo(
                                            AccountHelpActivity.createIntent(
                                                this@LoyaltyLinkingActivity,
                                            ),
                                        )
                                    }
                                    setNegativeButton(R.string.close_dialog) { dialog, _ ->
                                        dialog.dismiss()
                                    }
                                } else {
                                    setPositiveButton(R.string.understood) { dialog, _ ->
                                        dialog.dismiss()
                                    }
                                }
                            } else {
                                setMessage(
                                    this@LoyaltyLinkingActivity.getString(
                                        error.toMessage(),
                                    ),
                                )
                                setPositiveButton(R.string.understood) { dialog, _ ->
                                    dialog.dismiss()
                                }
                            }
                        }
                    },
                )
        }
    }

    private fun startBarcodeScanner() {
        startActivityForResult(intentFor<SimpleBarCodeScannerActivity>(), BARCODE_REQUEST_CODE)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        injector.releaseSignUpComponent()
    }
}

internal fun Throwable.toMessage(): Int {
    return when (this) {
        is LoyaltyException -> this.toMessageRes()
        is ServiceUnavailableException -> R.string.loyalty_error_dialog_verify_msg_unavailable
        else -> R.string.loyalty_error_dialog_general_error
    }
}

sealed class LoyaltyLinkingAction {
    object GoToFaq : LoyaltyLinkingAction()
    object BirthDateChange : LoyaltyLinkingAction()
    object ScanCard : LoyaltyLinkingAction()
    object Validate : LoyaltyLinkingAction()
}

sealed class LoyaltyLinkingEvent {
    object GoToTOS : LoyaltyLinkingEvent()
    object ErrorUpdateAccount : LoyaltyLinkingEvent()
}
