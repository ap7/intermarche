package com.intermarche.moninter.di

import com.google.gson.Gson
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.checkout.CheckoutInfosLocalRepository
import com.intermarche.moninter.data.network.checkout.CheckoutTunnelApi
import com.intermarche.moninter.data.network.checkout.OrderRepositoryImpl
import com.intermarche.moninter.data.network.checkout.OrderValidationRepositoryImpl
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.bagmanagement.OwnBagsChoiceUseCase
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.checkout.GetCheckoutStockChangedUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.GetOrderValidationUseCase
import com.intermarche.moninter.domain.checkout.InvalidateCacheAfterOrderUseCase
import com.intermarche.moninter.domain.checkout.OrderRecapUseCase
import com.intermarche.moninter.domain.checkout.OrderRepository
import com.intermarche.moninter.domain.checkout.OrderValidationRepository
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.checkout.PaymentUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.RemoveItemsForDeliveryUseCase
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.CheckoutFlowViewModelFactory
import com.intermarche.moninter.ui.checkout.alcoholwarning.CheckoutAlcoholWarningViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsMainViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.DeliveryServicesProvidersViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.DeliverySlotsShippingViewModelFactory
import com.intermarche.moninter.ui.checkout.orderrecap.OrderRecapViewModelFactory
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerMainViewModelFactory
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModelFactory
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModelFactory
import com.intermarche.moninter.ui.checkout.recap.RecapAddressViewModelFactory
import com.intermarche.moninter.ui.checkout.recap.RecapDeliveryViewModelFactory
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressViewModelFactory
import dagger.Module
import dagger.Provides

@Module
class CheckoutModule {

    @CheckoutScope
    @Provides
    fun provideCheckoutFlowViewModelFactory(
        shoppingCart: ShoppingCart,
        userProfile: UserProfile
    ): CheckoutFlowViewModelFactory {
        // TODO: 20211216 - start timer when entering tunnel.
        return CheckoutFlowViewModelFactory(shoppingCart, userProfile)
    }

    @Provides
    @CheckoutScope
    fun provideCheckoutAlcoholWarningViewModelFactory(
        totalCommandUseCase: TotalCommandUseCase,
        tagManager: TagManager
    ) = CheckoutAlcoholWarningViewModelFactory(totalCommandUseCase, tagManager)

    @Provides
    @CheckoutScope
    fun provideDeliveryMethodsMainViewModelFactory(
        chooseDeliveryUseCase: ChooseDeliveryUseCase,
        removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
        totalCommandUseCase: TotalCommandUseCase,
        getDeliveriesUseCase: GetDeliveriesUseCase,
        freeShippingConditionUseCase: FreeShippingConditionUseCase,
        tagManager: TagManager,
        ownBagsUseCase: OwnBagsChoiceUseCase,
        tagContext: TagContext
    ) = DeliveryMethodsMainViewModelFactory(
        chooseDeliveryUseCase = chooseDeliveryUseCase,
        removeItemsForDeliveryUseCase = removeItemsForDeliveryUseCase,
        totalCommandUseCase = totalCommandUseCase,
        getDeliveriesUseCase = getDeliveriesUseCase,
        freeShippingConditionUseCase = freeShippingConditionUseCase,
        ownBagsUseCase = ownBagsUseCase,
        tagManager = tagManager,
        tagContext = tagContext
    )

    @Provides
    @CheckoutScope
    fun provideSelectShippingAddressesViewModelFactory(
        checkoutAddressesUseCase: CheckoutAddressesUseCase,
        upsertShippingAddressInteractor: UpsertShippingAddressInteractor
    ): SelectShippingAddressViewModelFactory {
        return SelectShippingAddressViewModelFactory(
            checkoutAddressesUseCase,
            upsertShippingAddressInteractor
        )
    }

    @Provides
    @CheckoutScope
    fun provideDeliveryServicesProvidersViewModelFactory(
        chooseDeliveryUseCase: ChooseDeliveryUseCase,
        totalCommandUseCase: TotalCommandUseCase,
        tagManager: TagManager
    ) = DeliveryServicesProvidersViewModelFactory(
        chooseDeliveryUseCase = chooseDeliveryUseCase,
        totalCommandUseCase = totalCommandUseCase,
        tagManager = tagManager
    )

    @Provides
    @CheckoutScope
    fun providePackagesSellerMainViewModelFactory(
        chooseDeliveryUseCase: ChooseDeliveryUseCase,
        totalCommandUseCase: TotalCommandUseCase,
        tagManager: TagManager
    ) = PackagesSellerMainViewModelFactory(
        chooseDeliveryUseCase = chooseDeliveryUseCase,
        totalCommandUseCase = totalCommandUseCase,
        tagManager = tagManager
    )

