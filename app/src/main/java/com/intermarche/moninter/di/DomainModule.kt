package com.intermarche.moninter.di

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.ItmConnectService
import com.intermarche.moninter.domain.account.SubmitSmsOptinAndPhoneInteractor
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.domain.account.UpdateProfileInteractor
import com.intermarche.moninter.domain.account.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.coupon.ComputeAvailableCouponsAmountInteractor
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.shop.GetHomeShopsUseCase
import com.intermarche.moninter.domain.store.shop.GetProductsByCategoryUseCase
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.utils.DefaultNow
import com.intermarche.moninter.domain.utils.Now
import dagger.Module
import dagger.Provides
import javax.inject.Singleton


@Module
class DomainModule {

    @Provides
    fun provideNow(): Now = DefaultNow()


    /* ********************** */
    /*         Loyalty        */
    /* ********************** */

    @Provides
    fun provideVerifyLoyaltyCardUseCase(repository: LoyaltyRepository,
                                        now: Now): VerifyLoyaltyCardUseCase {
        return VerifyLoyaltyCardUseCase(repository, now)
    }

    /* *********************************************
     * Store
     * *********************************************/

    @Provides
    @Singleton
    fun provideSaveUserDriveStoreInteractor(userProfile: UserProfile, accountService: AccountService, appLifecycleSyncer: AppLifecycleSyncer)
            : SaveUserDriveStoreInteractor {
        return SaveUserDriveStoreInteractor(userProfile, accountService, appLifecycleSyncer)
    }

    @Provides
    @Singleton
    fun provideSaveLoyaltyDriveStoreInteractor(userProfile: UserProfile)
            : SaveUserLoyaltyStoreInteractor {
        return SaveUserLoyaltyStoreInteractor(userProfile)
    }

    @Provides
    @Singleton
    fun provideUpdateProfileInteractor(accountService: AccountService, userProfile: UserProfile): UpdateProfileInteractor {
        return UpdateProfileInteractor(accountService, userProfile)
    }

    @Provides
    @Singleton
    fun provideStoreNextTimeSlotInteractor(userProfile: UserProfile, storeRepository: StoreRepository): StoreNextTimeSlotInteractor {
        return StoreNextTimeSlotInteractor(userProfile, storeRepository)
    }

    /* *********************************************
     * Account
     * *********************************************/

    @Provides
    @Singleton
    fun provideSyncAccountInteractor(itmConnectService: ItmConnectService): SyncAccountInteractor {
        return SyncAccountInteractor(itmConnectService)
    }

    @Provides
    @Singleton
    fun provideSubmitSmsInteractor(accountService: AccountService, onlinePreferences: OnlinePreferences): SubmitSmsOptinAndPhoneInteractor {
        return SubmitSmsOptinAndPhoneInteractor(onlinePreferences, accountService)
    }

    @Provides
    @Singleton
    fun provideUpdateUserBillingAddressInteractor(onlinePreferences: OnlinePreferences, accountService: AccountService): UpdateUserBillingAddressInteractor {
        return UpdateUserBillingAddressInteractor(onlinePreferences, accountService)
    }

    @Provides
    @Singleton
    fun provideUpsertShippingAddressInteractor(userAddressesRepository: UserAddressesRepository, onlinePreferences: OnlinePreferences): UpsertShippingAddressInteractor {
        return UpsertShippingAddressInteractor(userAddressesRepository, onlinePreferences)
    }

    @Provides
    fun provideUpdateOptInsUseCase(accountService: AccountService,
                                   onlinePreferences: OnlinePreferences): UpdateOptInsUseCase {
        return UpdateOptInsUseCase(accountService, onlinePreferences)
    }

    @Provides
    fun provideGetHomeShopsUseCase(shopRepository: ShopRepository, localPreferences: LocalPreferences): GetHomeShopsUseCase {
        return GetHomeShopsUseCase(shopRepository, localPreferences)
    }

    @Provides
    fun provideGetShopUseCase(shopRepository: ShopRepository, localPreferences: LocalPreferences): GetShopUseCase {
        return GetShopUseCase(shopRepository, localPreferences)
    }

    @Provides
    fun provideGetProductsByCategoryUseCase(shopRepository: ShopRepository, localPreferences: LocalPreferences): GetProductsByCategoryUseCase {
        return GetProductsByCategoryUseCase(shopRepository, localPreferences)
    }

    @Provides
    fun provideGetUniversesUseCase(categoryRepository: ProductCategoryRepository,
                                   shopRepository: ShopRepository,
                                   localPreferences: LocalPreferences): GetUniversesUseCase {
        return GetUniversesUseCase(categoryRepository, shopRepository, localPreferences)
    }

    @Provides
    @Singleton
    fun provideComputeAvailableCouponsAmountInteractor(userProfile: UserProfile): ComputeAvailableCouponsAmountInteractor {
        return ComputeAvailableCouponsAmountInteractor(userProfile)
    }

    @Provides
    @Singleton
    fun provideGetProductDetailsInteractor(productDetailsRepository: ProductDetailsRepository, userProfile: UserProfile): GetProductDetailsInteractor {
        return GetProductDetailsInteractor(productDetailsRepository, userProfile)
    }
}