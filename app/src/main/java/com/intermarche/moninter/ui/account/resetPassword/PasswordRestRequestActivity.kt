package com.intermarche.moninter.ui.account.resetPassword

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityPasswordRestRequestBinding
import com.intermarche.moninter.domain.account.ResetPasswordActivationError
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class PasswordRestRequestActivity : BaseActivity(layoutId = R.layout.activity_password_rest_request) {
    companion object {
        const val EMAIL_EXTRA_KEY = "email_extra_key"
        fun createIntent(source: Context, email: String?): Intent {
            return Intent(source, PasswordRestRequestActivity::class.java)
                    .apply {
                        putExtra(EMAIL_EXTRA_KEY, email ?: "")
                    }
        }
    }

    @Inject
    lateinit var passwordRestRequestViewModelFactoryBuilder: PasswordResetRequestViewModelFactoryBuilder
    val viewModel by viewModels<PasswordResetRequestViewModel> {
        passwordRestRequestViewModelFactoryBuilder.build(intent.getStringExtra(EMAIL_EXTRA_KEY)
                                                                 ?: "")
    }
    val binding by bind<ActivityPasswordRestRequestBinding>(R.id.email_field_password_rest)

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
                is ResetPassWordSuccess -> goTo(EmailConfirmationRestPasswordActivity.createIntent(this, email = it.email))
                is EmailNewActivationRequestEvent -> displaySnackbar(getString(it.messageRes), duration = Snackbar.LENGTH_LONG, actionResId = R.string.email_not_activited_error_action, action = { _ ->
                    viewModel.requestEmailActivationNewToken(it.email)
                })
                is EmailNewActivationSuccess -> goTo(EmailActivationActivity.createFirstStepIntent(this, email = it.email))
                is ErrorMessageEvent -> displaySnackbar(it.messageRes)
                HideKeyBord -> hideKeyBoard()
            }
        })
    }
}