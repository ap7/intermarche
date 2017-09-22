package com.intermarche.moninter.ui.account

import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.Field.FirstNameField
import com.intermarche.moninter.ui.account.Field.LastNameField
import com.intermarche.moninter.ui.account.Field.PhoneField
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text
import javax.inject.Inject

class SignUpIdentityFormPartFragment : Fragment() {

    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_firstname)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_phone)
    private val optinSms by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_email_autocomplete)
    private val button by bindView<Button>(R.id.signup_identity_form_next_button)

    private val formValidator = FormValidator()

    @Inject lateinit var viewModel: SignUpViewModel

    companion object {
        fun newInstance() = SignUpIdentityFormPartFragment()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.signup_identity_form_part_fragment, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        formValidator.setFormRootView(view as ViewGroup)


        val genderAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, viewModel.genders)
        genderSpinner.setAdapter(genderAdapter)
        genderSpinner.setOnItemClickListener { _, _, position, _ -> viewModel.form.gender = genderAdapter.getItem(position) }
        viewModel.form.gender?.let { genderSpinner.text.set(it.toString()) }


        val optinSmsAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, viewModel.optinValues)
        optinSmsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinSms.setAdapter(optinSmsAdapter)
        optinSms.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinSms = optinSmsAdapter.getItem(position) }
        viewModel.form.optinSms?.let { optinSms.text.set(it.toString()) }

        val optinEmailAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, viewModel.optinValues)
        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinEmail.setAdapter(optinEmailAdapter)
        optinEmail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinEmail = optinEmailAdapter.getItem(position) }
        viewModel.form.optinEmail?.let { optinEmail.text.set(it.toString()) }


        phoneInput.apply {
            validator = PhoneField(viewModel.countries.find { it.code == "FRA" }!!, false)::validate
            text = viewModel.form.phone
            textChangeListener = viewModel.form::phone::set
        }
        lastNameInput.apply {
            validator = LastNameField::validate
            text = viewModel.form.lastName
            textChangeListener = viewModel.form::lastName::set
        }
        firstNameInput.apply {
            validator = FirstNameField::validate
            text = viewModel.form.firstName
            textChangeListener = viewModel.form::firstName::set
        }

        button.setOnClickListener { attemptSubmit() }
    }

    private fun attemptSubmit() {
        if (formValidator.validateForm()) {
            activity.goTo(HomeActivity.createIntent(activity))
        }
    }

}
