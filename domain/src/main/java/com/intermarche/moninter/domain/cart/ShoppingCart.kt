package com.intermarche.moninter.domain.cart

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.android.parcel.IgnoredOnParcel
import kotlinx.android.parcel.Parcelize

interface ShoppingCart : Iterable<Item> {
    val totalPrice: Double
    val countUnique: Int
    val countTotal: Int


    fun clear()

    fun getItems(): Collection<Item>

    fun observeItems() : Observable<Collection<Item>>

    fun addOrUpdate(product: Product, units: Int, needsValorization: Boolean = false): Item

    fun delete(product: Product, needsValorization: Boolean = true)

    fun delete(products: List<Product>, needsValorization: Boolean = false)

    fun updateSubstitutionStatus(productsIdToSubstitutionStatus: List<Pair<String, Boolean>>)

    operator fun get(ean13: String): Item?

    fun disconnect()

    fun syncForCheckout(): Single<PreOrderStatus>

    @Parcelize
    data class Item(val product: Product,
                    val quantityIncrementCount: Int,
                    val acceptsSubstitution: Boolean) : Parcelable {

        @IgnoredOnParcel
        val price: Double by lazy {
            product.computePrice(quantityIncrementCount)
        }

    }

}

//FIXME
fun ShoppingCart.add(product: Product): Item {
    val existingUnits = get(product.ean13)?.quantityIncrementCount ?: 0
    return addOrUpdate(product, existingUnits + 1)
}

//FIXME
fun Item.isEqualTo(other: Item): Boolean {
    if (price != other.price || quantityIncrementCount != other.quantityIncrementCount) return false
    if (!product.isEqualTo(other.product)) return false
    return true

}

//FIXME
fun Product.isEqualTo(other: Product): Boolean {
    if (ean13 != other.ean13) return false
    return true
}

//FIXME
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

//FIXME
val Collection<ShoppingCart.Item>.substitutables: List<ShoppingCart.Item>
    get() = filter { it.product.isSubstitutable }

//FIXME
val Collection<ShoppingCart.Item>.isSubstituteAll: Boolean
    get() = substitutables.let { list -> if (list.isEmpty()) false else !list.any { !it.acceptsSubstitution } }