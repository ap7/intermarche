package com.intermarche.moninter.data.cart

import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.COMMENT
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.data.util.UUIDWrapper
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY_MKP
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.some
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toZonedDateTime
import com.intermarche.moninter.utils.tuple
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference

class LocalShoppingCartRepository(private val dao: LocalShoppingCartDao,
                                  private val productConverter: ProductToDatabaseEntityConverter,
                                  private val uuid: UUIDWrapper = UUIDWrapper,
                                  var isUserConnectedInit: Boolean) : ShoppingCartRepository {

    private val compositeDisposable = CompositeDisposable()

    private val cart: MutableMap<String, Item> = ConcurrentHashMap()
    private val cartMkp: MutableMap<String, Item> = ConcurrentHashMap()

    private val onChange = PublishSubject.create<Optional<SynchronizedItems>>()
    private var lastStateOfUser = isUserConnectedInit
    private var firstInit = true
    /**
     * Subscribe to this observable to be notified when data changed
     */
    override val changes: PublishSubject<Optional<SynchronizedItems>> = onChange

    /**
     * Reference to a snapshot
     */
    private val syncedSnapshot = AtomicReference<CartSnapshot>(null)

    override val snapshot: CartSnapshot?
        get() = syncedSnapshot.get()

    override val cartId: String
        get() = dao.cartId ?: kotlin.run {
            val anonymousCartId = getAnonymousCartId()
            dao.cartId = anonymousCartId
            return@run anonymousCartId
        }

    private fun getAnonymousCartId(): String {
        val currentDate = Calendar.getInstance().time
        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZZZZZ", Locale.FRANCE)
        return "Anonymous -${simpleDateFormat.format(currentDate)}"
    }

    /* *********************************************
     * Internal
     * *********************************************/

    init {
        compositeDisposable += reloadDataCompletable().subscribe({}, {
            Timber.e(it)
        })

    }

    private fun reloadDataCompletable(isUserConnected: Boolean = isUserConnectedInit, synchronizedItems: SynchronizedItems? = null): Completable {
        return dao.getAllEvents()
                .subscribeOn(ItmSchedulers.computation())
                .map { events ->
                    if (isUserConnected || firstInit) {
                        firstInit = false
                        synchronized(cart) {
                            cart.clear()
                            cartMkp.clear()
                            val snapshotItems = mutableListOf<SnapshotItem>()
                            events.forEach { event ->
                                when (event.type) {
                                    SNAPSHOT -> {
                                        val product = productConverter.fromJson(event.productJson)
                                        if (product.marketPlace != null) {
                                            product.marketPlace?.offers?.forEach {
                                                cartMkp["${product.idProduit}.${it.offerId}"] = Item(product = productConverter.fromJson(event.productJson),
                                                                                                     quantityIncrementCount = it.quantity,
                                                                                                     offerId = it.offerId,
                                                                                                     acceptsSubstitution = false,
                                                                                                     isSynced = true,
                                                                                                     price = if (isUserConnected) {
                                                                                                         it.amount ?: it.price * it.quantity
                                                                                                     } else {
                                                                                                         it.price * it.quantity
                                                                                                     },
                                                                                                     comment = "")
                                            }
                                        } else {
                                            cart[event.productId] = event.amount?.let { serverPrice ->
                                                Item(product = productConverter.fromJson(event.productJson),
                                                     quantityIncrementCount = event.quantityDiff,
                                                     acceptsSubstitution = event.acceptsSubstitution,
                                                     price = serverPrice,
                                                     isSynced = true,
                                                     comment = event.comment ?: "")
                                            }
                                                    ?: Item(product = productConverter.fromJson(event.productJson),
                                                            quantityIncrementCount = event.quantityDiff,
                                                            acceptsSubstitution = event.acceptsSubstitution,
                                                            isSynced = true,
                                                            comment = event.comment ?: "")

                                        }
                                        snapshotItems.add(event.toItem(product.marketPlace?.offers))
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
                                    DaoCartEventType.QUANTITY_MKP -> {
                                        val existing = cartMkp["${event.productId}.${event.offerId}"]
                                        val product = existing?.product
                                                ?: productConverter.fromJson(event.productJson)

                                        cartMkp["${event.productId}.${event.offerId}"] = Item(
                                                product = product,
                                                offerId = event.offerId,
                                                quantityIncrementCount = event.quantityGlobal ?: 0,
                                                acceptsSubstitution = false,
                                                comment = "",
                                                price = product.offers?.firstOrNull {
                                                    it.offerId == event.offerId
                                                }?.price ?: 0.0,
                                                isSynced = false
                                        )

                                    }
                                }
                            }
                            // Finally set the snapshot (if all elements are present)
                            syncedSnapshot.set(
                                    dao.snapshotPrice?.let { price ->
                                        dao.lastSnapshotDate?.let { date ->
                                            CartSnapshot(date, snapshotItems, if (price < 0) 0.0 else price, dao.detailsPanier)
                                        }
                                    }
                            )

                        }
                    } else if (!isUserConnected) {
                        synchronizedItems?.let {
                            if (it is FilledSynchronizedItems) {
                                it.items.map { syncedItem ->
                                    cart[syncedItem.product.idProduit] = syncedItem
                                }
                            }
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
                               onChange.onNext(empty())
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
                               onChange.onNext(empty())
                               onSuccess?.invoke()
                           }, {
                               Timber.e(it)
                           })

        Item(product, units + currentCartItemQuantity, currentSubstitution, false, comment = currentComment).let {
            cart[product.idProduit] = it
            return it
        }
    }

    override fun addMkpProductToCart(product: Product, offerId: String, quantityDiff: Int, onSuccess: (() -> Unit)?, isUserConnected: Boolean): Item {
        val currentItem = cartMkp["${product.idProduit}.$offerId"]
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0

        val toComplete = mutableListOf<Completable>()

        if (quantityDiff != 0) {
            toComplete += dao.insert(quantityMkpEvent(productId = product.idProduit,
                                                      quantityDiff = quantityDiff,
                                                      quantityGlobal = quantityDiff + currentCartItemQuantity,
                                                      offerId = offerId,
                                                      date = System.currentTimeMillis()))
        }

        dao.writeDetailsPaniers(null)
        compositeDisposable += Completable.concat(toComplete)
                .subscribeOn(ItmSchedulers.computation())
                .subscribe({
                               onChange.onNext(empty())
                               onSuccess?.invoke()
                           }, {
                               Timber.e(it)
                           })
        val globalQuantity = quantityDiff + currentCartItemQuantity
        val offer = product.marketPlace?.offers?.firstOrNull {
            it.offerId == offerId
        } ?: product.offers?.firstOrNull {
            it.offerId == offerId
        }

        var price = product.initialPrice * globalQuantity
        if (isUserConnected) {
            offer?.price?.let {
                if (it != 0.0) {
                    price = it * globalQuantity
                } else {
                    offer.amount?.let {
                        price = it * globalQuantity
                    } ?: 0.0
                }
            } ?: offer?.amount?.let {
                price = it * globalQuantity
            } ?: 0.0
        } else {
            offer?.amount?.let {
                price = it * globalQuantity
            }
        }

        Item(product, quantityDiff + currentCartItemQuantity, false, false, comment = "", offerId = offerId, price = price).let {
            cartMkp["${product.idProduit}.$offerId"] = it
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
                .subscribe({ onChange.onNext(empty()) }, {
                    Timber.e(it)
                })
        Item(product, currentCartItemQuantity, currentSubstitution, false, comment = comment).let {
            cart[product.idProduit] = it
            return it
        }
    }


    override operator fun get(ean13: String): Item? =
            cart[ean13]?.let {
                if (it.quantityIncrementCount != 0) it else null
            }

    override fun get(idProduct: String, offerId: String): Item? {
        return cartMkp["$idProduct.$offerId"]?.let {
            if (it.quantityIncrementCount != 0) it else null
        }
    }

    override fun getAll(cartType: CartType): Collection<Item> = when (cartType) {
        MKP -> cartMkp.values.filter { it.quantityIncrementCount != 0 }
        ITM -> cart.values.filter { it.quantityIncrementCount != 0 }
        ALL -> {
            val collection: MutableCollection<Item> = mutableListOf()
            collection.addAll(cart.values.filter { it.quantityIncrementCount != 0 })
            collection.addAll(cartMkp.values.filter { it.quantityIncrementCount != 0 })
            collection
        }
    }


    override fun delete(productId: String, offerId: String?, onSuccess: (() -> Unit)?) {
        if (offerId != null) {
            cartMkp["$productId.$offerId"]?.let {
                addMkpProductToCart(it.product, quantityDiff = -it.quantityIncrementCount, offerId = offerId
                        ?: "", onSuccess = onSuccess, isUserConnected = isUserConnectedInit)
            }
        } else {
            cart[productId]?.let {
                addProductToCart(it.product, -it.quantityIncrementCount, onSuccess)
            }
        }
    }

    override fun getElementsForSync(isUserConnected: Boolean): Single<ElementsForSync> {
        return dao.getAllEvents()
                .subscribeOn(ItmSchedulers.computation())
                .map { daoEvents ->
                    val (snapshotDaoEvents, otherEvents) = daoEvents.partition { it.type == SNAPSHOT }
                    var snapshot: CartSnapshot? = null
                    if (lastStateOfUser == isUserConnected) {
                        snapshot = dao.lastSnapshotDate?.let { date ->
                            dao.snapshotPrice?.let { price ->
                                CartSnapshot(date, snapshotDaoEvents.filter {
                                    !it.productId.contains("-")
                                }.map { it.toItem(null) }, price, dao.detailsPanier)
                            }
                        }
                    }
                    lastStateOfUser = isUserConnected
                    val cartEvents = otherEvents.map { it.toCartEvent() }

                    ElementsForSync(snapshot, cartEvents)
                }
    }

    override fun setSnapshotAfterSync(validatedItems: List<CartEvent>, synchronizedItems: SynchronizedItems, isUserConnected: Boolean, cartId: String?) {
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
                                 detailsPaniers = detailsPanier,
                                 cartId = cartId)
                .andThen(reloadDataCompletable(isUserConnected, synchronizedItems))
                .doOnComplete { onChange.onNext(some(synchronizedItems)) }
                .subscribeOn(ItmSchedulers.computation())
                .subscribe({}, {
                    Timber.e(it)
                })
    }

    override fun setSnapshotAfterSyncBlocking(validatedItems: List<CartEvent>, synchronizedItems: SynchronizedItems, isUserConnected: Boolean, cartId: String?): Completable {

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
                                 isUserConnected = isUserConnected,
                                 cartId = cartId
                )
                .andThen(reloadDataCompletable(isUserConnected, synchronizedItems))
                .doOnComplete { onChange.onNext(some(synchronizedItems)) }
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
    override fun drop(cartType: CartType): Completable {
        dao.cartId = getAnonymousCartId()
        return dao.clear()
                .subscribeOn(ItmSchedulers.computation())
                .doFinally {
                    when (cartType) {
                        MKP -> cartMkp.clear()
                        ITM -> cart.clear()
                        ALL -> {
                            cartMkp.clear()
                            cart.clear()
                        }
                    }
                    onChange.onNext(empty())
                }
    }

    /**
     * Clear the basket (user action). Adds a CLEAR_BASKET event on the stack of events.
     */
    override fun clearBasketItm(isUserConnected: Boolean) {
        compositeDisposable += dao.insert(clearEvent(System.currentTimeMillis()))
                .subscribeOn(ItmSchedulers.computation())
                .doFinally {
                    if (!isUserConnected) {
                        dao.removeQuantityEvents()
                    }
                    cart.clear()
                    onChange.onNext(empty())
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

    override fun getTotalItems(): Int {
        return cart.filter { it.value.product.isAvailable && it.value.quantityIncrementCount > 0 }.count() + cartMkp.filter { it.value.product.isAvailable && it.value.quantityIncrementCount > 0 }.count()
    }

}

private fun DaoCartEvent.toItem(offers: List<SimilarOffer>?) = SnapshotItem(
        productId = productId,
        privateData = privateData,
        acceptSubstitution = acceptsSubstitution,
        quantity = quantityDiff,
        price = amount ?: 0.0,
        comment = comment ?: "",
        offers = offers ?: emptyList()
)

private fun DaoCartEvent.toCartEvent() = CartEvent(
        id = id,
        productId = productId,
        productPrivateData = privateData,
        quantityDiff = quantityDiff,
        acceptsSubstitution = acceptsSubstitution,
        needsValorization = false,
        offerId = offerId,
        quantityCount = quantityGlobal,
        date = date.toZonedDateTime(),
        type = type.toDao(),
        comment = comment ?: "")

private fun DaoCartEventType.toDao(): CartEventType = when (this) {
    SNAPSHOT, QUANTITY -> CartEventType.QUANTITY
    SUBSTITUTION -> CartEventType.SUBSTITUTION
    COMMENT -> CartEventType.COMMENT
    CLEAR -> CartEventType.CLEAR
    DaoCartEventType.QUANTITY_MKP -> QUANTITY_MKP
}
