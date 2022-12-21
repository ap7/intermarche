package com.intermarche.moninter.di

import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.ui.shared.views.product.filter.Mode

@Suppress("TooManyFunctions")
object DaggerComponentInjector {

    private var signUpComponent: SignUpComponent? = null
    private var signInComponent: SignInComponent? = null
    private var checkoutComponent: CheckoutComponent? = null
    private var filterComponent: FilterComponent? = null
    private lateinit var appComponent: AppComponent

    fun appComponent(): AppComponent = appComponent
    fun setAppComponent(appComponent: AppComponent) {
        this.appComponent = appComponent
    }

    fun signUpComponent(): SignUpComponent {
        return signUpComponent ?: appComponent.signUpComponentBuilder()
            .signUpModule(SignUpModule())
            .build().apply { signUpComponent = this }
    }

    fun releaseSignUpComponent() {
        signUpComponent = null
    }

    fun signInComponent(): SignInComponent {
        return signInComponent ?: appComponent.signInComponentBuilder()
            .signInModule(SignInModule())
            .build()
    }

    fun checkoutComponent(): CheckoutComponent {
        return checkoutComponent?.let { it }
            ?: throw UninitializedComponent(
                "Checkout component need to be initialized, use initializeCheckoutComponent()"
            )
    }

    fun initializeCheckoutComponent(
        deliveries: GetDeliveriesUseCase.Deliveries,
        cartSummary: ShoppingCartSummary,
        commercialGameIds: List<Int>
    ): CheckoutComponent {
        return appComponent.checkoutComponentBuilder()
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
            ?: throw UninitializedComponent(
                "Filter component need to be initialized, use initializeFilterComponent()"
            )
    }

    fun initializeFilterComponent(
        filtrableProductListUseCase: FiltrableProductListUseCase,
        mode: Mode
    ) {
        appComponent.filterComponentBuilder()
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
