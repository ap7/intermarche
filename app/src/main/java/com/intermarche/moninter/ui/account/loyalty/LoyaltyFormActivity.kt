package com.intermarche.moninter.ui.account.loyalty

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ScrollView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.Field.AddressField
import com.intermarche.moninter.ui.Field.BuildingField
import com.intermarche.moninter.ui.Field.CityField
import com.intermarche.moninter.ui.Field.EmailField
import com.intermarche.moninter.ui.Field.FirstNameField
import com.intermarche.moninter.ui.Field.LastNameField
import com.intermarche.moninter.ui.Field.PhoneField
import com.intermarche.moninter.ui.Field.SmsOptinField
import com.intermarche.moninter.ui.Field.SublocalityField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.toEpochMilli
import org.threeten.bp.Month
import java.util.Locale
import javax.inject.Inject


class LoyaltyFormActivity : LoyaltyFlowActivity(R.layout.full_form_layout) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<LoyaltyFormActivity>()
    }

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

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

    private val button by bindView<Button>(R.id.full_form_next_button)

    private val formValidator = FormValidator()

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        formValidator.setFormRootView(scrollView)
        initFormFields()
    }

    private fun initFormFields() {
        if (viewModel.flowType == FlowType.CREATION) {
            setTitle(R.string.loyalty_form_title)
            button.setText(R.string.loyalty_form_create_cta)
            val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
                viewModel.form.birthDate = DateFormatter.format(year, Month.of(monthOfYear + 1), dayOfMonth, Locale.getDefault())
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
        } else {
            setTitle(R.string.loyalty_linking_title)
            button.setText(R.string.loyalty_form_link_cta)
            birthDate.editText?.apply {
                isEnabled = false
                isFocusable = false
                isFocusableInTouchMode = false
            }
            firstNameInput.editText?.isEnabled = false
            lastNameInput.editText?.isEnabled = false
        }

        viewModel.form.birthDate?.let { birthDate.text = it }

        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.genders)
        genderSpinner.setAdapter(genderAdapter)
        genderSpinner.setOnItemClickListener { _, _, position, _ -> viewModel.form.gender = genderAdapter.getItem(position) }
        viewModel.form.gender?.let { genderSpinner.text.set(it.toString()) }

        optinSmsInput.validator = SmsOptinField(viewModel.form.optinValues.find { it.value }!!.label, { viewModel.form.country }, { viewModel.form.phone })::validate
        val optinSmsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinSms.setAdapter(optinSmsAdapter)
        optinSms.setOnItemClickListener { _, _, position, _ ->
            viewModel.form.optinSms = optinSmsAdapter.getItem(position)
            optinSmsInput.validate()
        }
        viewModel.form.optinSms?.let { optinSms.text.set(it.toString()) }

        val optinEmailAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinEmail.setAdapter(optinEmailAdapter)
        optinEmail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinEmail = optinEmailAdapter.getItem(position) }
        viewModel.form.optinEmail?.let { optinEmail.text.set(it.toString()) }

        val optinMailAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinMail.setAdapter(optinMailAdapter)
        optinMail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinMail = optinMailAdapter.getItem(position) }
        viewModel.form.optinMail?.let { optinMail.text.set(it.toString()) }

        val optinShareDetailsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinShareDetails.setAdapter(optinShareDetailsAdapter)
        optinShareDetails.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinShareDetails = optinShareDetailsAdapter.getItem(position) }
        viewModel.form.optinShareDetails?.let { optinShareDetails.text.set(it.toString()) }


        val countriesAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.countries)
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
            textChangeListener = {
                viewModel.form.phone = it
                optinSmsInput.validate()
            }
            validator = { value, required -> PhoneField(false, { viewModel.form.country }).validate(value, required) }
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
            validator = { value, required -> Field.PostCodeField({ viewModel.form.country }).validate(value, required) }
        }

        cityInput.apply {
            text = viewModel.form.city
            textChangeListener = viewModel.form::city::set
            validator = CityField::validate
        }

        formValidator.getNextEmptyField()?.requestFocus()

        button.setOnClickListener { attemptNext() }
    }

    private fun showBirthDatePicker(listener: OnDateSetListener) {
        val legalSubscriptionBirthDate = viewModel.legalSubscriptionBirthDate
        val birthDate = viewModel.form.birthDate?.let { DateFormatter.parse(viewModel.form.birthDate!!) }

        (birthDate ?: legalSubscriptionBirthDate).let { date ->
            DatePickerDialog(this,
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

    private fun attemptNext() {
        if (formValidator.validateForm()) {
            goTo(LoyaltyTosActivity.createIntent(this))
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}