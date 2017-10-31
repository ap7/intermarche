package com.intermarche.moninter

import com.intermarche.moninter.ui.account.signup.SignUpComponent
import com.intermarche.moninter.ui.account.signup.SignUpModule
import com.intermarche.moninter.ui.account.signin.SignInComponent
import com.intermarche.moninter.ui.account.signin.SignInModule

class DaggerComponentInjector(private val application: MonInterApplication) {

    private var signUpComponent: SignUpComponent? = null

    fun appComponent(): AppComponent = application.component

    fun signUpComponent(): SignUpComponent {
        return signUpComponent ?: application.component.signUpComponentBuilder()
                .signUpModule(SignUpModule())
                .build().apply { signUpComponent = this }
    }

    fun releaseSignUpComponent() {
        signUpComponent = null
    }

    fun signInComponent(): SignInComponent {
        return application.component.signInComponentBuilder()
                .signInModule(SignInModule())
                .build()
    }

}