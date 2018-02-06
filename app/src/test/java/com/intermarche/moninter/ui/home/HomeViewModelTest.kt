package com.intermarche.moninter.ui.home

import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.`when`
import java.util.Currency
import java.util.Locale

class HomeViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: HomeViewModel
    private lateinit var userPreferences: IntermarcheLocalPreferences
    private lateinit var prospectusRepository: ProspectusRepository
    private val locale = Locale.FRANCE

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
                                  measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                ratio = 1000,
                                                                                price = 57.15),
                                  type = PU,
                                  imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                  stockFlag = false)

    @Before
    fun before() {
        shoppingCart = MemoryShoppingCart(listOf())
        userPreferences = mock()
        prospectusRepository = mock()
        viewModel = HomeViewModel(shoppingCart, locale, userPreferences, prospectusRepository, mock())
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_observe_shopping_cart_change_when_add_product() {
        val observer = TestObserver<Pair<String, Int>>()
        viewModel.observeShoppingCart().subscribe(observer)
        shoppingCart.add(product)
        shoppingCart.add(product)
        observer.assertValueCount(3)
        observer.assertValueAt(1) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), product.price)
                    && count == 1
        }
        observer.assertValueAt(2) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), 2 * product.price)
                    && count == 1
        }
    }


    @Test
    fun should_observe_shopping_cart_change_when_remove_product() {
        val observer = TestObserver<Pair<String, Int>>()
        viewModel.observeShoppingCart().subscribe(observer)
        shoppingCart.add(product)
        shoppingCart.delete(product)
        observer.assertValueCount(3)
        observer.assertValueAt(1) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), product.price)
                    && count == 1
        }
        observer.assertValueAt(2) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), 0.0)
                    && count == 0
        }
    }

    @Test
    fun should_observe_prospectuses_with_error() {
        // Given
        given(prospectusRepository.getProspectuses(any())).willReturn(Single.create { emitter -> emitter.onError(Exception()) })
        // Then
        viewModel.observeProspectuses()
                .test()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.error == true }
    }

    @Test
    fun should_observe_prospectuses() {
        // Given
        given(prospectusRepository.getProspectuses(any())).willReturn(Single.create { emitter -> emitter.onSuccess(listOf()) })
        given(userPreferences.getDriveStore()).willReturn(store)
        // Then
        viewModel.observeProspectuses()
                .test()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.success == true }
    }

    @Test
    fun should_retry_prospectuses() {
        // Given
        `when`(prospectusRepository.getProspectuses(any()))
                .thenReturn(Single.create { emitter -> emitter.onError(Exception()) })
                .thenReturn(Single.create { emitter -> emitter.onSuccess(listOf()) })
        given(userPreferences.getDriveStore()).willReturn(store)
        val observable = viewModel.observeProspectuses().test()
        // When
        viewModel.retry()
        // Then
        observable.assertNoErrors()
                .assertValueCount(4)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.error == true }
                .assertValueAt(2) { value -> value.loading == true }
                .assertValueAt(3) { value -> value.success == true }

    }
}

private val storeAddress = Store.Address("", null, LatLon(1.0, 1.0), null, "", null)
private val store = Store("storeId", "", "", null, storeAddress, emptyList(), emptyList(), null, null)
