package com.intermarche.moninter

import com.intermarche.moninter.ui.account.SignUpComponent
import com.intermarche.moninter.ui.account.SignUpModule
import com.intermarche.moninter.ui.account.signin.SignInComponent
import com.intermarche.moninter.ui.account.signin.SignInModule

class DaggerComponentInjector(private val application: MonInterApplication) {

    private var signUpComponent: SignUpComponent? = null
    private var signInComponent: SignInComponent? = null

    fun appComponent(): AppComponent = application.component

    fun signUpComponent(): SignUpComponent {
        return signUpComponent ?: application.component.signUpComponentBuilder()
                .signUpModule(SignUpModule())
                .build().apply { signUpComponent = this }
    }

    fun signInComponent(): SignInComponent {
        return signInComponent ?: application.component.signInComponentBuilder()
                .signInModule(SignInModule())
                .build().apply { signInComponent = this }
    }

    fun releaseSignUpComponent() {
        signUpComponent = null
    }
}