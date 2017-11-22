package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.widget.ArrayAdapter
import android.widget.ScrollView
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.Field.SmsOptinField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.toEpochMilli
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class AccountCompleteFormActivity : BaseActivity(R.layout.complete_form_layout) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountCompleteFormActivity>()
    }

    @Inject lateinit var viewModel: AccountCompleteFormViewModel

    private val scrollView by bindView<ScrollView>(R.id.complete_form_scrollview)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.complete_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_email)
    private val addressInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_address)
    private val birthDate by bindView<FormTextInputLayout>(R.id.complete_form_textinput_birthdate)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_locality)
    private val cityInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_city)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_postcode)
    private val countrySpinner by bindView<AutoCompleteSpinner>(R.id.complete_form_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_phone)

    private val optinSmsInput by bindView<FormTextInputLayout>(R.id.complete_form_textinput_optin_sms)
    private val optinSms by bindView<AutoCompleteSpinner>(R.id.complete_form_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.complete_form_optin_email_autocomplete)
    private val optinMail by bindView<AutoCompleteSpinner>(R.id.complete_form_optin_mail_autocomplete)
    private val optinShareDetails by bindView<AutoCompleteSpinner>(R.id.complete_form_optin_share_details_autocomplete)

    private val button by bindView<LoadingButton>(R.id.complete_form_next_button)

    private val formValidator = FormValidator()

    private val compositeDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        formValidator.setFormRootView(scrollView)
        initFormFields()
    }

    override fun onStop() {
        compositeDisposable.dispose()
        super.onStop()
    }

    override fun onDestroy() {
        button.dispose()
        super.onDestroy()
    }

    private fun initFormFields() {
        val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            viewModel.form.birthDate = DateFormatter.format(year, monthOfYear, dayOfMonth, Locale.getDefault())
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
                    view.performClick()
                }
            }
        }

        viewModel.form.birthDate?.let { birthDate.text = it }

        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.genders)
        genderSpinner.setAdapter(genderAdapter)
        genderSpinner.setOnItemClickListener { _, _, position, _ -> viewModel.form.gender = genderAdapter.getItem(position) }
        viewModel.form.gender?.let { genderSpinner.text.set(it.toString()) }

        optinSmsInput.validator = SmsOptinField(viewModel.optinValues.find { it.value }!!.label, { viewModel.form.country }, { viewModel.form.phone })::validate
        val optinSmsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.optinValues)
        optinSms.setAdapter(optinSmsAdapter)
        optinSms.setOnItemClickListener { _, _, position, _ ->
            viewModel.form.optinSms = optinSmsAdapter.getItem(position)
            optinSmsInput.validate()
        }
        viewModel.form.optinSms?.let { optinSms.text.set(it.toString()) }

        val optinEmailAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.optinValues)
        optinEmail.setAdapter(optinEmailAdapter)
        optinEmail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinEmail = optinEmailAdapter.getItem(position) }
        viewModel.form.optinEmail?.let { optinEmail.text.set(it.toString()) }

        val optinMailAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.optinValues)
        optinMail.setAdapter(optinMailAdapter)
        optinMail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinMail = optinMailAdapter.getItem(position) }
        viewModel.form.optinMail?.let { optinMail.text.set(it.toString()) }

        val optinShareDetailsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.optinValues)
        optinShareDetails.setAdapter(optinShareDetailsAdapter)
        optinShareDetails.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinShareDetails = optinShareDetailsAdapter.getItem(position) }
        viewModel.form.optinShareDetails?.let { optinShareDetails.text.set(it.toString()) }


        val countriesAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.countries)
        countrySpinner.setAdapter(countriesAdapter)
        countrySpinner.setOnItemClickListener { _, _, position, _ ->
            val country = countriesAdapter.getItem(position)
            viewModel.form.country = country
            postCodeInput.configureForPostalCode(country)
            optinSmsInput.validate()
            postCodeInput.validate()
        }
        viewModel.form.country?.let {
            countrySpinner.text.set(it.toString())
            postCodeInput.configureForPostalCode(it)
        }


        lastNameInput.apply {
            text = viewModel.form.lastName
            validator = Field.LastNameField::validate
            textChangeListener = viewModel.form::lastName::set
        }

        firstNameInput.apply {
            text = viewModel.form.firstName
            validator = Field.FirstNameField::validate
            textChangeListener = viewModel.form::firstName::set
        }

        emailInput.apply {
            text = viewModel.form.email
            validator = Field.EmailField::validate
            textChangeListener = viewModel.form::email::set
        }

        phoneInput.apply {
            text = viewModel.form.phone
            textChangeListener = {
                viewModel.form.phone = it
                optinSmsInput.validate()
            }
            validator = { value, required -> Field.PhoneField(false, { viewModel.form.country }).validate(value, required) }
        }
        addressInput.apply {
            text = viewModel.form.address
            textChangeListener = viewModel.form::address::set
            validator = Field.AddressField::validate
        }
        buildingInput.apply {
            text = viewModel.form.building
            textChangeListener = viewModel.form::building::set
            validator = Field.BuildingField::validate
        }
        sublocalityInput.apply {
            text = viewModel.form.sublocality
            textChangeListener = viewModel.form::sublocality::set
            validator = Field.SublocalityField::validate
        }

        postCodeInput.apply {
            text = viewModel.form.postCode
            textChangeListener = viewModel.form::postCode::set
            validator = { value, required -> Field.PostCodeField({ viewModel.form.country }).validate(value, required) }
        }

        cityInput.apply {
            text = viewModel.form.city
            textChangeListener = viewModel.form::city::set
            validator = Field.CityField::validate
        }

        formValidator.getNextEmptyField()?.requestFocus()

        button.apply {
            setText(R.string.complete_form_cta)
            setOnClickListener { updateAccount() }
        }
    }

    private fun updateAccount() {
        if (formValidator.validateForm()) {
            compositeDisposable += viewModel.updateAccount()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.startAnimation() }
                    .doFinally { button.revertAnimation() }
                    .subscribe({
                                   injector.releaseSignUpComponent()
                                   setResult(Activity.RESULT_OK)
                                   finish()
                               },
                               { throwable ->
                                   Timber.w(throwable)
                                   displaySnackbar(R.string.complete_form_submit_error_message,
                                                   R.string.complete_form_submit_error_retry,
                                                   Snackbar.LENGTH_LONG,
                                                   SnackbarType.ERROR,
                                                   { updateAccount() })
                               })
        }
    }

    private fun showBirthDatePicker(listener: DatePickerDialog.OnDateSetListener) {
        val legalSubscriptionBirthDate = viewModel.legalSubscriptionBirthDate
        val birthDate = viewModel.form.birthDate?.let { DateFormatter.parse(viewModel.form.birthDate!!, Locale.getDefault()) }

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
}
