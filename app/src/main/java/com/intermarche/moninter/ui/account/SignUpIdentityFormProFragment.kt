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
import com.intermarche.moninter.utils.validateField

class SignUpIdentityFormProFragment : Fragment() {

    private val scrollView by bindView<ScrollView>(R.id.signup_identity_form_pro_scrollview)
    private val genderInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_gender)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_pro_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_firstname)
    private val companyNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_company_name)
    private val nextButton by bindView<Button>(R.id.signup_identity_form_pro_next_button)

    companion object {
        fun newInstance() = SignUpIdentityFormProFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.signup_identity_form_pro_fragment, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val genderAdapter = ArrayAdapter.createFromResource(activity, R.array.signup_gender, android.R.layout.simple_spinner_item)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.setAdapter(genderAdapter)

        nextButton.setOnClickListener { attemptSubmit() }
    }

    private fun attemptSubmit() {
        var focusView: View? = null
        companyNameInput.error = null
        lastNameInput.error = null
        firstNameInput.error = null
        genderInput.error = null
        if (!firstNameInput.validateField(firstNameInput.isRequired)) focusView = firstNameInput.editText
        if (!lastNameInput.validateField(lastNameInput.isRequired)) focusView = lastNameInput.editText
        if (!genderInput.validateField(genderInput.isRequired)) focusView = genderInput.editText
        if (!companyNameInput.validateField(companyNameInput.isRequired)) focusView = firstNameInput.editText
        focusView?.let {
            scrollView.post { scrollView.smoothScrollTo(it.x.toInt(), it.y.toInt()) }
            it.requestFocus()
        } ?: HomeActivity.start(activity)
    }
}