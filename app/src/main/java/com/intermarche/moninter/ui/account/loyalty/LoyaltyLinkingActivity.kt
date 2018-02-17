package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.Field.FirstNameField
import com.intermarche.moninter.ui.Field.LastNameField
import com.intermarche.moninter.ui.Field.LoyaltyCardField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.toEpochMilli
import io.reactivex.disposables.CompositeDisposable
import org.threeten.bp.Month
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class LoyaltyLinkingActivity : LoyaltyFlowActivity(R.layout.loyalty_linking_activity) {

    //================================================
    // Companion Object
    //================================================

    companion object {
        const val BARCODE_REQUEST_CODE = 1002
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"

        fun createIntent(source: Activity, needStoreUpdatedNotification: Boolean) = source.intentFor<LoyaltyLinkingActivity>().apply {
            putExtra(NEED_STORE_UPDATED_NOTIFICATION, needStoreUpdatedNotification)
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

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)

        val needStoreUpdatedNotification = intent.getBooleanExtra(NEED_STORE_UPDATED_NOTIFICATION, false)

        if (viewModel.userHasCardNumber() || viewModel.isLoyaltyPending()) {
            injector.releaseSignUpComponent()
            goTo(LoyaltyActivity.createIntent(this, needStoreUpdatedNotification))
        }
        viewModel.shouldResetLoyaltyFlow = false
        viewModel.flowType = LINKING
        super.onCreate(savedInstanceState)

        initFormFields()
        button.setOnClickListener { attemptIdentification() }

        if (needStoreUpdatedNotification) showStoreUpdatedDialog()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) injector.releaseSignUpComponent()
        return super.onOptionsItemSelected(item)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == BARCODE_REQUEST_CODE && resultCode == RESULT_OK) {
            fidNumberInput.text = data?.extras?.getString(LoyaltyBarCodeScannerActivity.EXTRA_BARCODE)
        }
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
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
            compositeDisposable += viewModel.verifyLoyaltyCard()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.post { button.startAnimation() } }
                    .doFinally { button.post { button.revertAnimation() } }
                    .subscribe(
                            {
                                if (viewModel.isAccountMinimal()) {
                                    goTo(LoyaltyFormActivity.createIntent(this))
                                } else {
                                    goTo(LoyaltyTosActivity.createIntent(this))
                                }
                            },
                            { error ->
                                Timber.e(error)
                                alertDialog = showAlertDialog {
                                    setTitle(R.string.loyalty_form_error_dialog_unkown_title)
                                    setMessage(error.toMessage(this@LoyaltyLinkingActivity))
                                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                                }
                            }
                    )

        }
    }

    private fun initFormFields() {

        formValidator.setFormRootView(scrollView)

        val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            viewModel.form.birthDate = DateFormatter.format(year, Month.of(monthOfYear + 1), dayOfMonth, locale)
            birthDate.text = viewModel.form.birthDate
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

        viewModel.form.birthDate?.let { birthDate.text = it }

        lastNameInput.apply {
            text = viewModel.form.lastName
            validator = LastNameField::validate
            textChangeListener = viewModel.form::lastName::set
        }

        firstNameInput.apply {
            text = viewModel.form.firstName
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
        val legalSubscriptionBirthDate = viewModel.legalSubscriptionBirthDate
        val birthDate = viewModel.form.birthDate?.let { DateFormatter.parse(viewModel.form.birthDate!!) }

        (birthDate ?: legalSubscriptionBirthDate).let { date ->
            DatePickerDialog(this,
                             listener,
                             date.year,
                             date.monthValue.minus(1),
                             date.dayOfMonth).apply {
                datePicker.maxDate = legalSubscriptionBirthDate.toEpochMilli()
                show()
            }
        }
    }

    private fun showStoreUpdatedDialog() {
        alertDialog = showAlertDialog {
            setTitle(R.string.account_profile_store_updated_dialog_title)
            setMessage(R.string.account_profile_store_updated_dialog_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }
}

internal fun Throwable.toMessage(context: Context): String
        = context.getString(when (this) {
                                is LoyaltyException -> when (type) {
                                    LoyaltyException.Type.BAD_MATCHING -> R.string.loyalty_form_error_dialog_verify_msg_bad_matching
                                    LoyaltyException.Type.CANCELED -> R.string.loyalty_form_error_dialog_verify_msg_canceled
                                    LoyaltyException.Type.UNKNOWN_CARD -> R.string.loyalty_form_error_dialog_verify_msg_wrong_car_number
                                }
                                is ServiceUnavailableException -> R.string.loyalty_form_error_dialog_verify_msg_unavailable
                                else -> R.string.loyalty_form_error_dialog_verify_msg
                            })
