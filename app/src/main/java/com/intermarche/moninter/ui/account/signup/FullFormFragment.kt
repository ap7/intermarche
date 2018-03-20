package com.intermarche.moninter.ui.account.signup

import android.app.DatePickerDialog
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v4.app.Fragment
import android.text.Html
import android.text.Spannable
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ScrollView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.Field.SmsOptinField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.ItmLinkSpan
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.toEpochMilli
import io.reactivex.Completable
import io.reactivex.disposables.CompositeDisposable
import org.threeten.bp.Month
import timber.log.Timber
import java.util.Locale


abstract class FullFormFragment(private val isDisplayingTermsOfService: Boolean = false,
                                private val actionLabel: Int = R.string.signup_create_account_cta) : Fragment() {

    abstract val validationAction: () -> Completable
    abstract val validationCallback: () -> Unit

    abstract val form: FullFormModel
    private val scrollView by bindView<ScrollView>(R.id.full_form_scrollview)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.full_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_email)
    private val addressInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_address)
    private val birthDate by bindView<FormTextInputLayout>(R.id.full_form_textinput_birthdate)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_locality)
    private val cityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_city)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_postcode)
    private val countrySpinner by bindView<AutoCompleteSpinner>(R.id.full_form_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_phone)

    private val optinSmsInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_optin_sms)
    private val optinSms by bindView<AutoCompleteSpinner>(R.id.full_form_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.full_form_optin_email_autocomplete)
    private val optinMail by bindView<AutoCompleteSpinner>(R.id.full_form_optin_mail_autocomplete)
    private val optinShareDetails by bindView<AutoCompleteSpinner>(R.id.full_form_optin_share_details_autocomplete)

    private val termsOfServiceView by bindView<TextView>(R.id.full_form_part_terms_of_service)

    private val button by bindView<LoadingButton>(R.id.full_form_next_button)

    private val formValidator = FormValidator()

    private val compositeDisposable = CompositeDisposable()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.full_form_layout, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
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
            form.birthDate = DateFormatter.format(year, Month.of(monthOfYear + 1), dayOfMonth, Locale.getDefault())
            birthDate.text = form.birthDate
        }
        birthDate.editText?.apply {
            keyListener = null
            setOnClickListener { view ->
                post { activity.hideKeyboard(view) }
                post { showBirthDatePicker(listener) }
            }
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    view.performClick()
                }
            }
        }

        form.birthDate?.let { birthDate.text = it }

        val genderAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, form.genders)
        genderSpinner.setAdapter(genderAdapter)
        genderSpinner.setOnItemClickListener { _, _, position, _ -> form.gender = genderAdapter.getItem(position) }
        form.gender?.let { genderSpinner.text.set(it.toString()) }

        optinSmsInput.validator = SmsOptinField(form.optinValues.find { it.value }!!.label, { form.country }, { form.phone })::validate
        val optinSmsAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, form.optinValues)
        optinSms.setAdapter(optinSmsAdapter)
        optinSms.setOnItemClickListener { _, _, position, _ ->
            form.optinSms = optinSmsAdapter.getItem(position)
            optinSmsInput.validate()
        }
        form.optinSms?.let { optinSms.text.set(it.toString()) }

        val optinEmailAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, form.optinValues)
        optinEmail.setAdapter(optinEmailAdapter)
        optinEmail.setOnItemClickListener { _, _, position, _ -> form.optinEmail = optinEmailAdapter.getItem(position) }
        form.optinEmail?.let { optinEmail.text.set(it.toString()) }

        val optinMailAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, form.optinValues)
        optinMail.setAdapter(optinMailAdapter)
        optinMail.setOnItemClickListener { _, _, position, _ -> form.optinMail = optinMailAdapter.getItem(position) }
        form.optinMail?.let { optinMail.text.set(it.toString()) }

        val optinShareDetailsAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, form.optinValues)
        optinShareDetails.setAdapter(optinShareDetailsAdapter)
        optinShareDetails.setOnItemClickListener { _, _, position, _ -> form.optinShareDetails = optinShareDetailsAdapter.getItem(position) }
        form.optinShareDetails?.let { optinShareDetails.text.set(it.toString()) }


        val countriesAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, form.countries)
        countrySpinner.setAdapter(countriesAdapter)
        countrySpinner.setOnItemClickListener { _, _, position, _ ->
            val country = countriesAdapter.getItem(position)
            form.country = country
            postCodeInput.configureForPostalCode(country)
            optinSmsInput.validate(checkIfEmpty = false)
            postCodeInput.validate(checkIfEmpty = false)
        }
        form.country?.let {
            countrySpinner.text.set(it.toString())
            postCodeInput.configureForPostalCode(it)
        }


        lastNameInput.apply {
            text = form.lastName
            validator = Field.LastNameField::validate
            textChangeListener = form::lastName::set
        }

        firstNameInput.apply {
            text = form.firstName
            validator = Field.FirstNameField::validate
            textChangeListener = form::firstName::set
        }

        emailInput.apply {
            text = form.email
            validator = Field.EmailField::validate
            textChangeListener = form::email::set
        }

        phoneInput.apply {
            text = form.phone
            textChangeListener = {
                form.phone = it
                optinSmsInput.validate(checkIfEmpty = false)
            }
            validator = { value, required -> Field.PhoneField(false, { form.country }).validate(value, required) }
        }
        addressInput.apply {
            text = form.address
            textChangeListener = form::address::set
            validator = Field.AddressField::validate
        }
        buildingInput.apply {
            text = form.building
            textChangeListener = form::building::set
            validator = Field.BuildingField::validate
        }
        sublocalityInput.apply {
            text = form.sublocality
            textChangeListener = form::sublocality::set
            validator = Field.SublocalityField::validate
        }

        postCodeInput.apply {
            text = form.postCode
            textChangeListener = form::postCode::set
            validator = { value, required -> Field.PostCodeField({ form.country }).validate(value, required) }
        }

        cityInput.apply {
            text = form.city
            textChangeListener = form::city::set
            validator = Field.CityField::validate
        }

        termsOfServiceView.apply {
            if (isDisplayingTermsOfService) {
                val termsOfServiceSpannable = Html.fromHtml(resources.getString(R.string.signup_terms_of_service)) as Spannable
                for (urlSpan in termsOfServiceSpannable.getSpans(0, termsOfServiceSpannable.length, URLSpan::class.java)) {
                    termsOfServiceSpannable.setSpan(ItmLinkSpan(), termsOfServiceSpannable.getSpanStart(urlSpan), termsOfServiceSpannable.getSpanEnd(urlSpan), 0)
                }
                movementMethod = LinkMovementMethod.getInstance()
                text = termsOfServiceSpannable
                visibility = VISIBLE
            } else {
                visibility = GONE
            }
        }

        formValidator.getNextEmptyField()?.requestFocus()

        button.apply {
            setText(actionLabel)
            setOnClickListener { updateAccount() }
        }
    }

    private fun updateAccount() {
        if (formValidator.validateForm()) {
            compositeDisposable += validationAction()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.startAnimation() }
                    .doFinally { button.revertAnimation() }
                    .subscribe({
                                   validationCallback()
                               },
                               { throwable ->
                                   Timber.w(throwable)
                                   activity.displaySnackbar(R.string.full_form_submit_error_message,
                                                            R.string.full_form_submit_error_retry,
                                                            Snackbar.LENGTH_LONG,
                                                            SnackbarType.ERROR) { updateAccount() }
                               })
        }
    }

    private fun showBirthDatePicker(listener: DatePickerDialog.OnDateSetListener) {
        val legalSubscriptionBirthDate = legalSubscriptionBirthDate
        val birthDate = form.birthDate?.let { DateFormatter.parse(form.birthDate!!) }

        (birthDate ?: legalSubscriptionBirthDate).let { date ->
            DatePickerDialog(activity,
                             R.style.AppTheme_DatePickerDialog_Spinners,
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