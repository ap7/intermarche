package com.intermarche.moninter.di

import android.content.Context
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.CheckoutViewModel.CheckoutFormModel
import com.intermarche.moninter.ui.checkout.DeliveryAlertDialogViewModelFactory
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel
import dagger.Module
import dagger.Provides

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutViewModel(deliveryMethods: DeliveryMethods,
                                 userProfile: UserProfile,
                                 checkoutRepository: CheckoutRepository,
                                 couponRepository: CouponRepository,
                                 storeRepository: StoreRepository,
                                 upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
                                 shoppingCartSummary: ShoppingCartSummary,
                                 shoppingCart: ShoppingCart,
                                 storesManager: UserStoresManager,
                                 countries: List<Account.Country>,
                                 androidResources: AndroidResources): CheckoutViewModel {
        val form = CheckoutFormModel(orderPhoneNumber = userProfile.getAccount()!!.cellPhone,
                                     country = countries.france)
        return CheckoutViewModel(checkoutMethods = deliveryMethods,
                                 checkoutRepository = checkoutRepository,
                                 couponRepository = couponRepository,
                                 storeRepository = storeRepository,
                                 upsertShippingAddressInteractor = upsertShippingAddressInteractor,
                                 shoppingCartSummary = shoppingCartSummary,
                                 shoppingCart = shoppingCart,
                                 userProfile = userProfile,
                                 form = form,
                                 storesManager = storesManager,
                                 shouldResetCheckoutFlow = true,
                                 androidResources = androidResources)
    }

    @Provides
    @CheckoutScope
    fun provideShippingAddressViewModel(userAddressesRepository: UserAddressesRepository) : CheckoutShippingAddressViewModel {
        return CheckoutShippingAddressViewModel(userAddressesRepository)
    }

    @Provides
    @CheckoutScope
    fun provideDeliveryAlertDialogViewModelFactory(resources: AndroidResources, context: Context) =
            DeliveryAlertDialogViewModelFactory(resources, context)
}
