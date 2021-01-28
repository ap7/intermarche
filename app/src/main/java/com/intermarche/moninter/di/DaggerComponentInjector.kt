package com.intermarche.moninter.di

import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.CheckoutData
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

    fun checkoutComponent(): CheckoutComponent {
        return checkoutComponent?.let { it }
                ?: throw UninitializedComponent("Checkout component need to be initialized, use initializeCheckoutComponent()")
    }

    fun initializeCheckoutComponent(deliveries: GetDeliveriesUseCase.Deliveries,
                                    cartSummary: ShoppingCartSummary): CheckoutComponent {
        return application.component.checkoutComponentBuilder()
                .checkoutModule(CheckoutModule())
                .setCheckoutMethods(deliveries.itmDeliveryMethods)
                .setPackages(deliveries.mkpDeliveryMethods)
                .setCartSummary(cartSummary)
                .build().apply { checkoutComponent = this }
    }

    fun releaseCheckoutComponent() {
        checkoutComponent = null
    }

    data class UninitializedComponent(val msg: String) : Exception(msg)

}
