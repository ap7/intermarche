package com.intermarche.moninter.ui.account.signin

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.MenuItem
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.signup.SignUpEmailActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class SignInActivity : BaseActivity(R.layout.signin_activity) {

    companion object {
        const val EXTRA_TITLE_RESOURCE = "EXTRA_TITLE_RESOURCE"
        const val EXTRA_DESC_RESOURCE = "EXTRA_DESC_RESOURCE"
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"


        fun createIntent(source: Activity, titleId: Int = R.string.signin_default_title, descId: Int = R.string.signin_default_desc): Intent {
            return source.intentFor<SignInActivity>().apply {
                putExtra(EXTRA_TITLE_RESOURCE, titleId)
                putExtra(EXTRA_DESC_RESOURCE, descId)
            }

        }

        //FIXME Remove this
        fun start(source: Activity, titleId: Int, descId: Int, requestCode: Int) {
            val intent = createIntent(source, titleId, descId)
            source.startActivityForResult(intent, requestCode)
        }
    }

    private lateinit var disposable: CompositeDisposable

    private var alertDialog: AlertDialog? = null

    @Inject lateinit var viewModel: SignInViewModel
    private val formValidator = FormValidator()

    private val signInNextButton by bindView<LoadingButton>(R.id.signin_next_button)
    private val createSignUpCta by bindView<TextView>(R.id.signin_signup_cta)

    private val formContainer by bindView<LinearLayout>(R.id.signin_form_container)
    private val descriptionTextView by bindView<TextView>(R.id.signin_description)
    private val emailInputLayout by bindView<FormTextInputLayout>(R.id.signin_textinput_email)
    private val passwordInputLayout by bindView<FormTextInputLayout>(R.id.signin_textinput_password)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signInComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setTitle(intent.getIntExtra(EXTRA_TITLE_RESOURCE, R.string.signin_default_title))

        descriptionTextView.setText(intent.getIntExtra(EXTRA_DESC_RESOURCE, R.string.signin_default_desc))

        formValidator.setFormRootView(formContainer)

        signInNextButton.setOnClickListener { attemptSignIn() }
        createSignUpCta.setOnClickListener { goTo(SignUpEmailActivity.createIntent(this)) }

        emailInputLayout.validator = Field.EmailField::validate

        passwordInputLayout.apply {
            validator = Field.PasswordField::validate
            editText!!.setOnEditorActionListener(TextView.OnEditorActionListener { view, _, _ ->
                hideKeyboard(view)
                attemptSignIn()
                return@OnEditorActionListener true
            })
        }
    }

    override fun onResume() {
        super.onResume()
        disposable = CompositeDisposable()
    }

    private fun attemptSignIn() {
        disposable += viewModel.signIn(emailInputLayout.text!!, passwordInputLayout.text!!)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { signInNextButton.startAnimation() }
                .doFinally { signInNextButton.revertAnimation() }
                .subscribe({
                               setResult(RESULT_OK, Intent().apply { putExtra(NEED_STORE_UPDATED_NOTIFICATION, viewModel.storeUpdated) })
                               finish()
                           },
                           { t ->
                               when (t) {
                                   is UnauthorizedException -> {
                                       alertDialog = showAlertDialog {
                                           setTitle(R.string.signin_email_error_dialog_bad_credentials_title)
                                           setMessage(R.string.signin_email_error_dialog_bad_credentials_msg)
                                           setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                                       }
                                   }
                                   else -> {
                                       alertDialog = showAlertDialog {
                                           setTitle(R.string.signin_email_error_dialog_unknown_title)
                                           setMessage(R.string.signin_email_error_dialog_unknown_msg)
                                           t.message?.let { Timber.e(t) }
                                           setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                                       }
                                   }
                               }
                           })

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return true
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }

    override fun onStop() {
        super.onStop()
        disposable.dispose()
    }

    override fun onDestroy() {
        super.onDestroy()
        signInNextButton.dispose()
    }
}
