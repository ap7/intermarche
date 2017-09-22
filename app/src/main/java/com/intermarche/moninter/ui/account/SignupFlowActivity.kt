package com.intermarche.moninter.ui.account

import android.os.Bundle
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.DaggerInjectionException

abstract class SignupFlowActivity(layoutId: Int) : BaseActivity(layoutId) {

    abstract var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (viewModel.shouldResetSignUpFlow) {
                SignUpEmailActivity.start(this)
                finish()
            }
        } catch (e: UninitializedPropertyAccessException) {
            throw DaggerInjectionException("You must make injection before calling super.onCreate()").initCause(e)
        }
    }
}