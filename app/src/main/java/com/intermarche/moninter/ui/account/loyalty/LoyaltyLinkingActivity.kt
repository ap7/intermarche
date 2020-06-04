package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.ACTIVATE_LOYALTY_CARD_TITLE
import com.intermarche.moninter.ui.ASSOCIATE_LOYALTY_CARD_TITLE
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LS_CARD_FLOW
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LoyaltyCardField
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showLegalBirthDatePicker
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import org.threeten.bp.LocalDate
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class LoyaltyLinkingActivity : LoyaltyFlowActivity(R.layout.loyalty_linking_activity) {

    //================================================
    // Companion Object
    //================================================

    companion object {
        const val BARCODE_REQUEST_CODE = 1002
        fun createIntent(source: Activity, flowAccountCreation: Boolean? = null, credentialsBundle: Bundle? = null) = source.intentFor<LoyaltyLinkingActivity>().apply {
            flowAccountCreation?.let {
                putExtra(IS_FLOW_ACCOUNT_CREATION, flowAccountCreation)
            }
            credentialsBundle?.let {
                putExtra(SignUpCredentialsActivity.EMAIL_ARG, it.getString(SignUpCredentialsActivity.EMAIL_ARG, ""))
                putExtra(SignUpCredentialsActivity.PASSWORD_ARG, it.getString(SignUpCredentialsActivity.PASSWORD_ARG, ""))
            }
        }
    }

    //================================================
    // Fields
    //================================================

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel
    @Inject lateinit var locale: Locale

    private val scrollView by bindView<ScrollView>(R.id.loyalty_association_form_scrollview)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.loyalty_association_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.loyalty_association_form_textinput_firstname)
    private val birthDate by bindView<FormTextInputLayout>(R.id.loyalty_association_form_textinput_birthdate)
    private val button by bindView<LoadingButton>(R.id.loyalty_associate_card_button)
    private val fidNumberInput by bindView<FormTextInputLayout>(R.id.loyalty_association_form_textinput_card_number)
    private val formValidator = FormValidator()
    private val compositeDisposable = CompositeDisposable()
    private var alertDialog: AlertDialog? = null
    private var datePickerDialog: DatePickerDialog? = null
    //================================================
    // Lifecycle
    //================================================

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
        viewModel.shouldResetLoyaltyFlow = false
        super.onCreate(savedInstanceState)
        initTitle()
        initFormFields()
        button.setOnClickListener { attemptIdentification() }
    }

    private fun initTitle() {
        val title = if (viewModel.flowType == LINKING(false)) {
            WordingServiceImp.getStringByName(ACTIVATE_LOYALTY_CARD_TITLE)
        } else WordingServiceImp.getStringByName(ASSOCIATE_LOYALTY_CARD_TITLE)
        setTitle(title)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) injector.releaseSignUpComponent()
        return super.onOptionsItemSelected(item)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == BARCODE_REQUEST_CODE && resultCode == RESULT_OK) {
            fidNumberInput.text = data?.extras?.getString(BaseBarCodeScannerActivity.EXTRA_BARCODE)
        }
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
        datePickerDialog?.dismiss()
        compositeDisposable.clear()
    }

    override fun onDestroy() {
        super.onDestroy()
        button.dispose()
        compositeDisposable.dispose()
    }

    //================================================
    // Private methods
    //================================================

    private fun attemptIdentification() {
        if (formValidator.validateForm()) {
            compositeDisposable += viewModel.verifyLoyaltyCard(verifyCardStatus = true)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.post { button.startAnimation() } }
                    .doFinally { button.post { button.revertAnimation() } }
                    .subscribe(
                            {
                                val isCardOperational = it.infos?.operational ?: false
                                tagManager.sendAdjustFidLinkingEvent()
                                tagManager.tagEvent(context = this, appellant = getString(R.string.interaction_loyalty_link_validate), eventLabel = getString(R.string.event_label_succes))
                                val flowAccountCreation = viewModel.flowType.withAccountCreation
                                if (!isCardOperational) {
                                    viewModel.flowType = LS_CARD_FLOW(flowAccountCreation)
                                    viewModel.lsCardPdvId = it.infos?.storeId
                                } else {
                                    viewModel.operationalCardStoreId = it.infos?.storeId
                                }

                                if (viewModel.isAccountMinimal() && !flowAccountCreation) {
                                    goTo(LoyaltyFormActivity.createIntent(this))
                                } else {
                                    if (viewModel.flowType is LS_CARD_FLOW) goTo(LoyaltyStoreActivity.createIntent(this)) else goTo(LoyaltyTosActivity.createIntent(this))
                                }


                            },
                            { error ->
                                tagManager.tagEvent(this, getString(R.string.interaction_loyalty_link_validate), getString(R.string.event_label_fail))
                                Timber.e(error)
                                alertDialog = showAlertDialog {
                                    setTitle(R.string.loyalty_form_error_dialog_unkown_title)
                                    setMessage(if (error is LoyaltyException) this@LoyaltyLinkingActivity.getString(error.toMessageRes()) else error.toMessage(this@LoyaltyLinkingActivity))
                                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                                }
                            }
                    )

        }
    }

    private fun initFormFields() {

        formValidator.setFormRootView(scrollView)

        val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            viewModel.form.birthDate = LocalDate.of(year, monthOfYear + 1, dayOfMonth)
            birthDate.text = viewModel.form.birthDate?.let { DateFormatter.format(it) }
        }

        birthDate.editText?.apply {
            keyListener = null
            setOnClickListener { view ->
                post { hideKeyboard(view) }
                post { showBirthDatePicker(listener) }
            }
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    (view as EditText).error = null
                    view.performClick()
                }
            }
        }

        viewModel.form.birthDate?.let {
            birthDate.text = DateFormatter.format(it)
            birthDate.isEnabled = birthDate.text.isNullOrEmpty() || viewModel.flowType == LINKING(true)
        }

        lastNameInput.apply {
            text = viewModel.form.lastName
            this.isEnabled = text.isNullOrEmpty()
            validator = LastNameField::validate
            textChangeListener = viewModel.form::lastName::set
        }

        firstNameInput.apply {
            text = viewModel.form.firstName
            isEnabled = text.isNullOrEmpty()
            validator = FirstNameField::validate
            textChangeListener = viewModel.form::firstName::set
        }

        fidNumberInput.apply {
            validator = LoyaltyCardField::validate
            editText?.let {
                it.setOnTouchListener(getDrawableRightOnTouchListener(it, { startBarcodeScanner() }))
            }
            textChangeListener = viewModel.form::loyaltyCardNumber::set
        }

        formValidator.getNextEmptyField()?.requestFocus()
    }

    private fun startBarcodeScanner() {
        startActivityForResult(intentFor<LoyaltyBarCodeScannerActivity>(), BARCODE_REQUEST_CODE)
    }

    private fun getDrawableRightOnTouchListener(it: TextView, f: () -> Unit): View.OnTouchListener {
        return OnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= it.right - it.compoundDrawables[2].bounds.width()) {
                    f()
                    return@OnTouchListener true
                }
            }
            false
        }
    }

    private fun showBirthDatePicker(listener: OnDateSetListener) {
        val birthDate = viewModel.form.birthDate
        datePickerDialog = showLegalBirthDatePicker(listener, birthDate)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (LocalFeatureFlipping.isFeatureLsCardEnabled()) injector.releaseSignUpComponent()
    }

}

fun LoyaltyException.toMessageRes(): Int {
    return when (type) {
        LoyaltyException.Type.BAD_MATCHING -> R.string.loyalty_form_error_dialog_verify_msg_bad_matching
        LoyaltyException.Type.CANCELED -> R.string.loyalty_form_error_dialog_verify_msg_canceled
        LoyaltyException.Type.UNKNOWN_CARD -> R.string.loyalty_form_error_dialog_verify_msg_wrong_car_number
        LoyaltyException.Type.CARD_OUTDATED -> R.string.loyalty_form_error_dialog_verify_msg_canceled
    }

}

internal fun Throwable.toMessage(context: Context): String {
    return context.getString(when (this) {
                                 is LoyaltyException -> this.toMessageRes()
                                 is ServiceUnavailableException -> R.string.loyalty_form_error_dialog_verify_msg_unavailable
                                 else -> R.string.loyalty_form_error_dialog_verify_msg
                             })
}
