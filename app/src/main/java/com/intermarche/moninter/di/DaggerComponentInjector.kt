package com.intermarche.moninter.di

import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary

class DaggerComponentInjector(private val application: MonInterApplication) {

    private var signUpComponent: SignUpComponent? = null
    private var signInComponent: SignInComponent? = null
    private var checkoutComponent: CheckoutComponent? = null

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
        return signInComponent ?: application.component.signInComponentBuilder()
                .signInModule(SignInModule())
                .build()
    }

    fun releaseSignInComponent() {
        signInComponent = null
    }

    fun checkoutComponent(checkoutMethods: CheckoutMethods? = null,
                          cartSummary: ShoppingCartSummary? = null): CheckoutComponent {
        return checkoutComponent ?: application.component.checkoutComponentBuilder()
                .checkoutModule(CheckoutModule())
                .apply { checkoutMethods?.let { checkoutMethods(it) } }
                .apply { cartSummary?.let { cartSummary(it) } }
                .build().apply { checkoutComponent = this }
    }


    fun releaseCheckoutComponent() {
        checkoutComponent = null
    }

}