package com.intermarche.moninter.ui.account

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ScrollView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.isPhoneValid
import com.intermarche.moninter.utils.validateField

class SignUpIdentityFormPartFragment : Fragment() {

    private val scrollView by bindView<ScrollView>(R.id.signup_identity_form_part_scrollview)
    private val genderInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_gender)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_firstname)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_phone)
    private val optinSmsInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_part_textinput_optin_sms)
    private val optinSms by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_sms_autocomplete)
    private val optinEmailInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_part_textinput_optin_email)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_email_autocomplete)
    private val button by bindView<Button>(R.id.signup_identity_form_next_button)

    companion object {
        fun newInstance() = SignUpIdentityFormPartFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.signup_identity_form_part_fragment, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val genderAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_gender, android.R.layout.simple_spinner_item)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.setAdapter(genderAdapter)

        val optinSmsAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinSmsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinSms.setAdapter(optinSmsAdapter)

        val optinEmailAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_optin, android.R.layout.simple_spinner_item)
        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinEmail.setAdapter(optinEmailAdapter)

        button.setOnClickListener { attemptSubmit() }
    }

    private fun attemptSubmit() {
        var focusView: View? = null
        optinSmsInput.error = null
        optinEmailInput.error = null
        phoneInput.error = null
        lastNameInput.error = null
        firstNameInput.error = null
        genderInput.error = null
        if (!optinSmsInput.validateField(optinSmsInput.isRequired)) focusView = optinSmsInput.editText
        if (!optinEmailInput.validateField(optinEmailInput.isRequired)) focusView = optinEmailInput.editText
        if (!phoneInput.validateField(phoneInput.isRequired) { it.isPhoneValid() }) focusView = phoneInput.editText
        if (!lastNameInput.validateField(lastNameInput.isRequired)) focusView = lastNameInput.editText
        if (!firstNameInput.validateField(firstNameInput.isRequired)) focusView = firstNameInput.editText
        if (!genderInput.validateField(genderInput.isRequired)) focusView = genderInput.editText
        focusView?.let {
            scrollView.post { scrollView.smoothScrollTo(it.x.toInt(), it.y.toInt()) }
            it.requestFocus()
        } ?: HomeActivity.start(activity)
    }

}
