package com.intermarche.moninter.ui.account

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.TextInputLayout
import android.support.v7.app.AlertDialog
import android.widget.Button
import android.widget.TextView
import com.google.gson.Gson
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.UnauthorizedException
import com.intermarche.moninter.network.account.NetworkSignInService
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import kotlin.LazyThreadSafetyMode.NONE

class SignInActivity : BaseActivity(R.layout.signin_activity) {

    companion object {
        const val EXTRA_TITLE_RESOURCE = "EXTRA_TITLE_RESOURCE"
        const val EXTRA_DESC_RESOURCE = "EXTRA_DESC_RESOURCE"

        fun start(source: Activity, titleId: Int, descId: Int, requestCode: Int) {
            val intent = source.intentFor<SignInActivity>().apply {
                putExtra(EXTRA_TITLE_RESOURCE, titleId)
                putExtra(EXTRA_DESC_RESOURCE, descId)
            }

            source.startActivityForResult(intent, requestCode)
        }
    }

    private var disposable: CompositeDisposable? = null

    private var alertDialog: AlertDialog? = null
    private val userPreferences by lazy(NONE) { UserPreferences(AndroidSharedPreferencesStorage(this), Gson()) }


    private val viewModel by lazy(NONE) {
        SignInViewModel(signInService = NetworkSignInService(HttpApiFactory(BuildConfig.SIGNIN_API_BASE_URL).createHttpAPi(),
                                                             userPreferences = userPreferences))
    }

    val signInNextButton by bindView<Button>(R.id.signin_next_button)
    val createSignUpCta by bindView<TextView>(R.id.signin_signup_cta)

    private val descriptionTextView by bindView<TextView>(R.id.signin_description)
    private val emailInputLayout by bindView<TextInputLayout>(R.id.signin_textinput_email)
    private val passwordInputLayout by bindView<TextInputLayout>(R.id.signin_textinput_password)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.signin_toolbar))

        supportActionBar?.apply {
            setTitle(intent.getIntExtra(EXTRA_TITLE_RESOURCE, R.string.signin_default_title))
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
        }
        descriptionTextView.setText(intent.getIntExtra(EXTRA_DESC_RESOURCE, R.string.signin_default_desc))

        signInNextButton.setOnClickListener { attemptSignIn() }
        createSignUpCta.setOnClickListener { SignUpEmailActivity.start(this, userPreferences.getStore()!!) }
    }

    override fun onResume() {
        super.onResume()
        disposable = CompositeDisposable()
    }

    private fun attemptSignIn() {

        disposable!! += viewModel.signIn(emailInputLayout.text!!, passwordInputLayout.text!!)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               setResult(RESULT_OK)
                               finish()
                           },
                           { t ->
                               when (t) {
                                   is UnauthorizedException -> {
                                       alertDialog = showAlertDialog {
                                           setTitle(R.string.signin_email_error_dialog_bad_credentials_title)
                                           setMessage(R.string.signin_email_error_dialog_bad_credentials_msg)
                                           setPositiveButton(android.R.string.ok) { dialog, _ -> dialog.dismiss() }
                                       }
                                   }
                                   else -> {
                                       alertDialog = showAlertDialog {
                                           setTitle(R.string.signin_email_error_dialog_unknown_title)
                                           t.message?.let { setMessage(it) }
                                           setPositiveButton(android.R.string.ok) { dialog, _ -> dialog.dismiss() }
                                       }
                                   }
                               }
                           })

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