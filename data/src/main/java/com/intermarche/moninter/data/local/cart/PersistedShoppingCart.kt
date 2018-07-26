package com.intermarche.moninter.data.local.cart

import com.intermarche.moninter.data.local.product.ProductEntityDao
import com.intermarche.moninter.data.local.product.toProductEntity
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import com.intermarche.moninter.domain.product.Product
import org.threeten.bp.LocalDateTime
import java.util.concurrent.Executor

class PersistedShoppingCart(private val shoppingCart: ShoppingCart,
                            private val productDao: ProductEntityDao,
                            private val shoppingCartItemDao: ShoppingCartItemDao,
                            private val executor: Executor) : ShoppingCart by shoppingCart, OnShoppingCartChangeListener {

    init {
        executor.execute {
            setItems(shoppingCartItemDao.getAll().map { it.toCartItem() }) //TODO test
            addListener(this)
        }
    }

    override fun onProductAdded(product: Product, quantity: Int) {
        executor.execute {
            val item = get(product.ean13)!!
            productDao.insertOrUpdate(product.toProductEntity())
            shoppingCartItemDao.insert(ShoppingCartItemEntity(item.product.ean13,
                                                              item.quantityIncrementCount,
                                                              item.acceptsSubstitution))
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
                shoppingCartItemDao.insert(ShoppingCartItemEntity(item.product.ean13,
                                                                  item.quantityIncrementCount,
                                                                  item.acceptsSubstitution))
            }
        }
    }

    override fun onProductsUpdated(oldToNewItems: Collection<Pair<Item, Item>>, date: LocalDateTime) {
        executor.execute {
            oldToNewItems.also { it ->
                val newItems = it.map { it.second }
                productDao.insertOrUpdate(newItems.map { it.product.toProductEntity() })
                newItems.partition { it.quantityIncrementCount == 0 }.also { (deletions, insertions) ->
                    if (deletions.isNotEmpty()) {
                        shoppingCartItemDao.delete(deletions.map { it.product.ean13 })
                    }
                    if (insertions.isNotEmpty()) {
                        shoppingCartItemDao.insert(insertions.map {
                            ShoppingCartItemEntity(it.product.ean13,
                                                   it.quantityIncrementCount,
                                                   it.acceptsSubstitution)
                        })
                    }
                }
            }
        }
    }

    override fun onClear() {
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

    //TODO Useful later to update each cart element
    /*override fun onProductSubstitutionStatusUpdate(product: Product, acceptsSubstitution: Boolean) {
        executor.execute {
            val item = get(product.ean13)!!
            productDao.insertOrUpdate(product.toProductEntity())
            shoppingCartItemDao.insert(ShoppingCartItemEntity(item.product.ean13, item.quantityIncrementCount, acceptsSubstitution))
        }
    }
    */

    override fun onCartSubstitutionStatusUpdate(items: Collection<Item>, acceptsSubstitution: Boolean) {
        executor.execute {
            shoppingCartItemDao.insert(items.map { it.toShoppingCartItemEntity() })
        }
    }
}
