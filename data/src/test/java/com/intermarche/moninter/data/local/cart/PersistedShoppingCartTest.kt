package com.intermarche.moninter.data.local.cart

import android.arch.persistence.room.Room
import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.product.ProductEntityDao
import com.intermarche.moninter.data.local.product.toProduct
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.util.Random
import java.util.concurrent.Executor

@RunWith(RobolectricTestRunner::class)
class PersistedShoppingCartTest {

    lateinit var database: MonInterDatabase
    lateinit var persistedCart: PersistedShoppingCart

    private val productDao: ProductEntityDao
        get() = database.productDao()

    private val cartItemDao: ShoppingCartItemDao
        get() = database.shoppingCartItemDao()


    @Rule
    @JvmField
    val expect = Expect.create()

    @Before
    fun before() {
        database = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.application.applicationContext, MonInterDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        persistedCart = PersistedShoppingCart(MemoryShoppingCart(listOf()), productDao, cartItemDao, Executor { it.run() })
    }


    @After
    fun after() {
        database.close()
    }

    @Test
    fun should_persist_product_and_shopping_cart() {
        val product = newProduct(1)
        persistedCart.add(product)
        expect.that(productDao.getAll().size).isEqualTo(1)
        expect.that(productDao.getAll().first().toProduct()).isEqualTo(product)
        expect.that(cartItemDao.getAll().first().toPair()).isEqualTo(product to 1)
    }

    @Test
    fun should_update_shopping_cart_item_when_add() {
        val product = newProduct()
        persistedCart.add(product)
        persistedCart.add(product)

        expect.that(productDao.getAll().size).isEqualTo(1)
        expect.that(cartItemDao.getAll().first().toPair()).isEqualTo(product to 2)
    }

    @Test
    fun should_update_shopping_cart_item_when_update() {
        val product = newProduct(1)
        persistedCart.add(product)
        persistedCart.addOrUpdate(product, 8)

        expect.that(productDao.getAll().size).isEqualTo(1)
        expect.that(cartItemDao.getAll().first().toPair()).isEqualTo(product to 8)
    }

    @Test
    fun should_update_cart_item_when_product_is_different_with_same_ean() {
        val product1 = newProduct(1)
        val product1Updated = newProduct(1)

        persistedCart.add(product1)
        persistedCart.add(product1Updated)

        expect.that(cartItemDao.getAll().size).isEqualTo(1)
        expect.that(cartItemDao.getAll().first().toPair()).isEqualTo(product1Updated to 2)
    }

    @Test
    fun should_clear_shoppingCart() {
        persistedCart.add(newProduct(1))
        persistedCart.add(newProduct(2))
        persistedCart.add(newProduct(3))

        persistedCart.clear()
        Truth.assertThat(cartItemDao.getAll().isEmpty())
    }

    @Test
    fun should_not_delete_product() {
        persistedCart.add(newProduct(1))

        persistedCart.clear()
        Truth.assertThat(productDao.getAll().isNotEmpty())
    }


    @Test
    fun should_delete_cart_item_when_update_to_zero() {
        val product = newProduct(1)
        persistedCart.add(product)
        persistedCart.delete(product)

        Truth.assertThat(cartItemDao.getAll().isEmpty())
    }
}

private fun newProduct(ean: Int = 1): Product {
    val random = Random()
    return Product(ean13 = "$ean",
                   brand = "Brand ${random.nextInt(100)}",
                   label = "Label ${random.nextInt(100)}",
                   conditioning = "Conditionning ${random.nextInt(100)}",
                   volume = 1,
                   initialPrice = random.nextDouble(),
                   pricePerUnit = random.nextDouble(),
                   firstQuantityIncrement = 1,
                   quantityIncrement = 1,
                   maxQuantityIncrementCount = 99,
                   stock = 5000,
                   type = PU,
                   priceUnitLabel = "€/Kilo",
                   imageUrl = null,
                   privateData = null,
                   isCumbersome = false,
                   benefits = emptyList(),
                   universeId = 12)
}