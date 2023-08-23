package com.intermarche.moninter.domain.product.category

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.StoreStatusExceptionResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.SuccessResult
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import com.intermarche.moninter.domain.store.Data as StoreData

class GetUniversesUseCaseTest {

    private lateinit var categoryRepository: ProductCategoryRepository
    private lateinit var shopRepository: ShopRepository
    private lateinit var storesManager: UserStoresManager
    private val eCommerceStore = StoreData.store.copy(eCommerceServices = listOf(mock()))
    private val notECommerceStore = StoreData.store.copy(eCommerceServices = emptyList())
    private lateinit var useCase: GetUniversesUseCase

    @Before
    fun before() {
        categoryRepository = mock()
        shopRepository = mock()
        storesManager = mock()
        useCase =
            GetUniversesUseCase(categoryRepository, shopRepository, storesManager)
    }

    @Test
    fun should_observe_universes() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(shopRepository.getShopGalleries(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore,
                ),
            ),
        )
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
            .assertValueCount(1)
        then(categoryRepository).should(never()).refresh(any(), any())
    }

    @Test
    fun should_return_no_universes_when_no_store() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(shopRepository.getShopGalleries(any(), any())).willReturn(
            Single.error(
                StoreStatusException(UserShouldChoose),
            ),
        )
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertValue { it is StoreStatusExceptionResult }
        then(categoryRepository).should(never()).refresh(any(), any())
    }

    @Test
    fun should_refresh_catalog_when_no_universes() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(categoryRepository.refresh(any(), any())).willReturn(Completable.complete())
        given(shopRepository.getShopGalleries(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore,
                ),
            ),
        )
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf())
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
            .assertValueCount(1)
            .assertValue { (it as SuccessResult).productCategories.size == 1 }
        then(categoryRepository).should(once()).refresh(any(), any())
    }

    @Test
    fun should_return_empty_list_when_refresh_fails() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(categoryRepository.refresh(any(), any())).willReturn(Completable.error(Exception()))
        given(shopRepository.getShopGalleries(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore,
                ),
            ),
        )
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertNoErrors()
            .assertValueCount(1)
            .assertValue { (it as SuccessResult).productCategories == emptyList<ProductCategory>() }
        then(categoryRepository).should(once()).refresh(any(), any())
    }

    @Test
    fun should_refresh_categories_send_refresh_not_failed_and_homeshop_when_force_load() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(categoryRepository.refresh(any(), any())).willReturn(Completable.complete())
        given(shopRepository.getShopGalleries(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore,
                ),
            ),
        )

        // When
        val observer = useCase.execute(true).test()
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
            .assertValueCount(1)
            .check(0) {
                assertThat((it as SuccessResult).failedToLoad).isFalse()
            }
        then(categoryRepository).should(once()).refresh(any(), eq(true))
        then(shopRepository).should(once()).getShopGalleries(any(), eq(true))
    }

    @Test
    fun should_refresh_categories_send_refresh_failed_and_homeshop_when_force_load() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(categoryRepository.refresh(any(), any())).willReturn(Completable.error(Exception()))
        given(shopRepository.getShopGalleries(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore,
                ),
            ),
        )

        // When
        val observer = useCase.execute(true).test()
        observable.onNext(listOf(category))

        // Then
        observer.assertNoErrors()
            .assertValueCount(1)
            .check(0) {
                assert(it is SuccessResult && it.failedToLoad)
            }
        then(categoryRepository).should(once()).refresh(any(), eq(true))
        then(shopRepository).should(once()).getShopGalleries(any(), eq(true))
    }

    @Test
    fun should_observe_categories_throw_error_when_store_is_not_ecommerce() {
        // Given
        val observableUniverses = Single.just(listOf(category)).toObservable()
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    notECommerceStore,
                ),
            ),
        )
        given(categoryRepository.observeUniverses()).willReturn(observableUniverses)
        given(shopRepository.getHomeShops(any(), any())).willReturn(Single.just(mock()))
        // When
        val observer = useCase.execute().test()
        // Then
        observer.assertValueCount(1)
            .assertValue { it is NoEcommerceStoreResult }
    }

    @Test
    fun should_remove_promo_shop() {
        given(categoryRepository.observeUniverses()).willReturn(
            Observable.just(
                listOf(
                    category,
                    category.copy(
                        id = 1332,
                        shopId = PROMO_SHOP_ID,
                    ),
                ),
            ),
        )
        given(shopRepository.getShopGalleries(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore,
                ),
            ),
        )
        useCase.execute().test()
            .assertValue {
                it is SuccessResult && it.productCategories.none { it.shopId == PROMO_SHOP_ID }
            }
    }
}

private val category = ProductCategory(2, "name", "url", 2, false)
