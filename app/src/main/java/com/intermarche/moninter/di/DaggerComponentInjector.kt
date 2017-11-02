package com.intermarche.moninter.di

import com.intermarche.moninter.app.MonInterApplication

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