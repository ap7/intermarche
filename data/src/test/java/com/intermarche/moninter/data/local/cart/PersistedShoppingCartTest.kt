package com.intermarche.moninter.data.local.cart

import android.arch.persistence.room.Room
import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.product.ProductEntityDao
import com.intermarche.moninter.data.local.product.toProduct
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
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
    val expect: Expect = Expect.create()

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
        Truth.assertThat(cartItemDao.getAll().isEmpty()).isTrue()
    }

    @Test
    fun should_not_delete_product() {
        persistedCart.add(newProduct(1))

        persistedCart.clear()
        Truth.assertThat(productDao.getAll().isNotEmpty()).isTrue()
    }

    @Test
    fun should_delete_cart_item() {
        val product = newProduct(1)
        persistedCart.add(product)
        persistedCart.delete(product)

        Truth.assertThat(cartItemDao.getAll().isEmpty()).isTrue()
    }

    @Test
    fun should_delete_cart_items() {
        //given
        val product1 = newProduct(1)
        val product2 = product1.copy(ean13 = "2")
        val product3 = product1.copy(ean13 = "3")
        persistedCart.add(product1)
        persistedCart.add(product2)
        persistedCart.add(product3)
        //when
        persistedCart.delete(listOf(product1, product2, product3))
        //then
        Truth.assertThat(cartItemDao.getAll().isEmpty()).isTrue()
    }

    @Test
    fun should_update_cart_items() {
        //given
        val product1 = newProduct(1)
        val product2 = product1.copy(ean13 = "2")
        val product3 = product1.copy(ean13 = "3")
        val oldToNewItems = listOf(ShoppingCart.Item(product1, 2.0, 1, product1.isSubstitutable) to ShoppingCart.Item(product1, 4.0, 2, product1.isSubstitutable),
                                   ShoppingCart.Item(product2, 3.0, 1, product2.isSubstitutable) to ShoppingCart.Item(product2, 6.0, 2, product2.isSubstitutable),
                                   ShoppingCart.Item(product3, 4.0, 1, product3.isSubstitutable) to ShoppingCart.Item(product3, 8.0, 2, product3.isSubstitutable))
        //when
        persistedCart.onProductsUpdated(oldToNewItems)

        Truth.assertThat(cartItemDao.getAll().size).isEqualTo(3)
        Truth.assertThat(cartItemDao.getAll().let { it[0].ean13 == "1" && it[0].shoppingCartQuantity == 2 }).isTrue()
        Truth.assertThat(cartItemDao.getAll().let { it[1].ean13 == "2" && it[1].shoppingCartQuantity == 2 }).isTrue()
        Truth.assertThat(cartItemDao.getAll().let { it[2].ean13 == "3" && it[2].shoppingCartQuantity == 2 }).isTrue()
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
                   universeId = 12,
                   shelveId = 15,
                   familyId = 18,
                   pictograms = emptyList(),
                   isAvailableInStore = true,
                   collector = null
    )
}