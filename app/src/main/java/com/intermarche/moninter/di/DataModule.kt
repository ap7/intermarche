package com.intermarche.moninter.di

import android.app.Application
import android.arch.persistence.room.Room
import com.google.gson.Gson
import com.intermarche.moninter.data.DataProductCategoryRepository
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.cart.ReactivePersistedShoppingCartEventRepository
import com.intermarche.moninter.data.local.config.LocalConfigRepository
import com.intermarche.moninter.data.local.product.ProductLocalSharedPreferences
import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.local.sqlite.Transaction
import com.intermarche.moninter.data.local.sqlite.provideSQLiteMigrations
import com.intermarche.moninter.data.local.sqlite.toRoomMigration
import com.intermarche.moninter.data.local.store.user.SharedPrefUserLocalStoreRepository
import com.intermarche.moninter.data.network.discount.DiscountCodeApi
import com.intermarche.moninter.data.network.discount.NetworkDiscountCodeRepository
import com.intermarche.moninter.data.network.order.NetworkOrdersPlacedRepository
import com.intermarche.moninter.data.network.order.OrdersPlacedApi
import com.intermarche.moninter.data.network.product.category.NetworkProductCategoryRepository
import com.intermarche.moninter.data.network.product.category.ProductCategoryApi
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository
import com.intermarche.moninter.data.network.product.search.NetworkProductSearchRepository
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.shops.NetworkShopRepository
import com.intermarche.moninter.data.network.store.NetworkStoreRepository
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.prospectus.NetworkProspectusRepository
import com.intermarche.moninter.data.network.store.prospectus.ProspectusApi
import com.intermarche.moninter.data.network.versioning.AppVersioningApi
import com.intermarche.moninter.data.network.versioning.NetworkAppVersioningRepository
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DataModule {

    @Provides
    @Singleton
    fun provideDatabase(application: Application): MonInterDatabase {
        return Room.databaseBuilder(application, MonInterDatabase::class.java, "MonInterDatabase")
                .addMigrations(*provideSQLiteMigrations().map { it.toRoomMigration() }.toTypedArray())
                .build()
    }

    @Provides
    fun provideConfigRepository(db: MonInterDatabase): LocalConfigRepository {
        return LocalConfigRepository(db.configDao())
    }

    @Provides
    fun provideLocalProductCategoryRepository(db: MonInterDatabase, configRepository: LocalConfigRepository): LocalProductCategoryRepository {
        return LocalProductCategoryRepository(Transaction(db), db.productCategoryDao(), configRepository)
    }

    @Provides
    fun provideNetworkProductCategoryRepository(categoryApi: ProductCategoryApi): NetworkProductCategoryRepository {
        return NetworkProductCategoryRepository(categoryApi)
    }

    @Provides
    @Singleton
    fun provideProductCategoryRepository(networkProductCategoryRepository: NetworkProductCategoryRepository, localProductCategoryRepository: LocalProductCategoryRepository): ProductCategoryRepository {
        return DataProductCategoryRepository(networkProductCategoryRepository, localProductCategoryRepository)
    }

    @Provides
    @Singleton
    fun provideShoppingCartEventRepository(db: MonInterDatabase): ShoppingCartEventRepository {
        return ReactivePersistedShoppingCartEventRepository(db.shoppingCartEventDao())
    }

    @Provides
    @Singleton
    fun provideNetworkAppVersionRepository(api: AppVersioningApi): AppVersioningRepository {
        return NetworkAppVersioningRepository(api)
    }

    @Provides
    @Singleton
    fun provideNetworkProspectusRepository(api: ProspectusApi): ProspectusRepository {
        return NetworkProspectusRepository(api)
    }

    @Provides
    @Singleton
    fun provideStoreLocatorRepository(api: StoreApi): StoreRepository {
        return NetworkStoreRepository(api)
    }

    @Provides
    @Singleton
    fun provideOrdersPlacedRepository(api: OrdersPlacedApi): OrdersPlacedRepository {
        return NetworkOrdersPlacedRepository(api)
    }

    @Provides
    fun provideProductRepository(productSearchApi: ProductSearchApi): ProductSearchRepository {
        return NetworkProductSearchRepository(productSearchApi)
    }

    @Provides
    @Singleton
    fun provideProductDetailsRepository(productSearchApi: ProductSearchApi): ProductDetailsRepository {
        return NetworkProductDetailsRepository(productSearchApi)
    }

    @Provides
    fun provideShopRepository(productApi: ProductSearchApi): ShopRepository {
        return NetworkShopRepository(productApi)
    }

    @Provides
    fun provideProductLocalPreferences(application: Application): ProductLocalPreferences {
        return ProductLocalSharedPreferences(application)
    }


    @Provides
    fun provideDiscountCodeRepository(discountCodeApi: DiscountCodeApi): DiscountCodeRepository {
        return NetworkDiscountCodeRepository(discountCodeApi)
    }

    @Provides
    @Singleton
    fun provideUserLocalStoreRepository(application: Application, gson: Gson): UserLocalStoreRepository {
        return SharedPrefUserLocalStoreRepository(application, gson)
    }

}