    @Provides
    @CheckoutScope
    fun provideRecapDeliveryFactory(
        chooseDeliveryUseCase: ChooseDeliveryUseCase,
        totalCommandUseCase: TotalCommandUseCase
    ): RecapDeliveryViewModelFactory {
        return RecapDeliveryViewModelFactory(
            chooseDeliveryUseCase = chooseDeliveryUseCase,
            totalCommandUseCase = totalCommandUseCase
        )
    }

    @Provides
    @CheckoutScope
    fun provideRecapAddressFactory(
        totalCommandUseCase: TotalCommandUseCase,
        checkoutAddressesUseCase: CheckoutAddressesUseCase,
        recapUseCase: RecapUseCase,
        tagManager: TagManager
    ) = RecapAddressViewModelFactory(
        totalCommandUseCase, checkoutAddressesUseCase, recapUseCase, tagManager
    )

    @Provides
    @CheckoutScope
    fun providePaymentUseCase(
        userStoresManager: UserStoresManager,
        checkoutInfosRepository: CheckoutInfosRepository,
        orderRepository: OrderRepository,
        shoppingCartRepository: ShoppingCartRepository,
        @OrderErrorQualifier orderErrorMapper: ErrorMapper,
        onlinePreferences: OnlinePreferences
    ): PaymentUseCase {
        return PaymentUseCase(
            userStoresManager,
            checkoutInfosRepository,
            orderRepository,
            orderErrorMapper,
            shoppingCartRepository,
            onlinePreferences
        )
    }

    @Provides
    @CheckoutScope
    fun provideOrderRepository(
        checkoutTunnelApi: CheckoutTunnelApi,
        gson: Gson,
        countries: List<Country>
    ): OrderRepository {
        return OrderRepositoryImpl(checkoutTunnelApi, gson, countries)
    }

    @Provides
    @CheckoutScope
    fun provideOrderValidationRepository(
        checkoutTunnelApi: CheckoutTunnelApi,
        countries: List<Country>
    ): OrderValidationRepository {
        return OrderValidationRepositoryImpl(checkoutTunnelApi, countries)
    }

    @Provides
    @CheckoutScope
    fun providePaymentViewModelFactory(
        userProfile: UserProfile,
        itmReductionsUseCase: UseItmReductionsUseCase,
        paymentMethodUseCase: PaymentMethodUseCase,
        totalCommandUseCase: TotalCommandUseCase,
        checkoutAddressesUseCase: CheckoutAddressesUseCase,
        paymentUseCase: PaymentUseCase,
        getOrderValidationUseCase: GetOrderValidationUseCase,
        getCheckoutStockChangedUseCase: GetCheckoutStockChangedUseCase,
        chooseDeliveryUseCase: ChooseDeliveryUseCase,
        shoppingCartSummary: ShoppingCartSummary,
        recapUseCase: RecapUseCase,
        orderRecapUseCase: OrderRecapUseCase,
        resources: AndroidResources,
        shoppingCart: ShoppingCart,
        incidentsUseCase: IncidentsUseCase
    ) = PaymentViewModelFactory(
        userProfile,
        itmReductionsUseCase,
        paymentMethodUseCase,
        totalCommandUseCase,
        checkoutAddressesUseCase,
        paymentUseCase,
        getOrderValidationUseCase,
        getCheckoutStockChangedUseCase,
        chooseDeliveryUseCase,
        shoppingCartSummary,
        recapUseCase,
        orderRecapUseCase,
        resources,
        shoppingCart,
        incidentsUseCase
    )

    @Provides
    @CheckoutScope
    fun providePaymentValidationViewModelFactory(
        getOrderValidationUseCase: GetOrderValidationUseCase
    ): PaymentValidationViewModelFactory {
        return PaymentValidationViewModelFactory(getOrderValidationUseCase)
    }

    @Provides
    @CheckoutScope
    fun provideOrderRecapViewModelFactory(
        invalidateCacheAfterOrderUseCase: InvalidateCacheAfterOrderUseCase,
        luckyCartUseCase: LuckyCartUseCase,
        orderRecapUseCase: OrderRecapUseCase,
        shoppingCartSummary: ShoppingCartSummary,
        shoppingCart: ShoppingCart,
        userStoresManager: UserStoresManager,
        orderTotalCommandUseCase: TotalCommandUseCase,
        chooseDeliveryUseCase: ChooseDeliveryUseCase,
        paymentMethodUseCase: PaymentMethodUseCase,
        itmReductionsUseCase: UseItmReductionsUseCase,
        recapUseCase: RecapUseCase,
        addressesUseCase: CheckoutAddressesUseCase,
        userProfile: UserProfile,
        recommendationUseCase: RecommendationUseCase
    ) = OrderRecapViewModelFactory(
        invalidateCacheAfterOrderUseCase,
        luckyCartUseCase,
        orderRecapUseCase,
        shoppingCartSummary,
        shoppingCart,
        userStoresManager,
        orderTotalCommandUseCase,
        chooseDeliveryUseCase,
        paymentMethodUseCase,
        itmReductionsUseCase,
        recapUseCase,
        addressesUseCase,
        userProfile,
        recommendationUseCase
    )

