package com.intermarche.moninter.ui.account.management.profile

import android.view.View
import android.widget.ArrayAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.applyWithoutHintAnimation
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text

abstract class BaseFormViewManager(view: View,
                                   private val form: AccountProfileViewModel.FormModel,
                                   genders: List<Account.Gender>,
                                   submitForm: () -> Unit) : FormViewManager {

    private val genderSpinner by view.bindView<AutoCompleteSpinner>(R.id.account_profil_gender_autocomplete)
    private val firstNameView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_firstname)
    private val lastNameView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_lastname)
    private val phoneView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_phone)
    private val cellPhoneView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_cell_phone)
    override val submitButton by view.bindView<LoadingButton>(R.id.account_profil_save)

    init {
        genderSpinner.apply {
            setAdapter(ArrayAdapter(context, R.layout.simple_spinner_item, genders))
            setOnItemClickListener { _, _, position, _ ->
                form.gender = adapter.getItem(position) as Account.Gender
            }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) showSubmitButton() }
            form.gender?.let { text.set(it.toString()) }
        }

        firstNameView.applyWithoutHintAnimation {
            validator = Field.FirstNameField::validate
            text = form.firstName
            textChangeListener = { text ->
                form.firstName = text
                showSubmitButton()
            }
        }

        lastNameView.applyWithoutHintAnimation {
            validator = Field.LastNameField::validate
            text = form.lastName
            textChangeListener = { text ->
                form.lastName = text
                showSubmitButton()
            }
        }

        val phonesValidation: (String?) -> Boolean = { !phoneView.isEmpty() || !cellPhoneView.isEmpty() }
        phoneView.applyWithoutHintAnimation {
            validator = { value, required ->
                Field.CompositeField(Field.PhoneField(false, { form.country }),
                                                                                   phonesValidation,
                                                                                   R.string.account_profile_error_field_phones).validate(value, required)
            }
            text = form.phone
            textChangeListener = {
                form.phone = it
                cellPhoneView.validate(checkIfEmpty = true)
                if (it.isEmpty()) {
                    // Force validation to match cellPhoneView validation
                    validate(checkIfEmpty = true)
                }
                showSubmitButton()
            }
        }

        cellPhoneView.applyWithoutHintAnimation {
            validator = { value, required ->
                Field.CompositeField(Field.PhoneField(true, { form.country }),
                                                                                   phonesValidation,
                                                                                   R.string.account_profile_error_field_phones).validate(value, required)
            }
            text = form.cellPhone
            textChangeListener = {
                form.cellPhone = it
                phoneView.validate(checkIfEmpty = true)
                if (it.isEmpty()) {
                    // Force validation to match phoneView validation
                    validate(checkIfEmpty = true)
                }
                showSubmitButton()
            }
        }

        submitButton.setOnClickListener { submitForm() }
    }
}
