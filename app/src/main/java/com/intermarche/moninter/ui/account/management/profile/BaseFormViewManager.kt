package com.intermarche.moninter.ui.account.management.profile

import android.view.View
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.HOME
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.applyWithoutHintAnimation
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.wording

abstract class BaseFormViewManager(
    view: View,
    private val form: AccountProfileViewModel.FormModel,
    genders: List<Account.Gender>,
    submitForm: () -> Unit,
) : FormViewManager {

    private val genderView by view.bindView<MaterialAutoCompleteTextView>(
        R.id.account_profil_gender_autocomplete,
    )
    protected val firstNameView by view.bindView<FormTextInputLayout>(
        R.id.account_profil_textinput_firstname,
    )
    protected val lastNameView by view.bindView<FormTextInputLayout>(
        R.id.account_profil_textinput_lastname,
    )
    protected val phoneView by view.bindView<FormTextInputLayout>(
        R.id.account_profil_textinput_phone,
    )
    protected val cellPhoneView by view.bindView<FormTextInputLayout>(
        R.id.account_profil_textinput_cell_phone,
    )
    protected val nifView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_nif)
    override val submitButton by view.bindView<LoadingButton>(R.id.account_profil_save)

    init {
        genderView.apply {
            val gendersLabels = genders.map { it.label }.toTypedArray()
            setSimpleItems(gendersLabels)
            form.gender?.label?.let {
                this.setText(it, false)
            }
            setOnItemClickListener { parent, view, position, id ->
                val selectedGenderLabel = gendersLabels[position]
                form.gender = genders.first { selectedGenderLabel == it.label }
                showSubmitButton()
            }
        }

        firstNameView.applyWithoutHintAnimation {
            wording = form.firstName
            if (form.hasLoyaltyCard == false) {
                validator = Field.FirstNameField::validate
                isEnabled = true
                textChangeListener = {
                    if (it.isNotEmpty()) {
                        form.firstName = it
                        showSubmitButton()
                    }
                }
            }
        }

        lastNameView.applyWithoutHintAnimation {
            wording = form.lastName
            if (form.hasLoyaltyCard == false) {
                validator = Field.LastNameField::validate
                isEnabled = true
                textChangeListener = {
                    if (it.isNotEmpty()) {
                        form.lastName = it
                        showSubmitButton()
                    }
                }
            }
        }

        val phonesValidation: (String?) -> Boolean =
            { !phoneView.isEmpty() || !cellPhoneView.isEmpty() }
        phoneView.applyWithoutHintAnimation {
            validator = { value, required ->
                Field.CompositeField(
                    Field.PhoneField(HOME, { form.country }),
                    phonesValidation,
                    R.string.account_profile_error_field_phones,
                ).validate(value, required)
            }
            wording = form.phone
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
                Field.CompositeField(
                    Field.PhoneField(MOBILE, { form.country }),
                    phonesValidation,
                    R.string.account_profile_error_field_phones,
                ).validate(value, required)
            }
            wording = form.cellPhone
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

        if (AppVariantConfig.isNifVisible) {
            nifView.isEnabled = form.isNifEnabled
            nifView.wording = form.nif
            nifView.isRequired = form.isNifRequired
            if (form.isNifEnabled) {
                nifView.applyWithoutHintAnimation {
                    validator = { value, required ->
                        if (isPtFlavor()) {
                            Field.NifField(isPro = { form.isProfessionnal })
                                .validate(value, required)
                        } else {
                            Field.NineNumbersField.validate(
                                value,
                                required,
                            )
                        }
                    }
                    textChangeListener = {
                        form.nif = it
                        nifView.validate(checkIfEmpty = true)
                        showSubmitButton()
                    }
                }
            }
        } else {
            nifView.visibility = View.GONE
            nifView.isEnabled = false
        }

        submitButton.setOnClickListener {
            phoneView.performClick()
            cellPhoneView.performClick()
            submitForm()
        }
    }
}
