package com.intermarche.moninter.di

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.CheckoutViewModel.CheckoutFormModel
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import dagger.Module
import dagger.Provides

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutViewModel(deliveryMethods: DeliveryMethods,
                                 userProfile: UserProfile,
                                 checkoutRepository: CheckoutRepository,
                                 shoppingCartSummary: ShoppingCartSummary,
                                 shoppingCart: ShoppingCart,
                                 productCategoryRepository: ProductCategoryRepository,
                                 countries: List<Account.Country>,
                                 androidResources: AndroidResources): CheckoutViewModel {
        val form = CheckoutFormModel(driveStore = userProfile.getDriveStore()!!,
                                     orderPhoneNumber = userProfile.getAccount()!!.cellPhone,
                                     country = countries.france)
        return CheckoutViewModel(checkoutMethods = deliveryMethods,
                                 shoppingCartSummary = shoppingCartSummary,
                                 shoppingCart = shoppingCart,
                                 checkoutRepository = checkoutRepository,
                                 productCategoryRepository = productCategoryRepository,
                                 userProfile = userProfile,
                                 form = form,
                                 shouldResetCheckoutFlow = true,
                                 androidResources = androidResources)
    }
}