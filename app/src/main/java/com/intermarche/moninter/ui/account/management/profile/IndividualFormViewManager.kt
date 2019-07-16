package com.intermarche.moninter.ui.account.management.profile

import android.app.DatePickerDialog
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.applyWithoutHintAnimation
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.text
import org.threeten.bp.LocalDate
import java.util.Locale

class IndividualFormViewManager(view: View,
                                private val form: AccountProfileViewModel.FormModel,
                                genders: List<Account.Gender>,
                                private val locale: Locale,
                                private val showBirthDatePicker: (LocalDate?, DatePickerDialog.OnDateSetListener) -> Unit,
                                submitForm: () -> Unit) : BaseFormViewManager(view,
                                                                              form,
                                                                              genders,
                                                                              submitForm) {
    private val birthDateView by view.bindView<FormTextInputLayout>(R.id.account_profil_textinput_birthdate)

    init {
        birthDateView.applyWithoutHintAnimation { text = form.birthDate?.let { DateFormatter.format(it) } }
        birthDateView.editText?.apply {
            keyListener = null
            setOnClickListener { view ->
                post { view.hideKeyboard() }
                post { showBirthDatePicker() }
            }
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    view.performClick()
                    showSubmitButton()
                }
            }
        }

        firstNameView.hint = view.resources.getString(R.string.signup_identity_part_field_firstname)
        lastNameView.hint = view.resources.getString(R.string.signup_identity_part_field_lastname)

        submitButton.setOnClickListener {
            phoneView.performClick()
            cellPhoneView.performClick()
            birthDateView.performClick()
            submitForm()
        }

    }

    private fun showBirthDatePicker() {
        showBirthDatePicker(form.birthDate,
                            DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
                                LocalDate.of(year, monthOfYear + 1, dayOfMonth).let { date ->
                                    form.birthDate = date
                                    birthDateView.text = DateFormatter.format(date)
                                }
                            })
    }
}