package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.shared.views.form.Field.CompanyNameField
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.text
import javax.inject.Inject

abstract class SignUpTypeProBaseFragment : BaseFragment() {

    abstract val onSuccessValidation: () -> Unit

    private val genderView by bindView<OptionalSpinner>(R.id.signup_identity_form_pro_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_firstname)
    private val companyNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_pro_textinput_company_name)
    private val nextButton by bindView<Button>(R.id.signup_identity_form_pro_next_button)

    private var alertDialog: AlertDialog? = null

    private val formValidator = FormValidator()

    @Inject lateinit var viewModel: SignUpViewModel

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        requireActivity().injector.signUpComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.signup_identity_form_pro_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        formValidator.setFormRootView(view as ViewGroup)

        genderView.apply {
            values = viewModel.form.selectableGenders
            addOnValueChangeListener { value -> viewModel.form.gender = value as Account.Gender? }
            selectedValue = viewModel.form.gender
        }

        nextButton.setOnClickListener { attemptSubmit() }

        lastNameInput.apply {
            text = viewModel.form.lastName
            validator = LastNameField::validate
            textChangeListener = viewModel.form::lastName::set
        }

        firstNameInput.apply {
            text = viewModel.form.firstName
            validator = FirstNameField::validate
            textChangeListener = viewModel.form::firstName::set
            editText!!.setOnEditorActionListener(TextView.OnEditorActionListener { view, _, _ ->
                activity?.hideKeyboard(view)
                attemptSubmit()
                return@OnEditorActionListener true
            })
        }

        companyNameInput.apply {
            text = viewModel.form.companyName
            validator = CompanyNameField::validate
            textChangeListener = viewModel.form::companyName::set
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SignUpTypeProBaseActivity.SHOW_PRO_ACTIVITY_EXTRA)
            requireActivity().finish()
    }


    private fun attemptSubmit() {
        if (formValidator.validateForm()) {
            onSuccessValidation()
        } else {
            alertDialog = activity?.showAlertDialog {
                setTitle(R.string.signup_form_alert_title)
                setMessage(R.string.signup_form_alert_body)
                setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
            }
        }
    }


    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }
}