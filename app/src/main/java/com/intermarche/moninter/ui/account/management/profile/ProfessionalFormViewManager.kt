package com.intermarche.moninter.ui.account.management.profile

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.utils.applyWithoutHintAnimation
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.text

class ProfessionalFormViewManager(view: View,
                                  form: AccountProfileViewModel.FormModel,
                                  genders: List<Account.Gender>,
                                  submitForm: () -> Unit) : BaseFormViewManager(view,
                                                                                form,
                                                                                genders,
                                                                                submitForm) {
    private val companyNameView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_company_name)
    private val companyIdView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_company_id)

    init {
        companyNameView.applyWithoutHintAnimation {
            validator = Field.CompanyNameField::validate
            text = form.companyName
            textChangeListener = { text ->
                form.companyName = text
                showSubmitButton()
            }
        }

        companyIdView.applyWithoutHintAnimation {
            validator = Field.SirenField::validate
            text = form.companyId
            textChangeListener = { text ->
                form.companyId = text
                showSubmitButton()
            }
        }

        firstNameView.hint = view.resources.getString(R.string.signup_identity_pro_field_firstname)
        lastNameView.hint = view.resources.getString(R.string.signup_identity_pro_field_lastname)

        submitButton.setOnClickListener {
            phoneView.performClick()
            cellPhoneView.performClick()
            submitForm()
        }
    }
}