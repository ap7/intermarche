package com.intermarche.moninter.ui.account.signup

import android.os.Bundle
import com.intermarche.moninter.di.DaggerInjectionException
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsActivity
import com.intermarche.moninter.utils.goTo

abstract class SignUpFlowActivity(layoutId: Int) : PagerViewBaseActivity(layoutId) {

    abstract var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (viewModel.shouldResetSignUpFlow) {
                goTo(SignUpCredentialsActivity.createIntent(this))
                finish()
            }
        } catch (e: UninitializedPropertyAccessException) {
            throw DaggerInjectionException("You must make injection before calling super.onCreate()").initCause(
                e
            )
        }
    }
}
