package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.any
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
        useCase = GetUniversesUseCase(categoryRepository, shopRepository, storesManager)
    }

    @Test
    fun should_observe_universes() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(shopRepository.getHomeShops(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(eCommerceStore)))
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
        then(categoryRepository).should(never()).refresh(any())
    }

    @Test
    fun should_return_no_universes_when_no_store() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(shopRepository.getHomeShops(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertError { it is StoreStatusException }
        then(categoryRepository).should(never()).refresh(any())
    }

    @Test
    fun should_refresh_catalog_when_no_universes() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(categoryRepository.refresh(any())).willReturn(Completable.complete())
        given(shopRepository.getHomeShops(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(eCommerceStore)))
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf())
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue { it.second.size == 1 }
        then(categoryRepository).should(once()).refresh(any())
    }

    @Test
    fun should_return_empty_list_when_refresh_fails() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(categoryRepository.observeUniverses()).willReturn(observable)
        given(categoryRepository.refresh(any())).willReturn(Completable.error(Exception()))
        given(shopRepository.getHomeShops(any(), any())).willReturn(Single.just(mock()))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(eCommerceStore)))
        val observer = useCase.execute().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue { it.second == emptyList<ProductCategory>() }
        then(categoryRepository).should(once()).refresh(any())
    }

    @Test
    fun should_observe_categories_throw_error_when_store_is_not_ecommerce() {
        // Given
        val observableUniverses = Single.just(listOf(category)).toObservable()
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(notECommerceStore)))
        given(categoryRepository.observeUniverses()).willReturn(observableUniverses)
        given(shopRepository.getHomeShops(any(), any())).willReturn(Single.just(mock()))
        // When
        val observer = useCase.execute().test()
        // Then
        observer.assertValueCount(0)
                .assertError { it is NotECommerceStoreException }
    }
}

private val category = ProductCategory(2, "name", "url", 2, false)
