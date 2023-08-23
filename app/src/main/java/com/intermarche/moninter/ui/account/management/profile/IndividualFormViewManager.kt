package com.intermarche.moninter.ui.account.management.profile

import android.app.DatePickerDialog
import android.view.View
import com.google.android.material.textfield.TextInputEditText
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hideKeyboard
import org.threeten.bp.LocalDate

class IndividualFormViewManager(
    view: View,
    private val form: AccountProfileViewModel.FormModel,
    genders: List<Account.Gender>,
    private val showBirthDatePicker: (LocalDate?, DatePickerDialog.OnDateSetListener) -> Unit,
    submitForm: () -> Unit,
) : BaseFormViewManager(
    view,
    form,
    genders,
    submitForm,
) {

    private val birthDateView by view.bindView<TextInputEditText>(
        R.id.account_profil_textinput_birthdate,
    )

    init {
        form.birthDate?.let {
            val formatedDate = DateFormatter.format(it)
            birthDateView.setText(formatedDate)
        }

        birthDateView.apply {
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
    }

    private fun showBirthDatePicker() {
        showBirthDatePicker(
            form.birthDate,
            DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
                LocalDate.of(year, monthOfYear + 1, dayOfMonth).let { date ->
                    form.birthDate = date
                    birthDateView.setText(DateFormatter.format(date))
                }
            },
        )
    }
}
