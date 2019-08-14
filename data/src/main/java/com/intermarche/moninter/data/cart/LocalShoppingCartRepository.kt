package com.intermarche.moninter.data.cart

import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.COMMENT
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.data.util.UUIDWrapper
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toZonedDateTime
import com.intermarche.moninter.utils.tuple
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference

class LocalShoppingCartRepository(private val dao: LocalShoppingCartDao,
                                  private val productConverter: ProductToDatabaseEntityConverter,
                                  private val uuid: UUIDWrapper = UUIDWrapper) : ShoppingCartRepository {

    private val compositeDisposable = CompositeDisposable()

    private val cart: MutableMap<String, Item> = ConcurrentHashMap()

    private val onChange = PublishSubject.create<Unit>()

    /**
     * Subscribe to this observable to be notified when data changed
     */
    override val changes: Observable<Unit> = onChange

    /**
     * Reference to a snapshot
     */
    private val syncedSnapshot = AtomicReference<CartSnapshot>(null)

    override val snapshot: CartSnapshot?
        get() = syncedSnapshot.get()

    override val cartId: String
        get() = dao.cartId ?: generateAndStoreUUID()


    /* *********************************************
     * Internal
     * *********************************************/

    init {
        compositeDisposable += reloadDataCompletable().subscribe({}, {
            Timber.e(it)
        })
    }

    private fun reloadDataCompletable(isUserConnected: Boolean = true): Completable {
        return dao.getAllEvents()
                .subscribeOn(ItmSchedulers.computation())
                .doOnSuccess { events ->
                    if (isUserConnected) {
                        synchronized(cart) {
                            cart.clear()
                            val snapshotItems = mutableListOf<SnapshotItem>()
                            events.forEach { event ->
                                when (event.type) {
                                    SNAPSHOT -> {
                                        cart[event.productId] = event.amount?.let { serverPrice ->
                                            Item(product = productConverter.fromJson(event.productJson),
                                                 quantityIncrementCount = event.quantityDiff,
                                                 acceptsSubstitution = event.acceptsSubstitution,
                                                 price = serverPrice,
                                                 isSynced = true,
                                                 comment = event.comment ?: "")
                                        } ?: Item(product = productConverter.fromJson(event.productJson),
                                                  quantityIncrementCount = event.quantityDiff,
                                                  acceptsSubstitution = event.acceptsSubstitution,
                                                  isSynced = true,
                                                  comment = event.comment ?: "")
                                        snapshotItems.add(event.toItem())
                                    }
                                    QUANTITY -> {
                                        val existing = cart[event.productId]
                                        val currentQuantity = existing?.quantityIncrementCount ?: 0

                                        val product = existing?.product
                                                ?: productConverter.fromJson(event.productJson)

                                        val newItem = Item(product = product,
                                                           quantityIncrementCount = event.quantityDiff + currentQuantity,
                                                           acceptsSubstitution = existing?.acceptsSubstitution
                                                                   ?: true,
                                                           isSynced = false,
                                                           comment = event.comment ?: "")

                                        cart[event.productId] = newItem
                                    }
                                    SUBSTITUTION -> {
                                        cart[event.productId]?.let { existing ->
                                            cart[event.productId] = existing.copy(acceptsSubstitution = event.acceptsSubstitution, isSynced = false, comment = event.comment
                                                    ?: "")
                                        }
                                    }
                                    COMMENT -> {
                                        cart[event.productId]?.let {
                                            cart[event.productId] = it.copy(comment = event.comment
                                                    ?: "", isSynced = false, acceptsSubstitution = event.acceptsSubstitution)
                                        }
                                    }
                                    CLEAR -> {
                                        cart.clear()
                                        dao.writeSnapshotPrice(null)
                                        dao.writeDetailsPaniers(null)
                                    }
                                }
                            }
                            // Finally set the snapshot (if all elements are present)
                            syncedSnapshot.set(
                                    dao.snapshotPrice?.let { price ->
                                        dao.lastSnapshotDate?.let { date ->
                                            CartSnapshot(date, snapshotItems, price, dao.detailsPanier)
                                        }
                                    }
                            )

                        }
                    }
                }.toCompletable()
    }

    override fun updateSubstitution(product: Product, substitutable: Boolean, onSuccess: (() -> Unit)?): Item {
        val currentItem = cart[product.idProduit]
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true
        val currentComment = currentItem?.comment ?: ""
        val toComplete = mutableListOf<Completable>()
        if (currentSubstitution != substitutable) {
            toComplete += dao.insert(substitutionEvent(productId = product.idProduit,
                                                       privateData = product.privateData ?: "",
                                                       productJson = productConverter.toJson(product),
                                                       acceptsSubstitution = substitutable,
                                                       comment = currentComment,
                                                       date = System.currentTimeMillis()))
        }

        compositeDisposable += Completable.concat(toComplete)
                .subscribeOn(ItmSchedulers.computation())
                .subscribe({
                               onChange.onNext(Unit)
                               onSuccess?.invoke()
                           }, {
                               Timber.e(it)
                           })
        Item(product, currentCartItemQuantity, substitutable, false, comment = currentComment).let {
            cart[product.idProduit] = it
            return it
        }
    }

    override fun addProductToCart(product: Product, units: Int, onSuccess: (() -> Unit)?): Item {
        val currentItem = cart[product.idProduit]
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true
        val currentComment = currentItem?.comment ?: ""
        val toComplete = mutableListOf<Completable>()

        if (units != 0) {
            toComplete += dao.insert(quantityEvent(productId = product.idProduit,
                                                   privateData = product.privateData ?: "",
                                                   productJson = productConverter.toJson(product),
                                                   quantityDiff = units,
                                                   comment = currentComment,
                                                   date = System.currentTimeMillis()))
        }

        compositeDisposable += Completable.concat(toComplete)
                .subscribeOn(ItmSchedulers.computation())
                .subscribe({
                               onChange.onNext(Unit)
                               onSuccess?.invoke()
                           }, {
                               Timber.e(it)
                           })

        Item(product, units + currentCartItemQuantity, currentSubstitution, false, comment = currentComment).let {
            cart[product.idProduit] = it
            return it
        }
    }

    override fun deleteListOfProductsToCart(products: List<Product>): Completable {
        return Flowable.fromIterable(
                products
        ).flatMapCompletable {

            val currentItem = cart[it.idProduit]
            val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
            dao.insert(quantityEvent(productId = it.idProduit,
                                     privateData = it.privateData ?: "",
                                     quantityDiff = 0 - currentCartItemQuantity,
                                     comment = "",
                                     productJson = productConverter.toJson(it),
                                     date = System.currentTimeMillis()))
        }
                .subscribeOn(ItmSchedulers.computation())

    }

    override fun addOrUpdateComment(product: Product, comment: String): Item {
        val toComplete = mutableListOf<Completable>()
        val currentItem = cart[product.idProduit]
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true


        toComplete += dao.insert(commentEvent(
                productId = product.idProduit,
                privateData = product.privateData ?: "",
                productJson = productConverter.toJson(product),
                acceptsSubstitution = cart[product.idProduit]?.acceptsSubstitution ?: true,
                comment = comment,
                date = System.currentTimeMillis()))
        compositeDisposable += Completable.concat(toComplete)
                .subscribeOn(ItmSchedulers.computation())
                .subscribe({ onChange.onNext(Unit) }, {
                    Timber.e(it)
                })
        Item(product, currentCartItemQuantity, currentSubstitution, false, comment = comment).let {
            cart[product.idProduit] = it
            return it
        }
    }


    override operator fun get(ean13: String): Item? = cart[ean13]?.let { if (it.quantityIncrementCount != 0) it else null }

    override fun getAll(): Collection<Item> = cart.values.filter { it.quantityIncrementCount != 0 }

    override fun delete(ean13: String) {
        cart[ean13]?.let {
            addProductToCart(it.product, -it.quantityIncrementCount)
        }
    }

    override fun getElementsForSync(): Single<ElementsForSync> {
        return dao.getAllEvents()
                .subscribeOn(ItmSchedulers.computation())
                .map { daoEvents ->
                    val (snapshotDaoEvents, otherEvents) = daoEvents.partition { it.type == SNAPSHOT }
                    val snapshot: CartSnapshot? = dao.lastSnapshotDate?.let { date ->
                        dao.snapshotPrice?.let { price ->
                            CartSnapshot(date, snapshotDaoEvents.map { it.toItem() }, price, dao.detailsPanier)
                        }
                    }
                    val cartEvents = otherEvents.map { it.toCartEvent() }

                    ElementsForSync(snapshot, cartEvents)
                }
    }

    override fun setSnapshotAfterSync(validatedItems: List<CartEvent>, synchronizedItems: SynchronizedItems, isUserConnected: Boolean) {
        val (newEvents, lastSnapshotDate, isSubstitutable, snapshotPrice, detailsPanier: DetailsPaniers?) = when (synchronizedItems) {
            is Empty -> tuple(emptyList<DaoCartEvent>(),
                              null,
                              false,
                              null,
                              null)
            is FilledSynchronizedItems -> tuple(synchronizedItems.items.map { it.toSnapshotEvent(synchronizedItems.lastSynchronizedDateTime) },
                                                synchronizedItems.lastSynchronizedDateTime,
                                                synchronizedItems.acceptsSubstitution,
                                                synchronizedItems.amount,
                                                synchronizedItems.detailPaniers
            )
        }

        compositeDisposable += dao
                .replaceSnapshot(validatedEventIds = validatedItems.map { it.id },
                                 newEvents = newEvents,
                                 lastSnapshotDate = lastSnapshotDate,
                                 substitutionStatus = isSubstitutable,
                                 snapshotPrice = snapshotPrice,
                                 isUserConnected = isUserConnected,
                                 detailsPaniers = detailsPanier)
                .andThen(reloadDataCompletable(isUserConnected))
                .doOnComplete { onChange.onNext(Unit) }
                .subscribeOn(ItmSchedulers.computation())
                .subscribe({}, {
                    Timber.e(it)
                })
    }

    override fun setSnapshotAfterSyncBlocking(validatedItems: List<CartEvent>, synchronizedItems: SynchronizedItems, isUserConnected: Boolean): Completable {

        val (newEvents, lastSnapshotDate, isSubstitutable, snapshotPrice, detailsPanier: DetailsPaniers?) = when (synchronizedItems) {
            is Empty -> tuple(emptyList<DaoCartEvent>(),
                              null,
                              false,
                              null,
                              null)
            is FilledSynchronizedItems -> tuple(synchronizedItems.items.map { it.toSnapshotEvent(synchronizedItems.lastSynchronizedDateTime) },
                                                synchronizedItems.lastSynchronizedDateTime,
                                                synchronizedItems.acceptsSubstitution,
                                                synchronizedItems.amount,
                                                synchronizedItems.detailPaniers)
        }

        return dao
                .replaceSnapshot(validatedEventIds = validatedItems.map { it.id },
                                 newEvents = newEvents,
                                 lastSnapshotDate = lastSnapshotDate,
                                 substitutionStatus = isSubstitutable,
                                 snapshotPrice = snapshotPrice,
                                 detailsPaniers = detailsPanier,
                                 isUserConnected = isUserConnected
                )
                .andThen(reloadDataCompletable(isUserConnected))
                .doOnComplete { onChange.onNext(Unit) }
                .subscribeOn(ItmSchedulers.computation())
    }


    private fun Item.toSnapshotEvent(lastSynchronizedDateTime: ZonedDateTime) = snapshotEvent(
            productId = product.idProduit,
            privateData = product.privateData ?: "",
            productJson = productConverter.toJson(product),
            acceptsSubstitution = acceptsSubstitution,
            date = lastSynchronizedDateTime.toEpochMilli(),
            quantityDiff = quantityIncrementCount,
            amount = this.price,
            comment = this.comment ?: ""
    )

    /**
     * Drop the basket (on disconnect). Clear the database.
     */
    override fun drop(): Completable {
        return dao.clear()
                .subscribeOn(ItmSchedulers.computation())
                .doFinally {
                    cart.clear()
                    onChange.onNext(Unit)
                }
    }

    /**
     * Clear the basket (user action). Adds a CLEAR_BASKET event on the stack of events.
     */
    override fun clearBasket() {
        compositeDisposable += dao.insert(clearEvent(System.currentTimeMillis()))
                .subscribeOn(ItmSchedulers.computation())
                .doFinally {
                    cart.clear()
                    onChange.onNext(Unit)
                }
                .subscribe({}, {
                    Timber.e(it)
                })
    }

    private fun generateAndStoreUUID(): String {
        return uuid.randomUUID().also {
            dao.cartId = it
        }
    }

}

private fun DaoCartEvent.toItem() = SnapshotItem(
        productId = productId,
        privateData = privateData,
        acceptSubstitution = acceptsSubstitution,
        quantity = quantityDiff,
        price = amount ?: 0.0,
        comment = comment ?: ""
)

private fun DaoCartEvent.toCartEvent() = CartEvent(
        id = id,
        productId = productId,
        productPrivateData = privateData,
        quantityDiff = quantityDiff,
        acceptsSubstitution = acceptsSubstitution,
        needsValorization = false,
        date = date.toZonedDateTime(),
        type = type.toDao(),
        comment = comment ?: "")

private fun DaoCartEventType.toDao(): CartEventType = when (this) {
    SNAPSHOT, QUANTITY -> CartEventType.QUANTITY
    SUBSTITUTION -> CartEventType.SUBSTITUTION
    COMMENT -> CartEventType.COMMENT
    CLEAR -> CartEventType.CLEAR
}
