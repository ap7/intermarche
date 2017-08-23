package com.intermarche.moninter.ui.account

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.TextInputLayout
import android.support.v7.widget.Toolbar
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isEmailValid
import com.intermarche.moninter.utils.isPasswordValid
import com.intermarche.moninter.utils.tint
import org.parceler.Parcels


class SignUpActivity : BaseActivity(R.layout.signup_activity) {

    companion object {
        private val EXTRA_STORE = "EXTRA_STORE"
        fun start(source: Context, store: Store) {
            val intent = source.intentFor<SignUpActivity>()
            intent.putExtra(EXTRA_STORE, Parcels.wrap(store))
            source.startActivity(intent)
        }
    }

    private val toolbar by bindView<Toolbar>(R.id.signup_toolbar)

    private val storeChange by bindView<TextView>(R.id.signup_selectedstore_change)
    private val storeName by bindView<TextView>(R.id.signup_selectedstore_name)
    private val storeAddress by bindView<TextView>(R.id.signup_selectedstore_address)
    private val storeCity by bindView<TextView>(R.id.signup_selectedstore_city)

    private val emailInputLayout by bindView<TextInputLayout>(R.id.signup_textinput_email)
    private val passwordInputLayout by bindView<TextInputLayout>(R.id.signup_textinput_password)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        emailInputLayout.editText!!.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && emailInputLayout.validateField { it.isEmailValid() }) {
                emailInputLayout.error = null
            }
        }

        passwordInputLayout.editText!!.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && passwordInputLayout.validateField { it.isPasswordValid() }) {
                passwordInputLayout.error = null
            }
        }
        passwordInputLayout.editText!!.setOnEditorActionListener(TextView.OnEditorActionListener { _, id, _ ->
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
        storeChange.apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setOnClickListener { StoreLocatorActivity.startForResult(this@SignUpActivity, 1) }
        }
        bindStore(Parcels.unwrap<Store>(intent.getParcelableExtra(EXTRA_STORE)))
    }

    private fun bindStore(store: Store) {
        storeName.text = SpannableStringBuilder(store.modelLabel)
                .apply {
                    setSpan(ForegroundColorSpan(getColorCompat(R.color.accent)), 0,
                            store.modelLabel.length,
                            Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }.append(" ${store.tradeNameLabel} ${store.address.townLabel}")
        storeAddress.text = store.address.address
        storeCity.text = "${store.address.postCode} ${store.address.townLabel}"
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            bindStore(Parcels.unwrap(data?.getParcelableExtra(StoreLocatorActivity.EXTRA_STORE)))
        }
    }

    private fun attemptSubmit() {
        emailInputLayout.error = null
        passwordInputLayout.error = null

        var focusView: View? = null

        if (!passwordInputLayout.validateField { it.isPasswordValid() }) focusView = passwordInputLayout.editText
        if (!emailInputLayout.validateField { it.isEmailValid() }) focusView = emailInputLayout.editText

        focusView?.requestFocus() ?: HomeActivity.start(this)
    }

}

private fun TextInputLayout.validateField(f: (String) -> Either<Boolean, Int>): Boolean {
    val result = f(editText!!.text.toString())
    if (!result.value) {
        error = context.getString(result.message)
    }
    return result.value
}
