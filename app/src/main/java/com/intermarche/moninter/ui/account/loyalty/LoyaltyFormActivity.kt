package com.intermarche.moninter.ui.account.loyalty

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.ScrollView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType
import com.intermarche.moninter.ui.account.signup.OptinValue
import com.intermarche.moninter.ui.shared.views.OptionsTextView
import com.intermarche.moninter.ui.shared.views.countryOptionsAdapter
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.ui.shared.views.form.Field.SublocalityField
import com.intermarche.moninter.ui.shared.views.form.FormRadioGroupLayout
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.shared.views.genderOptionsAdapter
import com.intermarche.moninter.ui.shared.views.optInOptionsAdapter
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showLegalBirthDatePicker
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.unsafeLazy
import org.threeten.bp.Month
import java.util.Locale
import javax.inject.Inject


class LoyaltyFormActivity : LoyaltyFlowActivity(R.layout.loyalty_creation_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<LoyaltyFormActivity>()
    }

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private val scrollView by bindView<ScrollView>(R.id.full_form_scrollview)
    private val genderView by bindView<OptionsTextView>(R.id.full_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_email)
    private val addressInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_address)
    private val birthDate by bindView<FormTextInputLayout>(R.id.full_form_textinput_birthdate)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_locality)
    private val cityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_city)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_postcode)
    private val countryView by bindView<OptionsTextView>(R.id.full_form_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_phone)

    private val optinSms by bindView<FormRadioGroupLayout>(R.id.full_form_optin_sms)
    private val optinEmail by unsafeLazy { findViewById<FormRadioGroupLayout>(R.id.full_form_optin_email).radioGroup }
    private val optinMail by unsafeLazy { findViewById<FormRadioGroupLayout>(R.id.full_form_optin_mail).radioGroup }
    private val optinShareDetails by unsafeLazy { findViewById<FormRadioGroupLayout>(R.id.full_form_optin_share_details).radioGroup }

    private val button by bindView<Button>(R.id.full_form_next_button)

    private val formValidator = FormValidator()
    private var dialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        formValidator.setFormRootView(scrollView)
        initFormFields()
    }

    override fun onPause() {
        dialog?.dismiss()
        super.onPause()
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

        genderView.apply {
            options = genderOptionsAdapter(viewModel.form.genders)
            addOnOptionChangeListener { _, value -> viewModel.form.gender = value as Account.Gender? }
            viewModel.form.gender?.let { selectOption(it) }
        }

        val optinValues = viewModel.form.optinValues.map { Pair(it.label, it) }

        optinSms.validator = SmsOptinField(viewModel.form.optinValues.find { it.value }!!.toString(), { viewModel.form.country }, { viewModel.form.phone })::validate
        optinSms.radioGroup.apply {
            adapter = optInOptionsAdapter(optinValues)
            addOnOptionChangeListener { _, value -> viewModel.form.optinSms = value as OptinValue? }
            viewModel.form.optinSms?.let { selectOption(it) }
        }

        optinEmail.apply {
            adapter = optInOptionsAdapter(optinValues)
            addOnOptionChangeListener { _, value -> viewModel.form.optinEmail = value as OptinValue? }
            viewModel.form.optinEmail?.let { selectOption(it) }
        }
        optinMail.apply {
            adapter = optInOptionsAdapter(optinValues)
            addOnOptionChangeListener { _, value -> viewModel.form.optinMail = value as OptinValue? }
            viewModel.form.optinMail?.let { selectOption(it) }
        }
        optinShareDetails.apply {
            adapter = optInOptionsAdapter(optinValues)
            addOnOptionChangeListener { _, value -> viewModel.form.optinShareDetails = value as OptinValue? }
            viewModel.form.optinShareDetails?.let { selectOption(it) }
        }

        countryView.options = countryOptionsAdapter(viewModel.form.countries)
        countryView.addOnOptionChangeListener { _, value ->
            (value as Account.Country?).let { country ->
                viewModel.form.country = country
                country?.let { postCodeInput.configureForPostalCode(it) }
            }
            optinSms.validate(checkIfEmpty = false)
            postCodeInput.validate(checkIfEmpty = false)
        }
        viewModel.form.country?.let {
            countryView.selectOption(it)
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
                optinSms.validate()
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
        val birthDate = viewModel.form.birthDate?.let { DateFormatter.parse(it) }
        dialog = showLegalBirthDatePicker(listener, birthDate)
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