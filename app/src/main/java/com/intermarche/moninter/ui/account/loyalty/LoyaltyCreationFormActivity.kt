package com.intermarche.moninter.ui.account.loyalty

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ScrollView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.AutoCompleteSpinner
import com.intermarche.moninter.ui.account.Field.AddressField
import com.intermarche.moninter.ui.account.Field.BuildingField
import com.intermarche.moninter.ui.account.Field.CityField
import com.intermarche.moninter.ui.account.Field.EmailField
import com.intermarche.moninter.ui.account.Field.FirstNameField
import com.intermarche.moninter.ui.account.Field.LastNameField
import com.intermarche.moninter.ui.account.Field.PhoneField
import com.intermarche.moninter.ui.account.Field.PostCodeField
import com.intermarche.moninter.ui.account.Field.SublocalityField
import com.intermarche.moninter.ui.account.FormTextInputLayout
import com.intermarche.moninter.ui.account.FormValidator
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject


class LoyaltyCreationFormActivity : LoyaltyFlowActivity(R.layout.loyalty_creation_form) {

    @Inject override lateinit var viewModel: LoyaltyViewModel

    private val scrollView by bindView<ScrollView>(R.id.loyalty_creation_form_scrollview)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.loyalty_creation_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_form_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_form_textinput_email)
    private val addressInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_textinput_address)
    private val birthDate by bindView<FormTextInputLayout>(R.id.loyalty_creation_form_textinput_birthdate)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_textinput_locality)
    private val cityInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_textinput_city)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_textinput_postcode)
    private val countrySpinner by bindView<AutoCompleteSpinner>(R.id.loyalty_creation_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.loyalty_creation_form_textinput_phone)

    private val optinSms by bindView<AutoCompleteSpinner>(R.id.loyalty_creation_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.loyalty_creation_optin_email_autocomplete)
    private val optinMail by bindView<AutoCompleteSpinner>(R.id.loyalty_creation_optin_mail_autocomplete)
    private val optinShareDetails by bindView<AutoCompleteSpinner>(R.id.loyalty_creation_optin_share_details_autocomplete)

    private val button by bindView<Button>(R.id.loyalty_creation_form_next_button)

    private val formValidator = FormValidator()

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        initFormFields()
    }

    private fun initFormFields() {

        formValidator.setFormRootView(scrollView)

        val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, monthOfYear)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateLabel(calendar)
        }
        birthDate.editText?.apply {
            keyListener = null
            setOnClickListener { view ->
                hideKeyboard(view)
                post {
                    showBirthdatePicker(listener)
                }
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

        val optinSmsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.optinValues)
        optinSms.setAdapter(optinSmsAdapter)
        optinSms.setOnItemClickListener { _, _, position, _ ->
            val optinSms = optinSmsAdapter.getItem(position)
            viewModel.form.optinSms = optinSms
            viewModel.form.country?.let { country -> phoneInput.validator = PhoneField(country, optinSms.value)::validate }
            formValidator.validateFields(false, phoneInput)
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
            postCodeInput.validator = PostCodeField(country)::validate
            phoneInput.validator = PhoneField(country, viewModel.form.optinSms?.value ?: false)::validate
            formValidator.validateFields(false, postCodeInput, phoneInput)
        }
        viewModel.form.country?.let { countrySpinner.text.set(it.toString()) }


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

        emailInput.apply {
            text = viewModel.form.email
            validator = EmailField::validate
            textChangeListener = viewModel.form::email::set
        }

        phoneInput.apply {
            text = viewModel.form.phone
            textChangeListener = viewModel.form::phone::set

        }
        addressInput.apply {
            text = viewModel.form.address
            textChangeListener = viewModel.form::address::set
            validator = AddressField::validate
        }
        buildingInput.apply {
            text = viewModel.form.building
            textChangeListener = viewModel.form::building::set
            validator = BuildingField::validate
        }
        sublocalityInput.apply {
            text = viewModel.form.sublocality
            textChangeListener = viewModel.form::sublocality::set
            validator = SublocalityField::validate
        }

        postCodeInput.apply {
            text = viewModel.form.postCode
            textChangeListener = viewModel.form::postCode::set
        }

        cityInput.apply {
            text = viewModel.form.city
            textChangeListener = viewModel.form::city::set
            validator = CityField::validate
        }

        formValidator.getNextEmptyField()?.requestFocus()

        button.setOnClickListener { attemptNext() }
    }

    private fun showBirthdatePicker(listener: OnDateSetListener) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, viewModel.getLegalSubscriptionYear(calendar.get(Calendar.YEAR)))
        DatePickerDialog(this,
                         listener,
                         calendar.get(Calendar.YEAR),
                         calendar.get(Calendar.MONTH),
                         calendar.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.maxDate = calendar.timeInMillis
            show()
        }
    }

    private fun updateLabel(calendar: Calendar) {
        val dateFormat = "dd/MM/yyyy"
        val sdf = SimpleDateFormat(dateFormat, Locale.getDefault())
        viewModel.form.birthDate = sdf.format(calendar.time)
        viewModel.form.birthDate?.let { birthDate.text = it }
    }

    private fun attemptNext() {
        if (formValidator.validateForm()) {
            goTo(LoyaltyTosActivity.createIntent(this))
        }
    }
}