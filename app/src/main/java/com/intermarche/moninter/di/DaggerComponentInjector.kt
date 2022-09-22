package com.intermarche.moninter.di

import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.ui.shared.views.product.filter.Mode

class DaggerComponentInjector(private val application: MonInterApplication) {

    private var signUpComponent: SignUpComponent? = null
    private var signInComponent: SignInComponent? = null
    private var checkoutComponent: CheckoutComponent? = null
    private var filterComponent: FilterComponent? = null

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

    fun initializeCheckoutComponent(
        deliveries: GetDeliveriesUseCase.Deliveries,
        cartSummary: ShoppingCartSummary,
        commercialGameIds: List<Int>
    ): CheckoutComponent {
        return application.component.checkoutComponentBuilder()
            .checkoutModule(CheckoutModule())
            .setDeliveries(deliveries)
            .setCartSummary(cartSummary)
            .setCommercialGameIds(commercialGameIds)
            .build().apply { checkoutComponent = this }
    }

    fun releaseCheckoutComponent() {
        checkoutComponent = null
    }

    fun filterComponent(): FilterComponent {
        return filterComponent
            ?: throw UninitializedComponent("Filter component need to be initialized, use initializeFilterComponent()")
    }

    fun initializeFilterComponent(
        filtrableProductListUseCase: FiltrableProductListUseCase,
        mode: Mode
    ) {
        application.component.filterComponentBuilder()
            .bindFiltrableProductListUseCase(filtrableProductListUseCase).bindMode(mode).build()
            .also {
                filterComponent = it
            }
    }

    fun releaseFilterComponent() {
        filterComponent = null
    }

    data class UninitializedComponent(val msg: String) : Exception(msg)
}
