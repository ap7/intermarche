package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime
import java.util.Locale

class ProductUniversesViewModelTest {

    private lateinit var repository: ProductCategoryRepository
    private lateinit var localPreferences: LocalPreferences
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var locale: Locale
    private lateinit var viewModel: ProductUniversesViewModel

    @Before
    fun before() {
        repository = mock()
        localPreferences = mock()
        locale = Locale.FRANCE
        shoppingCart = MemoryShoppingCart(listOf())
        viewModel = ProductUniversesViewModel(repository, localPreferences, shoppingCart, locale)
    }

    @Test
    fun should_observe_shopping_cart() {
        // Given
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        // Then
        observer.assertNotComplete()
                .assertValueCount(2)
                .assertNoErrors()
    }

    @Test
    fun should_observe_universes() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
        then(repository).should(never()).refresh(any())
    }

    @Test
    fun should_return_no_universes_when_no_store() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        given(localPreferences.getDriveStore()).willReturn(null)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue(listOf())
        then(repository).should(never()).refresh(any())
    }

    @Test
    fun should_refresh_catalog_when_no_universes() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        given(repository.refresh(any())).willReturn(Completable.complete())
        given(localPreferences.getDriveStore()).willReturn(store)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf())
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue { it.size == 1 }
        then(repository).should(once()).refresh(any())
    }


    @Test
    fun should_return_empty_list_when_refresh_fails() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        given(repository.refresh(any())).willReturn(Completable.error(Exception()))
        given(localPreferences.getDriveStore()).willReturn(store)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue(listOf())
        then(repository).should(once()).refresh(any())
    }
}


private val product = Product(ean13 = "3571492480009",
                              volume = 130,
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              priceOrigin = null,
                              price = 7.43,
                              minQuantity = 1,
                              maxQuantity = 99,
                              stock = 500,
                              quantityInterval = 1,
                              measureUnit = "g",
                              measureUnitCalculated = Product.MeasureUnitCalculated(label = "€/Kilo",
                                                                                    ratio = 1000,
                                                                                    price = 57.15),
                              type = Product.ProductType.PU,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              stockFlag = false)
private val category = ProductCategory(2, "name", "url", 2, false)

private val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Store.Address(address = "Avenue de lorraine",
                                                  additionalAddress = "Le reperoux",
                                                  postCode = "87290",
                                                  latLon = LatLon(46.13396, 1.27541),
                                                  townLabel = "Chateauponsac"),
                          services = listOf(Store.Service("bou", "Boucherie"),
                                            Store.Service("ess24", "Station service 24/24"),
                                            Store.Service("D", "Drive"),
                                            Store.Service("D24", "Drive 24")),
                          contact = Store.Contact(tel = "0555765758",
                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                  fax = "0555765900",
                                                  mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(ECommerceService(Store.AccessMode.DRIVE), ECommerceService(Store.AccessMode.DRIVE24)),
                          openingDays = listOf(
                                  OpeningDay(MONDAY, listOf(ts("09:00", "20:00"))),
                                  OpeningDay(TUESDAY, listOf(ts("09:00", "20:00"))),
                                  OpeningDay(WEDNESDAY, listOf(ts("09:00", "20:00")))
                          )
)

private fun ts(start: String, end: String) = Store.TimeSlot(LocalTime.parse(start), LocalTime.parse(end))

