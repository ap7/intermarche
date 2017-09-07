package com.intermarche.moninter.ui.account

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.TextInputLayout
import android.support.v7.app.AlertDialog
import android.support.v7.widget.Toolbar
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import com.google.gson.Gson
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.account.NetworkAccountService
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isEmailValid
import com.intermarche.moninter.utils.isPasswordValid
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.validateField
import io.fabric.sdk.android.services.common.CommonUtils
import io.reactivex.disposables.CompositeDisposable
import org.parceler.Parcels


class SignUpEmailActivity : BaseActivity(R.layout.signup_email_activity) {

    companion object {
        private val EXTRA_STORE = "EXTRA_STORE"
        fun start(source: Context, store: Store) {
            val intent = source.intentFor<SignUpEmailActivity>()
            intent.putExtra(EXTRA_STORE, Parcels.wrap(store))
            source.startActivity(intent)
        }
    }

    private val toolbar by bindView<Toolbar>(R.id.signup_email_toolbar)

    private val storeChange by bindView<TextView>(R.id.signup_email_selectedstore_change)
    private val storeName by bindView<TextView>(R.id.signup_email_selectedstore_name)
    private val storeAddress by bindView<TextView>(R.id.signup_email_selectedstore_address)
    private val storeCity by bindView<TextView>(R.id.signup_email_selectedstore_city)

    private val emailInputLayout by bindView<TextInputLayout>(R.id.signup_email_textinput_email)
    private val passwordInputLayout by bindView<TextInputLayout>(R.id.signup_email_textinput_password)


    private val viewModel = SignUpEmailViewModel(NetworkAccountService(HttpApiFactory(BuildConfig.ACCOUNT_API_BASE_URL).createHttpAPi(), Gson()))

    private var disposable: CompositeDisposable? = null

    private var alertDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        findViewById<LinearLayout>(R.id.signup_form_container)?.apply {
            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) CommonUtils.hideKeyboard(this@SignUpEmailActivity, this)
            }
        }

        emailInputLayout.editText!!.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && emailInputLayout.validateField(true) { it.isEmailValid() }) {
                emailInputLayout.error = null
            }
        }

        passwordInputLayout.editText!!.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && passwordInputLayout.validateField(true) { it.isPasswordValid() }) {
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

        findViewById<View>(R.id.signup_email_next_button).setOnClickListener { attemptSubmit() }
        findViewById<View>(R.id.signup_email_later_button).setOnClickListener {
            HomeActivity.start(this)
            finish()
        }
        storeChange.apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setOnClickListener { StoreLocatorActivity.startForResult(this@SignUpEmailActivity, 1) }
        }
        bindStore(Parcels.unwrap<Store>(intent.getParcelableExtra(EXTRA_STORE)))
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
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

        if (!passwordInputLayout.validateField(true) { it.isPasswordValid() }) focusView = passwordInputLayout.editText
        if (!emailInputLayout.validateField(true) { it.isEmailValid() }) focusView = emailInputLayout.editText

        if (focusView != null) {
            focusView.requestFocus()
        } else {
            disposable = CompositeDisposable()
            disposable!! += viewModel.validateForm(emailInputLayout.text!!, passwordInputLayout.text!!)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe(
                            { SignUpIdentityActivity.start(this@SignUpEmailActivity) },
                            { t ->
                                when (t) {
                                    is EmailAlreadyExistException -> {
                                        alertDialog = showAlertDialog {
                                            setTitle(R.string.signup_email_error_dialog_already_exist_title)
                                            setMessage(R.string.signup_email_error_dialog_already_exist_message)
                                            setPositiveButton(R.string.signup_email_error_dialog_already_exist_action) { dialog, _ -> dialog.dismiss() }
                                        }
                                    }
                                    is InactiveAccountException -> {
                                        alertDialog = showAlertDialog {
                                            setTitle(R.string.signup_email_error_dialog_inactive_account_title)
                                            setMessage(R.string.signup_email_error_dialog_inactive_account_message)
                                            setPositiveButton(R.string.signup_email_error_dialog_inactive_account_action) { dialog, _ -> dialog.dismiss() }
                                        }
                                    }
                                    else -> {
                                        alertDialog = showAlertDialog {
                                            setTitle(R.string.signup_email_error_dialog_unkown_title)
                                            t.message?.let { setMessage(it) }
                                            setPositiveButton(android.R.string.ok) { dialog, _ -> dialog.dismiss() }
                                        }
                                    }
                                }
                            }
                    )
        }
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }

    override fun onStop() {
        super.onStop()
        disposable?.dispose()
    }
}
