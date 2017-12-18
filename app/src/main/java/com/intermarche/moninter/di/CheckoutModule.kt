package com.intermarche.moninter.di

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import dagger.Module
import dagger.Provides

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutViewModel(checkoutMethods: CheckoutMethods,
                                 localPreferences: LocalPreferences,
                                 shoppingCartSummary: ShoppingCartSummary): CheckoutViewModel {
        return CheckoutViewModel(checkoutMethods = checkoutMethods,
                                 shoppingCartSummary = shoppingCartSummary,
                                 localPreferences = localPreferences,
                                 shouldResetCheckoutFlow = true)
    }
}