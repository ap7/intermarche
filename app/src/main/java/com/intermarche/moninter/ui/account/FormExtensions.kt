package com.intermarche.moninter.ui.account

import android.text.InputType
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.FormTextInputLayout


// Postal Code
fun FormTextInputLayout.configureForPostalCode(country: Account.Country) {
    validator = Field.PostCodeField(country)::validate
    editText?.inputType = if (country.code == Account.Country.FRANCE_CODE) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT
}
