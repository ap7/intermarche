package com.intermarche.moninter.domain.cart

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.LocalDateTime

interface ShoppingCart : Iterable<Item> {
    val totalPrice: Double
    val countUnique: Int
    val countTotal: Int
    val hasContentChanged: Boolean

    val totalLoyaltyCardBenefit: Double?
    val totalDiscount: Double?

    val acceptsSubstitution: Boolean

    fun clear()

    fun setItems(items: Collection<Item>,
                 totalLoyaltyCardBenefit: Double? = null,
                 totalDiscount: Double? = null)

    fun getItems(): Collection<Item>

    fun addOrUpdate(product: Product, units: Int, needsValorization: Boolean = false): Item

    fun delete(product: Product, needsValorization: Boolean = true)

    fun delete(products: List<Product>, needsValorization: Boolean = false)

    fun updateSubstitutionStatus(productsIdToSubstitutionStatus: List<Pair<String, Boolean>>)

    fun updateCartSubstitutionStatus(acceptsSubstitution: Boolean)

    operator fun get(ean13: String): Item?

    fun contains(ean13: String): Boolean

    fun addListener(listener: OnShoppingCartChangeListener)
    fun removeListener(listener: OnShoppingCartChangeListener)

    @Parcelize
    data class Item(val product: Product,
                    val price: Double,
                    val quantityIncrementCount: Int,
                    val acceptsSubstitution: Boolean) : Parcelable {

        companion object {
            fun create(product: Product, units: Int, acceptsSubstitution: Boolean): Item {
                return Item(product = product,
                            price = product.computePrice(units),
                            quantityIncrementCount = units,
                            acceptsSubstitution = acceptsSubstitution)
            }
        }
    }

    interface OnShoppingCartChangeListener {
        fun onProductAdded(product: Product, quantity: Int)
        fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int)
        fun onClear()
        fun onReset(items: Collection<Item>)
        fun onProductsUpdated(oldToNewItems: Collection<Pair<Item, Item>>, date: LocalDateTime = LocalDateTime.now())
        fun onSubstitutionStatusUpdate(items: Collection<Item>)
    }

}

fun ShoppingCart.add(product: Product): Item {
    val existingUnits = get(product.ean13)?.quantityIncrementCount ?: 0
    return addOrUpdate(product, existingUnits + 1)
}

fun Item.isEqualTo(other: Item): Boolean {
    if (price != other.price || quantityIncrementCount != other.quantityIncrementCount) return false
    if (!product.isEqualTo(other.product)) return false
    return true

}

fun Product.isEqualTo(other: Product): Boolean {
    if (ean13 != other.ean13) return false
    return true
}

fun Collection<Item>.isEqualTo(other: Collection<Item>): Boolean {
    if (size != other.size) return false
    if (size == 0) return true
    var isEqual: Boolean
    var i = 0
    do {
        isEqual = other.find { elementAt(i).isEqualTo(it) } != null
        i += 1
        if (i >= size) break
    } while (isEqual)
    return isEqual
}

//TODO test
val Collection<ShoppingCart.Item>.substitutables: List<ShoppingCart.Item>
    get() = filter { it.product.isSubstitutable }

//TODO test
val ShoppingCart.isSubstitutable: Boolean
    get() = !getItems().substitutables.any { !it.acceptsSubstitution }