package com.intermarche.moninter.domain.cart

import android.os.Parcelable
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.some
import io.reactivex.Completable
import io.reactivex.CompletableObserver
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import kotlinx.android.parcel.Parcelize
import timber.log.Timber

/**
 * The core class that manages a synced shopping cart (only business rules)
 */
class ShoppingCart(private val shoppingCartRepository: UserShoppingCartRepository, private val syncer: ShoppingCartSyncer, private val userSession: UserSession) : Iterable<Item> {

    /**
     * Compute price based on composite rules :
     * - existence of a price per item, only when computed by server
     * - existence of a global cart price, computed by server for a given set of items
     * - existence of a local product/item price, computed locally
     */
    val totalPrice: Double
        get() {
            val allItems = filterItems(includeNoStock = false)
            val snapshot = shoppingCartRepository.snapshot

            val snapshotItemsPerEans = snapshot?.syncedItems?.associate { it.productId to it }
            if (!userSession.isSignedIn() || snapshot == null || (!allItems.isEmpty() && !allItems.containsSnapshot(snapshotItemsPerEans!!.mapValues { it.value.quantity }))) {
                // Snapshot does not exist or some of its contents has been removed from basket => recompute locally
                return allItems.sumByDouble { it.price }
            }

            // Complex case : combine server global price with individual items in basket
            val snapshotPrice = snapshot.price
            val additionalPrice = allItems.sumByDouble { item ->
                val snapshotItem = snapshotItemsPerEans?.get(item.product.ean13)
                when {
                    snapshotItem == null || snapshotItem.quantity == 0 -> item.price
                    snapshotItem.quantity == item.quantityIncrementCount -> 0.0
                    snapshotItem.quantity < item.quantityIncrementCount -> item.price - snapshotItem.price
                    else -> throw IllegalStateException("All snapshot items should be at least contained in the cart at that step, so quantityInSnapshot cannot be superior to quantity in cart !")
                }
            }

            return snapshotPrice + additionalPrice
        }

    val shouldLoggoutBehaviorSubject: BehaviorSubject<Boolean> = BehaviorSubject.createDefault(false)

    val countUnique: Int
        get() = filterItems(includeNoStock = false).size

    val countTotal: Int
        get() = filterItems(includeNoStock = false).map { it.quantityIncrementCount }.sum()

    val cartId: String
        get() = shoppingCartRepository.cartId

    val lastValorisation: BehaviorSubject<Optional<PreOrderStatus>> = BehaviorSubject.createDefault(empty())


    val detailsPaniers: BehaviorSubject<Optional<DetailsPaniers?>> = BehaviorSubject.createDefault(empty())

    fun clear() {
        shoppingCartRepository.clearBasket(isUserConnected = userSession.isSignedIn())
        if (userSession.isSignedIn()) {
            syncCart()
        }
    }

    private fun filterItems(includeNoStock: Boolean) = shoppingCartRepository
            .getAll()
            .keepRelevant(includeNoStock)

    fun getItems(): Collection<Item> = filterItems(includeNoStock = true)

    fun observeItems(): Observable<Collection<Item>> =
            shoppingCartRepository
                    .changes
                    .map { getItems() }
                    .startWith(getItems())
                    .distinctUntilChanged()
                    .subscribeOn(ItmSchedulers.computation())

    fun addProductIntoCart(product: Product, units: Int, withSync: Boolean, action: (() -> Unit)? = null) {
        if (withSync) {
            shoppingCartRepository.addProductToCart(product, units) { syncCart() }
        } else {
            action?.let {
                shoppingCartRepository.addProductToCart(product, units) {
                    it.invoke()
                }
            } ?: kotlin.run {
                shoppingCartRepository.addProductToCart(product, units)
            }

        }
    }

    fun addProductIntoCartBlocking(product: Product, units: Int, observer: CompletableObserver) {
        shoppingCartRepository.addProductToCart(product, units) {
            syncBlocking()
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe(observer)
        }

    }

    fun addOrUpdateComment(product: Product, comment: String): Item {
        val item = shoppingCartRepository.addOrUpdateComment(product = product, comment = comment)
        syncer.notifyChange()
        return item
    }

    fun delete(product: Product, withSync: Boolean = true) {
        shoppingCartRepository.delete(product.ean13)
        if (withSync)
            syncCart()

    }


    fun delete(products: List<Product>, withSync: Boolean = true) {
        products.forEach { delete(it, false) }
        if (withSync) {
            syncCart()
        }
    }

