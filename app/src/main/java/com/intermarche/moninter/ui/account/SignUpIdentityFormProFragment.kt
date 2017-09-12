package com.intermarche.moninter.ui.account

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.network.account.Field.CompanyNameField
import com.intermarche.moninter.network.account.Field.FirstNameField
import com.intermarche.moninter.network.account.Field.LastNameField
import com.intermarche.moninter.utils.bindView

class SignUpIdentityFormProFragment : Fragment() {

    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_pro_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_firstname)
    private val companyNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_company_name)
    private val nextButton by bindView<Button>(R.id.signup_identity_form_pro_next_button)

    private val formValidator = FormValidator()


    companion object {
        fun newInstance() = SignUpIdentityFormProFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.signup_identity_form_pro_fragment, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        formValidator.setFormRootView(view as ViewGroup)

        val genderAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_gender, android.R.layout.simple_spinner_item)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.setAdapter(genderAdapter)

        nextButton.setOnClickListener { attemptSubmit() }

        lastNameInput.validator = LastNameField::validate
        firstNameInput.validator = FirstNameField::validate
        companyNameInput.validator = CompanyNameField::validate
    }

    private fun attemptSubmit() {
        if (formValidator.validateForm()) {
            SignUpProActivity.start(activity)
        }
    }
}