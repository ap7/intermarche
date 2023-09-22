package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormThemesActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showDatePicker
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import javax.inject.Inject

class LoyaltyLinkingActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyLinkingActivity>()
    }

    @Inject
    lateinit var viewModelFactory: LoyaltyLinkingViewModelFactory
    private val viewModel by viewModels<LoyaltyLinkingViewModel> { viewModelFactory }

    private var alertDialog: AlertDialog? = null
    private var datePickerDialog: DatePickerDialog? = null

    private val tosLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val tos = it.data?.parcelable<LoyaltyTosData>(LoyaltyTosActivity.TOS_EXTRA_KEY)
            tos?.let {
                viewModel.updateTOS(true, it)
            }
        }

    private val cardScannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val code = it.data?.getStringExtra(BaseBarCodeScannerActivity.EXTRA_BARCODE)
            viewModel.updateCard(code ?: "")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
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
                        is LoyaltyLinkingEvent.ErrorMessage -> {
                            showAlertDialog {
                                setTitle(it.title)
                                setMessage(it.message)
                                if (it.redirectToSAV) {
                                    setNegativeButton(
                                        R.string.loyalty_error_dialog_cta_contact,
                                    ) { dialog, _ ->
                                        dialog.dismiss()
                                        goTo(
                                            AccountHelpActivity.createIntent(
                                                this@LoyaltyLinkingActivity,
                                            ),
                                        )
                                    }
                                }
                                setPositiveButton(R.string.close_dialog) { dialog, _ ->
                                    dialog.dismiss()
                                }
                            }
                        }

                        LoyaltyLinkingEvent.CardLinked -> {
                            goTo(
                                LoyaltySuccessActivity.createIntent(
                                    this@LoyaltyLinkingActivity,
                                    true,
                                ),
                            )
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

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
        datePickerDialog?.dismiss()
    }

    private val actions: (LoyaltyLinkingAction) -> Unit = {
        when (it) {
            LoyaltyLinkingAction.BirthDateChange -> {
                viewModel.loyaltyFieldsState.value.birthDateValue?.let {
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
                cardScannerLauncher.launch(
                    SimpleBarCodeScannerActivity.createIntent(this, null),
                )
            }

            LoyaltyLinkingAction.Validate -> {
                viewModel.validateAndUpdatedAccountIfNeeded()
            }

            is LoyaltyLinkingAction.CheckTOS -> {
                viewModel.updateTOS(it.checked)
            }

            LoyaltyLinkingAction.SeeTOS -> {
                tosLauncher.launch(
                    LoyaltyTosActivity.createIntent(
                        source = this,
                        withResult = true,
                    ),
                )
            }
        }
    }
}

sealed class LoyaltyLinkingAction {
    object GoToFaq : LoyaltyLinkingAction()
    object BirthDateChange : LoyaltyLinkingAction()
    object ScanCard : LoyaltyLinkingAction()
    object Validate : LoyaltyLinkingAction()
    data class CheckTOS(val checked: Boolean) : LoyaltyLinkingAction()
    object SeeTOS : LoyaltyLinkingAction()
}

sealed class LoyaltyLinkingEvent {
    data class ErrorMessage(
        @StringRes val title: Int,
        @StringRes val message: Int,
        val redirectToSAV: Boolean = false,
    ) : LoyaltyLinkingEvent()

    object CardLinked : LoyaltyLinkingEvent()
}
