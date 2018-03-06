package com.intermarche.moninter.data.local.cart

import com.intermarche.moninter.data.local.product.ProductEntityDao
import com.intermarche.moninter.data.local.product.toProductEntity
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import com.intermarche.moninter.domain.product.Product
import java.util.concurrent.Executor

class PersistedShoppingCart(private val shoppingCart: ShoppingCart,
                            private val productDao: ProductEntityDao,
                            private val shoppingCartItemDao: ShoppingCartItemDao,
                            private val executor: Executor) : ShoppingCart by shoppingCart, OnShoppingCartChangeListener {

    init {
        executor.execute {
            setItems(shoppingCartItemDao.getAll().map { it.toPair().let { (product, quantity) -> Item.create(product, quantity) } })
            addListener(this)
        }
    }

    override fun onProductAdded(product: Product, quantity: Int) {
        executor.execute {
            val item = get(product.ean13)!!
            productDao.insertOrUpdate(product.toProductEntity())
            shoppingCartItemDao.insert(ShoppingCartItemEntity(item.product.ean13, item.quantityIncrementCount))
        }
    }

    override fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int) {
        executor.execute {
            if (newQuantity == 0) {
                productDao.insertOrUpdate(product.toProductEntity())
                shoppingCartItemDao.delete(product.ean13)
            } else {
                val item = get(product.ean13)!!
                productDao.insertOrUpdate(product.toProductEntity())
                shoppingCartItemDao.insert(ShoppingCartItemEntity(item.product.ean13, item.quantityIncrementCount))
            }
        }
    }

    override fun onClear(items: Collection<Item>) {
        executor.execute {
            shoppingCartItemDao.deleteAll()
        }
    }

    override fun onReset(items: Collection<Item>) {
        executor.execute {
            productDao.insertOrUpdate(items.map { it.product.toProductEntity() })
            shoppingCartItemDao.reset(items.map { it.toShoppingCartItemEntity() })
        }
    }

}
