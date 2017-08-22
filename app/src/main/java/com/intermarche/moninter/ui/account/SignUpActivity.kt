package com.intermarche.moninter.ui.account

import android.content.Context
import android.os.Bundle
import android.support.design.widget.TextInputLayout
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import com.google.gson.Gson
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isEmailValid
import com.intermarche.moninter.utils.isPasswordValid
import kotlin.LazyThreadSafetyMode.NONE


class SignUpActivity : BaseActivity(R.layout.signup_activity) {

    companion object {
        fun start(source: Context) {
            val intent = source.intentFor<SignUpActivity>()
            source.startActivity(intent)
        }
    }

    private val emailInputLayout by bindView<TextInputLayout>(R.id.signup_textinput_email)
    private val emailView by bindView<EditText>(R.id.signup_email)
    private val passwordInputLayout by bindView<TextInputLayout>(R.id.signup_textinput_password)
    private val passwordView by bindView<EditText>(R.id.signup_password)

    private val viewModel by lazy(NONE) { SignUpViewModel(UserPreferences(AndroidSharedPreferencesStorage(this), Gson())) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        emailView.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && emailView.validateField(emailInputLayout) { it.isEmailValid() }) {
                emailInputLayout.error = null
            }
        }

        passwordView.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && passwordView.validateField(passwordInputLayout) { it.isPasswordValid() }) {
                passwordInputLayout.error = null
            }
        }
        passwordView.setOnEditorActionListener(TextView.OnEditorActionListener { _, id, _ ->
            if (id == EditorInfo.IME_ACTION_NEXT || id == EditorInfo.IME_NULL) {
                attemptSubmit()
                return@OnEditorActionListener true
            }
            false
        })

        findViewById<View>(R.id.signup_next_button).setOnClickListener { attemptSubmit() }
        findViewById<View>(R.id.signup_later_button).setOnClickListener {
            HomeActivity.start(this)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.observeSavedStore()
                .subscribeOn(ItmSchedulers.computation())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { store ->

                }
    }

    private fun attemptSubmit() {
        emailInputLayout.error = null
        passwordInputLayout.error = null

        var focusView: View? = null

        if (!passwordView.validateField(passwordInputLayout) { it.isPasswordValid() }) focusView = passwordView
        if (!emailView.validateField(emailInputLayout) { it.isEmailValid() }) focusView = emailView

        focusView?.requestFocus() ?: HomeActivity.start(this)
    }

}

private fun EditText.validateField(inputLayout: TextInputLayout, f: (String) -> Either<Boolean, Int>): Boolean {
    val result = f(text.toString())
    if (!result.value) {
        inputLayout.error = context.getString(result.message)
    }
    return result.value
}

