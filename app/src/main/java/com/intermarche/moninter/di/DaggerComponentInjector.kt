package com.intermarche.moninter.di

import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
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

    fun initializeCheckoutComponent(deliveryMethods: DeliveryMethods?,
                                    packages:Map<SynchronizedItems.CartSeller, List<SynchronizedItems.Delivery.Package>>?,
                                    cartSummary: ShoppingCartSummary): CheckoutComponent {
        return application.component.checkoutComponentBuilder()
                .checkoutModule(CheckoutModule())
                .setCheckoutMethods(deliveryMethods)
                .setPackages(packages)
                .setCartSummary(cartSummary)
                .build().apply { checkoutComponent = this }
    }

    fun releaseCheckoutComponent() {
        checkoutComponent = null
    }

    data class UninitializedComponent(val msg: String) : Exception(msg)

}