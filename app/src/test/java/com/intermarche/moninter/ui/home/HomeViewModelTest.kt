package com.intermarche.moninter.ui.home

import com.google.gson.Gson
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.RxBus
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import java.util.Currency
import java.util.Locale

@RunWith(MockitoJUnitRunner::class)
class HomeViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: HomeViewModel
    @Mock lateinit var sharedPreferencesStorage: PreferencesStorage
    private lateinit var userPreferences: IntermarcheLocalPreferences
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
        shoppingCart = MemoryShoppingCart(listOf(), RxBus())
        userPreferences = IntermarcheLocalPreferences(sharedPreferencesStorage, Gson())
        viewModel = HomeViewModel(shoppingCart, locale, userPreferences)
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
        shoppingCart.update(product.ean13, 0)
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
}