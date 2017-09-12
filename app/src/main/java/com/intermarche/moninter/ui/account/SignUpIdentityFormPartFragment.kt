package com.intermarche.moninter.ui.account

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.network.account.AccountBuilder.Country
import com.intermarche.moninter.network.account.Field.FirstNameField
import com.intermarche.moninter.network.account.Field.LastNameField
import com.intermarche.moninter.network.account.Field.PhoneField
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.utils.bindView

class SignUpIdentityFormPartFragment : Fragment() {

    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_firstname)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_phone)
    private val optinSms by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_email_autocomplete)
    private val button by bindView<Button>(R.id.signup_identity_form_next_button)

    private val formValidator = FormValidator()

    companion object {
        fun newInstance() = SignUpIdentityFormPartFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.signup_identity_form_part_fragment, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        formValidator.setFormRootView(view as ViewGroup)

        val genderAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_gender, android.R.layout.simple_spinner_item)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.setAdapter(genderAdapter)

        val optinSmsAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinSmsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinSms.setAdapter(optinSmsAdapter)

        val optinEmailAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinEmail.setAdapter(optinEmailAdapter)

        val france = resources.getStringArray(R.array.country_code)
                .zip(resources.getStringArray(R.array.countries)) { code, label -> Country(code, label) }
                .find { (code) -> code == "FRA" }!!
        phoneInput.validator = { text, isRequired -> PhoneField(france).validate(text, isRequired) }
        lastNameInput.validator = LastNameField::validate
        firstNameInput.validator = FirstNameField::validate

        button.setOnClickListener { attemptSubmit() }
    }

    private fun attemptSubmit() {
        if (formValidator.validateForm()) {
            HomeActivity.start(activity)
        }
    }

}
