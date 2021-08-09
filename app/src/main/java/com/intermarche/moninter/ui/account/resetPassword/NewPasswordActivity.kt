package com.intermarche.moninter.ui.account.resetPassword

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.ActivityNewPasswordBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.ErrorMessageEvent
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.GoToStepOne
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.HideKeyBord
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.RequestNewToken
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.RequestResetPasswordSuccess
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.Success
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class NewPasswordActivity : BaseActivity(R.layout.activity_new_password) {
    companion object {
        private const val TOKEN_EXTRA_KEY = "TOKEN_EXTRA_KEY"
        private const val EMAIL_EXTRA_KEY = "EMAIL_EXTRA_KEY"
        fun createIntent(source: Context, token: String?, email: String?): Intent {
            return source.intentFor<NewPasswordActivity>().apply {
                putExtra(TOKEN_EXTRA_KEY, token)
                putExtra(EMAIL_EXTRA_KEY, email)
            }
        }
    }

    @Inject
    lateinit var passwordRestRequestViewModelFactoryBuilder: PasswordResetRequestViewModelFactoryBuilder
    val viewModel by viewModels<NewPasswordViewModel> {
        passwordRestRequestViewModelFactoryBuilder.buildNewPasswordView(intent.getStringExtra(TOKEN_EXTRA_KEY)
                                                                                ?: "")
    }
    val binding by bind<ActivityNewPasswordBinding>(R.id.new_password)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        initToolbar()
        displayUpAsBack(true)
        toolbar?.setNavigationOnClickListener {
            goTo(HomeActivity.createIntentNewTask(this))
        }
        binding.model = viewModel
        viewModel.onEvent.observe(this, {
            when (it) {
                is ErrorMessageEvent -> displaySnackbar(it.messageRes)
                HideKeyBord -> hideKeyBoard()
                RequestNewToken -> {
                    showAlertDialog {
                        setTitle(string.new_password_token_invalid_title)
                        setMessage(string.new_password_token_invalid_msg)
                        setPositiveButton(string.request_new_token_pwd) { _, _ ->
                            val email = intent.getStringExtra(EMAIL_EXTRA_KEY)
                            viewModel.requestNewToken(email)
                        }
                        setNegativeButton(string.cancel) { _, _ ->

                        }
                    }
                }
                Success -> {
                    finish()
                    goTo(NewPasswordConfirmationActivity.createIntent(this))
                }
                GoToStepOne -> {
                    finish()
                    goTo(PasswordResetRequestActivity.createIntent(this, email = null))
                }
                is RequestResetPasswordSuccess -> {
                    finish()
                    goTo(EmailConfirmationResetPasswordActivity.createIntent(this, it.email))
                }
            }
        })

    }
}