    @Provides
    @CheckoutScope
    fun provideCheckoutInfosRepository(
        deliveries: Deliveries,
        shoppingCartSummary: ShoppingCartSummary,
        commercialGameIds: List<Int>
    ): CheckoutInfosRepository {
        return CheckoutInfosLocalRepository(deliveries, shoppingCartSummary = shoppingCartSummary, commercialGameIds)
    }

    @Provides
    @CheckoutScope
    fun provideOrderRecapUseCase(checkoutInfosRepository: CheckoutInfosRepository): OrderRecapUseCase =
        OrderRecapUseCase(checkoutInfosRepository)

    @Provides
    @CheckoutScope
    fun provideCheckoutAddressesUseCase(
        checkoutInfosRepository: CheckoutInfosRepository,
        userAddressesRepository: UserAddressesRepository,
        userLocalStoreRepository: UserLocalStoreRepository
    ) = CheckoutAddressesUseCase(
        checkoutInfosRepository, userAddressesRepository, userLocalStoreRepository
    )

    @Provides
    @CheckoutScope
    fun providePaymentMethodUseCase(checkoutInfosRepository: CheckoutInfosRepository) =
        PaymentMethodUseCase(checkoutInfosRepository)

    @Provides
    @CheckoutScope
    fun provideUseItmReductionsUseCase(
        checkoutInfosRepository: CheckoutInfosRepository,
        couponRepository: CouponRepository,
        discountCodeRepository: DiscountCodeRepository,
        loyaltyRepository: LoyaltyRepository,
        userProfile: UserProfile,
        shoppingCart: ShoppingCart
    ) = UseItmReductionsUseCase(
        checkoutInfosRepository, couponRepository,
        discountCodeRepository, loyaltyRepository, userProfile, shoppingCart
    )

    @Provides
    @CheckoutScope
    fun provideChooseDeliveryUseCase(
        checkoutInfosRepository: CheckoutInfosRepository,
        shoppingCart: ShoppingCart,
        localPreferences: LocalPreferences
    ) = ChooseDeliveryUseCase(
        checkoutInfosRepository = checkoutInfosRepository,
        shoppingCart = shoppingCart,
        localPreferences = localPreferences
    )

    @Provides
    @CheckoutScope
    fun provideRemoveItemsForDeliveryUseCase(
        checkoutInfosRepository: CheckoutInfosRepository,
        shoppingCart: ShoppingCart
    ) = RemoveItemsForDeliveryUseCase(
        checkoutInfosRepository = checkoutInfosRepository,
        shoppingCart = shoppingCart
    )

    @Provides
    @CheckoutScope
    fun provideTotalCommandUseCase(
        checkoutInfosRepository: CheckoutInfosRepository,
        shoppingCart: ShoppingCart
    ) = TotalCommandUseCase(
        checkoutInfosRepository = checkoutInfosRepository,
        shoppingCart = shoppingCart
    )

    @Provides
    @CheckoutScope
    fun provideRecapUseCase(
        checkoutInfosRepository: CheckoutInfosRepository,
        userProfile: UserProfile
    ) = RecapUseCase(checkoutInfosRepository, userProfile)

    @Provides
    @CheckoutScope
    fun provideGetOrderValidationUseCase(
        orderValidationRepository: OrderValidationRepository,
        onlinePreferences: OnlinePreferences,
        shoppingCartRepository: ShoppingCartRepository,
        checkoutInfosRepository: CheckoutInfosRepository,
        @ValidationErrorQualifier errorMapper: ErrorMapper
    ): GetOrderValidationUseCase = GetOrderValidationUseCase(
        orderValidationRepository,
        onlinePreferences,
        shoppingCartRepository,
        checkoutInfosRepository,
        errorMapper
    )

    @Provides
    @CheckoutScope
    fun provideGetCheckoutStockChangedUseCase(
        shoppingCart: ShoppingCart
    ): GetCheckoutStockChangedUseCase {
        return GetCheckoutStockChangedUseCase(shoppingCart)
    }

    @Provides
    @CheckoutScope
    fun provideOwnBagChoiceUseCase(
        checkoutInfosRepository: CheckoutInfosRepository,
        localPreferences: LocalPreferences
    ): OwnBagsChoiceUseCase {
        return OwnBagsChoiceUseCase(checkoutInfosRepository, localPreferences)
    }

    @Provides
    @CheckoutScope
    fun provideDeliverySlotsShippingViewModelFactory(
        checkoutAddressesUseCase: CheckoutAddressesUseCase,
        editShippingAddressesUseCase: EditShippingAddressUseCase,
        tagManager: TagManager
    ) = DeliverySlotsShippingViewModelFactory(
        checkoutAddressesUseCase = checkoutAddressesUseCase,
        editShippingAddressesUseCase = editShippingAddressesUseCase,
        tagManager = tagManager
    )
}
