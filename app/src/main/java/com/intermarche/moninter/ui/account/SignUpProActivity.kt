package com.intermarche.moninter.ui.account

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ScrollView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.network.account.AccountBuilder.Country
import com.intermarche.moninter.network.account.Field.AddressField
import com.intermarche.moninter.network.account.Field.BuildingField
import com.intermarche.moninter.network.account.Field.CompanyNameField
import com.intermarche.moninter.network.account.Field.EmailField
import com.intermarche.moninter.network.account.Field.FirstNameField
import com.intermarche.moninter.network.account.Field.LastNameField
import com.intermarche.moninter.network.account.Field.LocalityField
import com.intermarche.moninter.network.account.Field.PhoneField
import com.intermarche.moninter.network.account.Field.PostCodeField
import com.intermarche.moninter.network.account.Field.SirenField
import com.intermarche.moninter.network.account.Field.SublocalityField
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.startActivity

class SignUpProActivity : BaseActivity(R.layout.signup_pro_activity) {


    companion object {
        fun start(source: Context) {
            source.startActivity<SignUpProActivity>()
        }
    }

    private val scrollView by bindView<ScrollView>(R.id.signup_pro_scrollview)
    private val genderInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_gender)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_pro_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_email)
    private val companyNameInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_company_name)
    private val sirenInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_siren)
    private val addressInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_address)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_sublocality)
    private val localityInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_locality)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_postcode)
    private val countryInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_country)
    private val countrySpinner by bindView<AutoCompleteSpinner>(R.id.signup_pro_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_phone)

    private val optinSms by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_email_autocomplete)
    private val optinMail by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_mail_autocomplete)
    private val optinShareDetails by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_share_details_autocomplete)

    private val button by bindView<Button>(R.id.signup_pro_next_button)

    private val formValidator = FormValidator()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.signup_pro_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        formValidator.setFormRootView(scrollView)

        val genderAdapter = ArrayAdapter.createFromResource(this, R.array.signup_gender, android.R.layout.simple_spinner_item)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.setAdapter(genderAdapter)

        val optinSmsAdapter = ArrayAdapter.createFromResource(this, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinSmsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinSms.setAdapter(optinSmsAdapter)

        val optinEmailAdapter = ArrayAdapter.createFromResource(this, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinEmail.setAdapter(optinEmailAdapter)

        val optinMailAdapter = ArrayAdapter.createFromResource(this, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinMail.setAdapter(optinMailAdapter)

        val optinShareDetailsAdapter = ArrayAdapter.createFromResource(this, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinShareDetails.setAdapter(optinShareDetailsAdapter)

        val countries = resources.getStringArray(R.array.country_code).zip(resources.getStringArray(R.array.countries)) { code, label -> Country(code, label) }
        val countriesAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, countries)
        countrySpinner.text.clear()
        countrySpinner.setAdapter(countriesAdapter)
        countrySpinner.setOnItemClickListener { parent, _, position, _ ->
            val country = parent.getItemAtPosition(position) as Country
            postCodeInput.validator = { text, isRequired -> PostCodeField(country).validate(text, isRequired) }
            phoneInput.validator = { text, isRequired -> PhoneField(country).validate(text, isRequired) }
            formValidator.validateFields(false, postCodeInput, phoneInput)
        }

        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinShareDetails.setAdapter(optinShareDetailsAdapter)

        lastNameInput.validator = LastNameField::validate
        firstNameInput.validator = FirstNameField::validate
        emailInput.validator = EmailField::validate
        companyNameInput.validator = CompanyNameField::validate
        sirenInput.validator = SirenField::validate
        addressInput.validator = AddressField::validate
        buildingInput.validator = BuildingField::validate
        sublocalityInput.validator = SublocalityField::validate
        localityInput.validator = LocalityField::validate

        button.setOnClickListener {
            if (formValidator.validateForm()) {
                //TODO Create Account
            }
        }
    }
}