package com.intermarche.moninter.data.cart

import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toZonedDateTime
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.ZonedDateTime
import java.util.concurrent.ConcurrentHashMap

class LocalShoppingCartRepository(private val dao: LocalShoppingCartDao,
                                  private val productConverter: ProductToDatabaseEntityConverter) {

    private val compositeDisposable = CompositeDisposable()

    private val cart: MutableMap<String, Item> = ConcurrentHashMap()

    private val onChange = PublishSubject.create<Unit>()

    /**
     * Subscribe to this observable to be notified when data changed
     */
    val changes: Observable<Unit> = onChange

    init {
        compositeDisposable += reloadDataCompletable().subscribe()
    }

    private fun reloadDataCompletable(): Completable {
        return dao.getAllEvents()
                .subscribeOn(ItmSchedulers.computation())
                .doOnSuccess { events ->
                    synchronized(cart) {
                        cart.clear()
                        events.forEach { event ->
                            when (event.type) {
                                SNAPSHOT -> {
                                    cart[event.productId] = Item(product = productConverter.fromJson(event.productJson),
                                                                 quantityIncrementCount = event.quantityDiff,
                                                                 acceptsSubstitution = event.acceptsSubstitution)
                                }
                                QUANTITY -> {
                                    val existing = cart[event.productId]
                                    val currentQuantity = existing?.quantityIncrementCount ?: 0

                                    val product = existing?.product
                                            ?: productConverter.fromJson(event.productJson)

                                    cart[event.productId] = Item(product = product,
                                                                 quantityIncrementCount = event.quantityDiff + currentQuantity,
                                                                 acceptsSubstitution = existing?.acceptsSubstitution ?: true)
                                }
                                SUBSTITUTION -> {
                                    cart[event.productId]?.let { existing ->
                                        cart[event.productId] = existing.copy(acceptsSubstitution = event.acceptsSubstitution)
                                    }
                                }
                                CLEAR -> {
                                    cart.clear()
                                }
                            }
                        }
                    }
                }.toCompletable()
    }

    fun addOrUpdate(product: Product, quantity: Int, substitutionStatus: Boolean): Item {

        val currentItem = cart[product.ean13]
        val currentQuantity = currentItem?.quantityIncrementCount ?: 0
        val quantityDiff = quantity - currentQuantity
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true

        val toComplete = mutableListOf<Completable>()
        if (quantityDiff != 0) {
            toComplete += dao.insert(DaoCartEvent(productId = product.ean13,
                                                  privateData = product.privateData ?: "",
                                                  productJson = productConverter.toJson(product),
                                                  type = QUANTITY,
                                                  quantityDiff = quantityDiff,
                                                  acceptsSubstitution = substitutionStatus,
                                                  date = System.currentTimeMillis()))
        }

        if (currentSubstitution != substitutionStatus) {
            toComplete += dao.insert(DaoCartEvent(productId = product.ean13,
                                                  privateData = product.privateData ?: "",
                                                  productJson = productConverter.toJson(product),
                                                  type = SUBSTITUTION,
                                                  quantityDiff = quantityDiff,
                                                  acceptsSubstitution = substitutionStatus,
                                                  date = System.currentTimeMillis()))
        }

        compositeDisposable += Completable.concat(toComplete)
                .subscribeOn(ItmSchedulers.computation())
                .subscribe { onChange.onNext(Unit) }

        Item(product, quantity, substitutionStatus).let {
            cart[product.ean13] = it
            return it
        }
    }

    operator fun get(ean13: String): Item? = cart[ean13]?.let { if (it.quantityIncrementCount != 0) it else null }

    fun getAll(): Collection<Item> = cart.values.filter { it.quantityIncrementCount != 0 }

    fun delete(ean13: String) {
        cart[ean13]?.let {
            addOrUpdate(it.product, 0, it.acceptsSubstitution)
        }
    }

    fun getElementsForSync(): Single<ElementsForSync> {
        return dao.getAllEvents()
                .subscribeOn(ItmSchedulers.computation())
                .map { daoEvents ->
                    val (snapshotDaoEvents, otherEvents) = daoEvents.partition { it.type == SNAPSHOT }
                    val snapshot: CartSnapshot? = dao.lastSnapshotDate?.let { lastSyncDateTime -> CartSnapshot(lastSyncDateTime, snapshotDaoEvents.map { it.toItem() }) }
                    val cartEvents = otherEvents.map { it.toCartEvent() }

                    ElementsForSync(snapshot, cartEvents, dao.substitutable)
                }
    }

    fun setSnapshotAfterSync(validatedItems: List<CartEvent>, synchronizedItems: SynchronizedItems) {
        val (newEvents, lastSnapshotDate, isSubstitutable) = when (synchronizedItems) {
            is Empty -> Triple(emptyList<DaoCartEvent>(), null, false)
            is FilledSynchronizedItems -> Triple(synchronizedItems.items.map { it.toDaoCartEvent(synchronizedItems.lastSynchronizedDateTime) }, synchronizedItems.lastSynchronizedDateTime, synchronizedItems.acceptsSubstitution)
        }

        compositeDisposable += dao
                .replaceSnapshot(validatedEventIds = validatedItems.map { it.id },
                                 newEvents = newEvents,
                                 lastSnapshotDate = lastSnapshotDate,
                                 substitutionStatus = isSubstitutable
                )
                .andThen(reloadDataCompletable())
                .doOnComplete { onChange.onNext(Unit) }
                .subscribeOn(ItmSchedulers.computation())
                .subscribe()
    }

    private fun Item.toDaoCartEvent(lastSynchronizedDateTime: ZonedDateTime) = DaoCartEvent(
            productId = product.ean13,
            privateData = product.privateData ?: "",
            productJson = productConverter.toJson(product),
            acceptsSubstitution = acceptsSubstitution,
            date = lastSynchronizedDateTime.toEpochMilli(),
            quantityDiff = quantityIncrementCount,
            type = SNAPSHOT
    )

    /**
     * Drop the basket (on disconnect). Clear the database.
     */
    fun drop() {
        compositeDisposable += dao.clear()
                .subscribeOn(ItmSchedulers.computation())
                .doOnComplete {
                    cart.clear()
                    onChange.onNext(Unit)
                }
                .subscribe()
    }

    /**
     * Clear the basket (user action). Adds a CLEAR_BASKET event on the stack of events.
     */
    fun clearBasket() {
        compositeDisposable += dao.insert(DaoCartEvent("", "", "", 0, false, CLEAR, System.currentTimeMillis()))
                .subscribeOn(ItmSchedulers.computation())
                .doOnComplete {
                    cart.clear()
                    onChange.onNext(Unit)
                }
                .subscribe()
    }

}

private fun DaoCartEvent.toItem() = SnapshotItem(productId, privateData, acceptsSubstitution, quantityDiff)

private fun DaoCartEvent.toCartEvent() = CartEvent(
        id = id,
        productId = productId,
        productPrivateData = privateData,
        quantityDiff = quantityDiff,
        acceptsSubstitution = acceptsSubstitution,
        needsValorization = false,
        date = date.toZonedDateTime(),
        type = type.toDao())

private fun DaoCartEventType.toDao(): CartEventType = when (this) {
    SNAPSHOT, QUANTITY -> CartEventType.QUANTITY
    SUBSTITUTION -> CartEventType.SUBSTITUTION
    CLEAR -> CartEventType.CLEAR
}


data class ElementsForSync(
        val snapshot: CartSnapshot?,
        val events: List<CartEvent>,
        val isSubstitutable: Boolean
)
