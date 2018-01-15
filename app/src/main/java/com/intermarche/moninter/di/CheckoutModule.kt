package com.intermarche.moninter.di

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.CheckoutViewModel.CheckoutFormModel
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import dagger.Module
import dagger.Provides

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutViewModel(checkoutMethods: CheckoutMethods,
                                 userProfile: UserProfile,
                                 shoppingCartSummary: ShoppingCartSummary,
                                 countries: List<Account.Country>,
                                 stringResource: StringResource): CheckoutViewModel {
        return CheckoutViewModel(checkoutMethods = checkoutMethods,
                                 shoppingCartSummary = shoppingCartSummary,
                                 userProfile = userProfile,
                                 form = CheckoutFormModel(country = countries.france),
                                 shouldResetCheckoutFlow = true,
                                 stringResource = stringResource)
    }
}