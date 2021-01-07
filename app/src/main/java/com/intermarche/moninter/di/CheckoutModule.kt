package com.intermarche.moninter.di

import android.content.Context
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.data.order.PlaceOrderService
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.shopAnimations.GetOrderRecapAnimationsInteractor
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.*
import com.intermarche.moninter.ui.checkout.delivery.DeliveryAlertDialogViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.DeliveryServicesProvidersViewModelFactory
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel
import com.intermarche.moninter.ui.recap.RecapAddressViewModelFactory
import com.intermarche.moninter.ui.recap.RecapDeliveryViewModelFactory
import dagger.Module
import dagger.Provides

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutViewModel(deliveryMethods: DeliveryMethods?,
                                 packages: Map<SynchronizedItems.CartSeller, List<SynchronizedItems.Delivery.Package>>?,
                                 userProfile: UserProfile,
                                 couponRepository: CouponRepository,
                                 storeRepository: StoreRepository,
                                 upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
                                 shoppingCartSummary: ShoppingCartSummary,
                                 shoppingCart: ShoppingCart,
                                 placeOrderService: PlaceOrderService,
                                 orderRecapAnimationsInteractor: GetOrderRecapAnimationsInteractor,
                                 storesManager: UserStoresManager,
                                 androidResources: AndroidResources,
                                 usualProductsRepository: ProductSearchRepository,
                                 getDeliveriesUseCase: GetDeliveriesUseCase,
                                 userSession: UserSession,
                                 onlinePreferences: OnlinePreferences,
                                 adsFactory: AdsFactory,
                                 tagManager: TagManager): CheckoutViewModel {

        return CheckoutViewModel(checkoutMethods = deliveryMethods,
                                 packages = packages,
                                 couponRepository = couponRepository,
                                 upsertShippingAddressInteractor = upsertShippingAddressInteractor,
                                 storeRepository = storeRepository,
                                 shoppingCartSummary = shoppingCartSummary,
                                 shoppingCart = shoppingCart,
                                 placeOrderService = placeOrderService,
                                 orderAnimationsInteractor = orderRecapAnimationsInteractor,
                                 userProfile = userProfile,
                                 storesManager = storesManager,
                                 androidResources = androidResources,
                                 country = france,
                                 usualProductsRepository = usualProductsRepository,
                                 getDeliveriesUseCase = getDeliveriesUseCase,
                                 userSession = userSession,
                                 onlinePreferences = onlinePreferences,
                                 tagContext = tagManager.tagContext,
                                 adsFactory = adsFactory,
                                 tagManager = tagManager).apply {
            saveStartTime()
        }
    }

    @Provides
    @CheckoutScope
    fun provideShippingAddressViewModel(userAddressesRepository: UserAddressesRepository): CheckoutShippingAddressViewModel {
        return CheckoutShippingAddressViewModel(userAddressesRepository)
    }

    @Provides
    @CheckoutScope
    fun provideDeliveryAlertDialogViewModelFactory(resources: AndroidResources, context: Context) =
            DeliveryAlertDialogViewModelFactory(resources, context)

    @Provides
    @CheckoutScope
    fun provideDeliveryMethodsViewModelFactory(
            checkoutViewModel: CheckoutViewModel,
            tagManager: TagManager,
            tagContext: TagContext) = DeliveryMethodsViewModelFactory(
                checkoutViewModel = checkoutViewModel,
                tagManager = tagManager,
                tagContext = tagContext)

    @Provides
    @CheckoutScope
    fun provideDeliveryServicesProvidersViewModelFactory(
            checkoutViewModel: CheckoutViewModel)
        = DeliveryServicesProvidersViewModelFactory(
            checkoutViewModel = checkoutViewModel)

    @Provides
    @CheckoutScope
    fun provideRecapDeliveryFactory(checkoutViewModel: CheckoutViewModel): RecapDeliveryViewModelFactory {
        return RecapDeliveryViewModelFactory(checkoutViewModel)
    }

    @Provides
    @CheckoutScope
    fun provideRecapAddressFactory(checkoutViewModel: CheckoutViewModel, userAddressesRepository: UserAddressesRepository): RecapAddressViewModelFactory {
        return RecapAddressViewModelFactory(checkoutViewModel, userAddressesRepository)
    }
}
