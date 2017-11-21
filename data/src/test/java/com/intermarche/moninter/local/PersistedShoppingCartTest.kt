package com.intermarche.moninter.local

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.PersistedShoppingCart
import com.intermarche.moninter.data.local.ProductEntity
import com.intermarche.moninter.data.local.ProductEntityDao
import com.intermarche.moninter.data.local.ShoppingCartItemDao
import com.intermarche.moninter.data.local.ShoppingCartItemEntity
import com.intermarche.moninter.data.local.toPair
import com.intermarche.moninter.data.local.toProduct
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Random
import java.util.concurrent.Executor

class PersistedShoppingCartTest {

    lateinit var productDao: ProductEntityDao
    lateinit var cartItemDao: ShoppingCartItemDao
    lateinit var persistedCart: PersistedShoppingCart

    @Rule
    @JvmField
    val expect = Expect.create()

    @Before
    fun before() {
        val db = hashMapOf<String, Any>()
        productDao = TestProductEntityDao(db)
        cartItemDao = TestShoppingCartItemDao(db)
        persistedCart = PersistedShoppingCart(MemoryShoppingCart(listOf()), productDao, cartItemDao, Executor { it.run() })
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
        val product = newProduct(1)
        persistedCart.add(product)
        persistedCart.add(product)

        expect.that(productDao.getAll().size).isEqualTo(1)
        expect.that(cartItemDao.getAll().first().toPair()).isEqualTo(product to 2)
    }

    @Test
    fun should_update_shopping_cart_item_when_update() {
        val product = newProduct(1)
        persistedCart.add(product)
        persistedCart.update(product.ean13, 8)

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
        persistedCart.add(newProduct(1))
        persistedCart.update("1", 0)

        Truth.assertThat(cartItemDao.getAll().isEmpty())
    }

    class TestShoppingCartItemDao(private val db: HashMap<String, Any>) : ShoppingCartItemDao() {
        override fun delete(productId: String) {
            db.remove("sc_item_$productId")
        }

        override fun insert(entity: ShoppingCartItemEntity) {
            db.put("sc_item_${entity.productId}", entity)
        }

        override fun insert(items: Collection<ShoppingCartItemEntity>) {
            items.forEach(this::insert)
        }

        override fun getAll(): List<ProductWithQuantity> {
            return db.filterKeys { it.startsWith("sc_item") }.map {
                val cartItemEntity = it.value as ShoppingCartItemEntity
                val productEntity = db["pro_${cartItemEntity.productId}"] as ProductEntity
                ProductWithQuantity(productEntity.ean13,
                                    productEntity.brand,
                                    productEntity.label,
                                    productEntity.conditioning,
                                    productEntity.volume,
                                    productEntity.price,
                                    productEntity.priceOrigin,
                                    productEntity.minQuantity,
                                    productEntity.maxQuantity,
                                    productEntity.quantityInterval,
                                    productEntity.stock,
                                    productEntity.type,
                                    productEntity.measureUnit,
                                    productEntity.measureUnitCalculatedLabel,
                                    productEntity.measureUnitCalculatedRatio,
                                    productEntity.measureUnitCalculatedPrice,
                                    productEntity.countdownDiscount,
                                    productEntity.imageUrl,
                                    productEntity.privateData,
                                    productEntity.stockFlag,
                                    cartItemEntity.quantity)
            }.toList()
        }

        override fun deleteAll() {
            db.toMap().filterKeys { it.startsWith("sc_item") }.forEach { key, _ -> db.remove(key) }
        }

    }

    class TestProductEntityDao(private val db: HashMap<String, Any>) : ProductEntityDao {
        override fun insertOrUpdate(entity: ProductEntity) {
            db.put("pro_${entity.ean13}", entity)
        }

        override fun insertOrUpdate(entities: Collection<ProductEntity>) {
            entities.forEach(this::insertOrUpdate)
        }

        override fun getAll(): List<ProductEntity> = db.filterKeys { it.startsWith("pro") }.values.toList() as List<ProductEntity>

    }
}

private fun newProduct(ean: Int): Product {
    val random = Random()
    return Product("$ean", "Brand ${random.nextInt(100)}",
                   "Label ${random.nextInt(100)}", "Conditionning ${random.nextInt(100)}",
                   null, random.nextDouble(), null, 1, 99, 1, null, PU, "Kg",
                   MeasureUnitCalculated("Kg", 1, random.nextDouble()), null, null, null,
                   stockFlag = false)
}