    fun updateSubstitutionStatus(productsIdToSubstitutionStatus: List<Pair<String, Boolean>>) {
        productsIdToSubstitutionStatus.forEach {
            shoppingCartRepository[it.first]?.let { item ->
                shoppingCartRepository.updateSubstitution(item.product, it.second)
            }
        }
    }

    fun syncCart() {
        if (syncer.valorizationNeeded.value)
            syncForCheckout().subscribe({}, {
                if (it is NeedReLoggingException) {
                    shouldLoggoutBehaviorSubject.onNext(true)
                }
                Timber.e(it)
            })
        else syncer.notifyChange()
    }

    fun updateValorizationNeed(needsValorization: Boolean) {
        syncer.valorizationNeeded.onNext(needsValorization)
    }

    fun syncForCheckout(): Completable {
        return syncer.forceSyncNow(valorisationNeeded = true)
                .map { syncedItems ->
                    if (syncedItems is FilledSynchronizedItems) {
                        syncedItems.detailPaniers?.let {
                            detailsPaniers.onNext(Optional(syncedItems.detailPaniers))
                        }

                        val filteredItems = syncedItems.items.keepRelevant(includeNoStock = true)

                        lastValorisation.onNext(some(PreOrderStatus(filteredItems, syncedItems.totalLoyaltyCardBenefit, syncedItems.totalDiscount, syncedItems.animations, syncedItems.collectors)))

                    } else {
                        throw EmptyShoppingCartException()
                    }
                }.toCompletable()
    }

    fun syncBlocking(): Completable {
        return syncer.forceSyncNowBlocking(true)
                .map { syncedItems ->
                    if (syncedItems is FilledSynchronizedItems) {
                        val filteredItems = syncedItems.items.keepRelevant(includeNoStock = true)
                        lastValorisation.onNext(some(PreOrderStatus(filteredItems, syncedItems.totalLoyaltyCardBenefit, syncedItems.totalDiscount, syncedItems.animations, syncedItems.collectors)))
                    } else {
                        throw EmptyShoppingCartException()
                    }
                }.toCompletable()
    }

    fun retryStepOne(itemsToDelet: List<ShoppingCart.Item> = emptyList()): Single<DeliveryMethods> {
        val products = itemsToDelet.map { it.product }.distinctBy { it.ean13 }
        if (products.size == getItems().size) {
            return shoppingCartRepository.deleteListOfProductsToCart(products)
                    .toSingleDefault(true)
                    .flatMap {
                        return@flatMap Single.error<DeliveryMethods>(EmptyShoppingCartException())
                    }
        } else {
            return shoppingCartRepository.deleteListOfProductsToCart(products)
                    .toSingleDefault(true)
                    .flatMap {
                        syncer.retryStep1withBlockingCall()
                    }
        }
    }

    operator fun get(ean13: String): Item? = shoppingCartRepository[ean13]

    override fun iterator(): Iterator<Item> = getItems().iterator()

    @Parcelize
    data class Item(val product: Product,
                    val quantityIncrementCount: Int,
                    val acceptsSubstitution: Boolean,
                    val isSynced: Boolean,
                    val price: Double = product.computePrice(quantityIncrementCount),
                    val comment: String? = ""
    ) : Parcelable

    @Parcelize
    data class Collector(val collectorId: Int,
                         val collectorLibelle: String,
                         val collectorNumber: Int,
                         val collectorPictoUrl: String?) : Parcelable

}

private fun Collection<Item>.keepRelevant(includeNoStock: Boolean): List<Item> = filter { (includeNoStock || it.product.stock > 0) && it.quantityIncrementCount > 0 }

/**
 * Tells if the collection of items contains all items in the snapshot (provided as argument)
 */
private fun Collection<Item>.containsSnapshot(snapshotQuantitiesPerEans: Map<String, Int>): Boolean {
    val itemsInBasket = this.associate { it.product.ean13 to it.quantityIncrementCount }
    return snapshotQuantitiesPerEans.all { (key, value) ->
        itemsInBasket[key]?.let { it >= value } ?: false
    }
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
val Collection<Item>.substitutables: List<Item>
    get() = filter { it.product.isSubstitutable }

//FIXME
val Collection<Item>.isSubstituteAll: Boolean
    get() = substitutables.let { list -> if (list.isEmpty()) false else !list.any { !it.acceptsSubstitution } }
