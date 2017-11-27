package com.intermarche.moninter.di

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import dagger.Module
import dagger.Provides
import java.util.Locale

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutViewModel(checkoutMethods: CheckoutMethods,
                                 locale: Locale,
                                 shoppingCart: ShoppingCart): CheckoutViewModel {
        return CheckoutViewModel(checkoutMethods = checkoutMethods,
                                 shoppingCart = shoppingCart,
                                 locale = locale,
                                 shouldResetCheckoutFlow = true)
    }
}