package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.widget.ArrayAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountProfileViewTag
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.Field.FirstNameField
import com.intermarche.moninter.ui.Field.LastNameField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.fadeIn
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.showLegalBirthDatePicker
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import org.threeten.bp.Month
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class AccountProfileActivity : NavigableActivity(R.layout.account_profile_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountProfileActivity>()
        const val PROFILE_REQUEST_CODE = 1
        private const val STATE_SHOULD_SHOW_SUBMIT_BUTTON = "SHOULD_SHOW_SUBMIT_BUTTON"
    }

    //================================================
    // Fields
    //================================================

    private val genderSpinnerInputLayout by bindView<FormTextInputLayout>(R.id.account_profil_textinput_gender)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.account_profil_gender_autocomplete)
    private val firstNameView by bindView<FormTextInputLayout>(R.id.account_profil_textinput_firstname)
    private val lastNameView by bindView<FormTextInputLayout>(R.id.account_profil_textinput_lastname)
    private val birthDateView by bindView<FormTextInputLayout>(R.id.account_profil_textinput_birthdate)
    private val phoneView by bindView<FormTextInputLayout>(R.id.account_profil_textinput_phone)
    private val cellPhoneView by bindView<FormTextInputLayout>(R.id.account_profil_textinput_cell_phone)
    private val submitButton by bindView<LoadingButton>(R.id.account_profil_save)

    @Inject lateinit var viewModel: AccountProfileViewModel
    @Inject lateinit var locale: Locale
    @Inject override lateinit var tagManager: TagManager

    private val formValidator = FormValidator()
    private val compositeDisposable = CompositeDisposable()
    private var alertDialog: AlertDialog? = null
    private var datePickerDialog: DatePickerDialog? = null

    private var shouldShowSubmitButton = false

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        formValidator.setFormRootView(findViewById(R.id.account_profil_container))

        initViews()
    }

    override fun onResume() {
        super.onResume()
        if (shouldShowSubmitButton) submitButton.show(false)

        tagManager.sendAccountProfileViewTag()
    }

    override fun onStop() {
        compositeDisposable.clear()
        datePickerDialog?.dismiss()
        alertDialog?.dismiss()
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        injector.releaseSignUpComponent()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_SHOULD_SHOW_SUBMIT_BUTTON, shouldShowSubmitButton)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        shouldShowSubmitButton = savedInstanceState.getBoolean(STATE_SHOULD_SHOW_SUBMIT_BUTTON, false)
    }

    //================================================
    // Private methods
    //================================================

    private fun initViews() {
        disableHintAnimation()

        genderSpinner.apply {
            setAdapter(ArrayAdapter(context, android.R.layout.simple_spinner_item, viewModel.genders))
            setOnItemClickListener { _, _, position, _ ->
                viewModel.form.gender = adapter.getItem(position) as Gender
            }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) showSubmitButton() }
        }
        viewModel.form.gender?.let { genderSpinner.text.set(it.toString()) }

        firstNameView.apply {
            validator = FirstNameField::validate
            text = viewModel.form.firstName
            textChangeListener = { text ->
                viewModel.form.firstName = text
                showSubmitButton()
            }
        }

        lastNameView.apply {
            validator = LastNameField::validate
            text = viewModel.form.lastName
            textChangeListener = { text ->
                viewModel.form.lastName = text
                showSubmitButton()
            }
        }

        val phonesValidation: (String?) -> Boolean = { !phoneView.isEmpty() || !cellPhoneView.isEmpty() }
        phoneView.apply {
            validator = { value, required ->
                Field.CompositeField(Field.PhoneField(false, { viewModel.form.country }),
                                     phonesValidation,
                                     R.string.account_profile_error_field_phones).validate(value, required)
            }
            text = viewModel.form.phone
            textChangeListener = {
                viewModel.form.phone = it
                cellPhoneView.validate(checkIfEmpty = true)
                if (it.isEmpty()) {
                    // Force validation to match cellPhoneView validation
                    validate(checkIfEmpty = true)
                }
                showSubmitButton()
            }
        }

        cellPhoneView.apply {
            validator = { value, required ->
                Field.CompositeField(Field.PhoneField(true, { viewModel.form.country }),
                                     phonesValidation,
                                     R.string.account_profile_error_field_phones).validate(value, required)
            }
            text = viewModel.form.cellPhone
            textChangeListener = {
                viewModel.form.cellPhone = it
                phoneView.validate(checkIfEmpty = true)
                if (it.isEmpty()) {
                    // Force validation to match phoneView validation
                    validate(checkIfEmpty = true)
                }
                showSubmitButton()
            }
        }

        val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            viewModel.form.birthDate = DateFormatter.format(year, Month.of(monthOfYear + 1), dayOfMonth, locale)
            birthDateView.text = viewModel.form.birthDate
        }
        birthDateView.text = viewModel.form.birthDate
        birthDateView.editText?.apply {
            keyListener = null
            setOnClickListener { view ->
                post { hideKeyboard(view) }
                post {
                    showBirthDatePicker(listener)
                }
            }
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    view.performClick()
                    showSubmitButton()
                }
            }
        }
        enableHintAnimation()
        submitButton.setOnClickListener { submitForm() }
    }

    private fun showSubmitButton() {
        shouldShowSubmitButton = true
        submitButton.fadeIn()
    }

    private fun showBirthDatePicker(listener: OnDateSetListener) {
        val birthDate = viewModel.form.birthDate?.let { DateFormatter.parse(it) }
        datePickerDialog = showLegalBirthDatePicker(listener, birthDate)
    }

    private fun submitForm() {
        if (formValidator.validateForm()) {
            if (viewModel.userProfile.hasLoyaltyCard() || viewModel.userProfile.isLoyaltyPending()) {
                alertDialog = showAlertDialog {
                    setTitle(R.string.account_profile_loyalty_warning_dialog_title)
                    setIcon(R.drawable.img_warning)
                    setMessage(R.string.account_profile_loyalty_warning_dialog_msg)
                    setPositiveButton(R.string.account_profile_loyalty_warning_dialog_cancel) { dialog, _ -> dialog.dismiss() }
                    setNegativeButton(R.string.account_profile_loyalty_warning_dialog_confirm) { _, _ -> updateUserAccount() }
                }
            } else {
                updateUserAccount()
            }
        }
    }

    private fun updateUserAccount() {
        compositeDisposable += viewModel.updateAccount()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { submitButton.startAnimation() }
                .doFinally { submitButton.revertAnimation() }
                .subscribe(
                        {
                            setResult(Activity.RESULT_OK, intent)
                            finish()
                        },
                        { t ->
                            Timber.e(t)
                            alertDialog = showAlertDialog {
                                setTitle(R.string.account_profile_error_dialog_unkown_title)
                                setMessage(R.string.account_profile_error_dialog_unkown_msg)
                                setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                            }
                        }
                )
    }

    private fun disableHintAnimation() {
        genderSpinnerInputLayout.isHintAnimationEnabled = false
        firstNameView.isHintAnimationEnabled = false
        lastNameView.isHintAnimationEnabled = false
        birthDateView.isHintAnimationEnabled = false
    }

    private fun enableHintAnimation() {
        genderSpinnerInputLayout.isHintAnimationEnabled = true
        firstNameView.isHintAnimationEnabled = true
        lastNameView.isHintAnimationEnabled = true
        birthDateView.isHintAnimationEnabled = true
    }
}

