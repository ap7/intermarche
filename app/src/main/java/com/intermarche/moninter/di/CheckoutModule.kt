package com.intermarche.moninter.di

import android.content.Context
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.data.checkout.CheckoutInfosLocalRepository
import com.intermarche.moninter.data.order.PlaceOrderService
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.*
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.shopAnimations.GetOrderRecapAnimationsInteractor
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.*
import com.intermarche.moninter.ui.checkout.delivery.DeliveryAlertDialogViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsMainViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.DeliveryServicesProvidersViewModelFactory
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerMainViewModelFactory
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel
import com.intermarche.moninter.ui.recap.RecapAddressViewModelFactory
import com.intermarche.moninter.ui.recap.RecapDeliveryViewModelFactory
import dagger.Module
import dagger.Provides

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutViewModel(
            checkoutInfosRepository: CheckoutInfosRepository,
            deliveryMethods: DeliveryMethods?,
            packages:Map<SynchronizedItems.CartSeller, List<SynchronizedItems.Delivery.Package>>?,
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
        return CheckoutViewModel(checkoutInfosRepository = checkoutInfosRepository,
                                 checkoutMethods = deliveryMethods,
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
    fun provideDeliveryMethodsMainViewModelFactory(
            chooseDeliveryUseCase: ChooseDeliveryUseCase,
            removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
            totalCommandUseCase: TotalCommandUseCase,
            getDeliveriesUseCase: GetDeliveriesUseCase,
            tagManager: TagManager,
            tagContext: TagContext) = DeliveryMethodsMainViewModelFactory(
                chooseDeliveryUseCase = chooseDeliveryUseCase,
                removeItemsForDeliveryUseCase = removeItemsForDeliveryUseCase,
                totalCommandUseCase = totalCommandUseCase,
                getDeliveriesUseCase = getDeliveriesUseCase,
                tagManager = tagManager,
                tagContext = tagContext)

    @Provides
    @CheckoutScope
    fun provideDeliveryServicesProvidersViewModelFactory(
            chooseDeliveryUseCase: ChooseDeliveryUseCase,
            totalCommandUseCase: TotalCommandUseCase)
        = DeliveryServicesProvidersViewModelFactory(
            chooseDeliveryUseCase = chooseDeliveryUseCase,
            totalCommandUseCase = totalCommandUseCase)

    @Provides
    @CheckoutScope
    fun providePackagesSellerMainViewModelFactory(
            chooseDeliveryUseCase: ChooseDeliveryUseCase,
            totalCommandUseCase: TotalCommandUseCase)
            = PackagesSellerMainViewModelFactory(
            chooseDeliveryUseCase = chooseDeliveryUseCase,
            totalCommandUseCase = totalCommandUseCase)

    @Provides
    @CheckoutScope
    fun provideRecapDeliveryFactory(
            chooseDeliveryUseCase: ChooseDeliveryUseCase,
            totalCommandUseCase: TotalCommandUseCase): RecapDeliveryViewModelFactory {
        return RecapDeliveryViewModelFactory(
                chooseDeliveryUseCase = chooseDeliveryUseCase,
                totalCommandUseCase = totalCommandUseCase)
    }

    @Provides
    @CheckoutScope
    fun provideRecapAddressFactory(
            totalCommandUseCase: TotalCommandUseCase,
            checkoutViewModel: CheckoutViewModel,
            userAddressesRepository: UserAddressesRepository): RecapAddressViewModelFactory {
        return RecapAddressViewModelFactory(
                totalCommandUseCase,
                checkoutViewModel, userAddressesRepository)
    }

    @Provides
    @CheckoutScope
    fun provideCheckoutInfosRepository(
            deliveryMethods: DeliveryMethods?,
            packages:Map<SynchronizedItems.CartSeller, List<SynchronizedItems.Delivery.Package>>?
    ): CheckoutInfosRepository {
        return CheckoutInfosLocalRepository(GetDeliveriesUseCase.Deliveries(
                itmDeliveryMethods =  deliveryMethods,
                mkpDeliveryMethods = packages))
    }

    @Provides
    @CheckoutScope
    fun provideChooseDeliveryUseCase(
            checkoutInfosRepository: CheckoutInfosRepository,
            shoppingCart: ShoppingCart) = ChooseDeliveryUseCase(
            checkoutInfosRepository = checkoutInfosRepository,
            shoppingCart = shoppingCart)


    @Provides
    @CheckoutScope
    fun provideRemoveItemsForDeliveryUseCase(
            checkoutInfosRepository: CheckoutInfosRepository,
            shoppingCart: ShoppingCart) = RemoveItemsForDeliveryUseCase(
            checkoutInfosRepository = checkoutInfosRepository,
            shoppingCart = shoppingCart)


    @Provides
    @CheckoutScope
    fun provideTotalCommandUseCase(
            checkoutInfosRepository: CheckoutInfosRepository,
            shoppingCart: ShoppingCart) = TotalCommandUseCase(
                checkoutInfosRepository = checkoutInfosRepository,
                shoppingCart = shoppingCart)
}
