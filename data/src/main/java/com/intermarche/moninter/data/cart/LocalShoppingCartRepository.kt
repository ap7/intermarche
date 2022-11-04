package com.intermarche.moninter.data.cart

import android.annotation.SuppressLint
import com.intermarche.moninter.data.cart.DaoCartEventType.CART_SUBSTITUTION
import com.intermarche.moninter.data.cart.DaoCartEventType.COMMENT
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY_MKP
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.data.network.cart.CartApi
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.CatalogType.PDV
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.getChosenOffer
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.runSuspendCatching
import com.intermarche.moninter.utils.some
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toZonedDateTime
import com.intermarche.moninter.utils.tuple
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class LocalShoppingCartRepository(
    private val dao: LocalShoppingCartDao,
    private val productConverter: ProductToDatabaseEntityConverter,
    var isUserConnectedInit: Boolean,
    private val onlinePreferences: OnlinePreferences,
    private val cartApi: CartApi,
    private val exceptionReporter: ExceptionReporter,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ShoppingCartRepository {
    companion object {
        private const val DEFAULT_ACCEPT_SUBSTITUTION = true
    }

    // <SellerId, Map<itemId, produit>>
    private val cart: ConcurrentMap<String, ConcurrentMap<String, Item>> =
        ConcurrentHashMap()

    private val onChange = PublishSubject.create<Optional<SynchronizedItems>>()
    private var lastStateOfUser = isUserConnectedInit
    private var firstInit = true

    /**
     * Subscribe to this observable to be notified when data changed
     */
    override val changes: PublishSubject<Optional<SynchronizedItems>> = onChange

    override val addToCartEvent = MutableSharedFlow<Pair<Product, Int>>()

    /**
     * Reference to a snapshot
     */
    private val syncedSnapshot = AtomicReference<CartSnapshot>(null)

    override val snapshot: CartSnapshot?
        get() = syncedSnapshot.get()

    override val cartId: String
        get() = dao.cartId ?: kotlin.run {
            val anonymousCartId = generateAnonymousCartId()
            dao.cartId = anonymousCartId
            return@run anonymousCartId
        }

    override val serverCartId: String? get() = dao.serverCartId

    override val isAnonymousCartEnabled: Boolean by lazy {
        FeatureFlippingConfig.isAnonymousCartEnabled()
    }

    override val isPresentAlcoholProduct: Boolean
        get() = dao.isAlcoholPresentProduct

    override var cartSubstitution: Boolean = true
        private set

    override val lotListProducts: MutableList<SynchronizedItems.LotProductItem> = mutableListOf()

    private fun generateAnonymousCartId(): String {
        val currentDate = Calendar.getInstance().time
        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZZZZZ", countryLocale)
        return "Anonymous -${simpleDateFormat.format(currentDate)}"
    }

    // Store during session the error, to show it on cart screen.
    private val productsSeenInExceededQuantities = mutableListOf<Item>()

    private fun saveExceededQuantities(products: Collection<Item>) {
        if (products.isNotEmpty()) {
            val productsIds = productsSeenInExceededQuantities.map { it.product.itemId }.toSet()
            productsSeenInExceededQuantities.addAll(
                products.filterNot { it.product.itemId in productsIds }
            )
        }
    }

    override fun popExceededQuantities(): List<Item> {
        val res = productsSeenInExceededQuantities.toList()
        productsSeenInExceededQuantities.clear()
        return res
    }

    /* *********************************************
     * Internal
     * *********************************************/

    init {
        reloadDataCompletable().subscribe({}, {
            Timber.e(it)
        })
    }

    @Suppress("LongMethod", "ComplexMethod")
    private fun reloadDataCompletable(
        isPersistedCart: Boolean = (isUserConnectedInit || isAnonymousCartEnabled),
        synchronizedItems: SynchronizedItems? = null
    ): Completable {
        return dao.getAllEvents()
            .subscribeOn(ItmSchedulers.computation())
            .map { events ->
                if (isPersistedCart || firstInit) {
                    firstInit = false
                    synchronized(cart) {
                        cart.clear()
                        val snapshotItems = mutableListOf<SnapshotItem>()
                        cartSubstitution = (synchronizedItems as? FilledSynchronizedItems)?.carts
                            ?.firstOrNull { it.cartType == SynchronizedItems.CartType.PDV }
                            ?.acceptsSubstitution ?: DEFAULT_ACCEPT_SUBSTITUTION
                        events.forEach { event ->
                            when (event.type) {
                                SNAPSHOT -> {
                                    val product = productConverter.fromJson(event.productJson)
                                    if (product.isMarketPlace) {
                                        product.getChosenOffer(product.marketPlace?.offerId)?.let {
                                            product.marketPlace?.seller?.id?.let { sellerId ->
                                                product.itemId?.let { itemId ->
                                                    cart.putElement(
                                                        sellerId,
                                                        itemId,
                                                        Item(
                                                            product = productConverter.fromJson(
                                                                event.productJson
                                                            ),
                                                            quantityIncrementCount = event.quantityDiff,
                                                            offerId = it.offerId,
                                                            acceptsSubstitution = false,
                                                            isSynced = true,
                                                            price = event.amount
                                                                ?: (
                                                                    it.price
                                                                        ?: 0.0
                                                                    ) * event.quantityDiff,
                                                            comment = "",
                                                            seller = CartSeller(
                                                                sellerId,
                                                                product.marketPlace?.seller?.name
                                                            )
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        event.itemId?.let { itemId ->
                                            cart.putElement(
                                                ITM_SELLER_ID,
                                                itemId,
                                                event.amount?.let { serverPrice ->
                                                    Item(
                                                        product = product,
                                                        quantityIncrementCount = event.quantityDiff,
                                                        acceptsSubstitution = event.acceptsSubstitution,
                                                        price = serverPrice,
                                                        isSynced = true,
                                                        comment = event.comment ?: "",
                                                        seller = itmSeller
                                                    )
                                                } ?: Item(
                                                    product = product,
                                                    quantityIncrementCount = event.quantityDiff,
                                                    acceptsSubstitution = event.acceptsSubstitution,
                                                    isSynced = true,
                                                    comment = event.comment ?: "",
                                                    seller = itmSeller
                                                )
                                            )
                                        }
                                    }
                                    snapshotItems.add(event.toItem(product.marketPlace))
                                }
                                QUANTITY -> {
                                    if (event.catalog == PDV) {
                                        val existing = cart[ITM_SELLER_ID]?.get(event.itemId)
                                        val currentQuantity = existing?.quantityIncrementCount
                                            ?: 0

                                        val product = existing?.product
                                            ?: productConverter.fromJson(event.productJson)

                                        val newItem = Item(
                                            product = product,
                                            quantityIncrementCount = event.quantityDiff + currentQuantity,
                                            acceptsSubstitution = existing?.acceptsSubstitution
                                                ?: true,
                                            isSynced = false,
                                            comment = event.comment ?: "",
                                            seller = itmSeller
                                        )

                                        event.itemId?.let { itemId ->
                                            cart.putElement(ITM_SELLER_ID, itemId, newItem)
                                        }
                                    } else {
                                        val existing = cart[event.sellerId]?.get(event.itemId)
                                        val product = existing?.product
                                            ?: productConverter.fromJson(event.productJson)
                                        val currentQuantity = existing?.quantityIncrementCount
                                            ?: 0
                                        event.sellerId?.let {
                                            val chosenOffer = product.getChosenOffer(event.offerId)
                                            chosenOffer?.itemId?.let { itemId ->
                                                cart.putElement(
                                                    it,
                                                    itemId,
                                                    Item(
                                                        product = product,
                                                        offerId = event.offerId,
                                                        quantityIncrementCount = event.quantityDiff + currentQuantity,
                                                        acceptsSubstitution = false,
                                                        comment = "",
                                                        price = chosenOffer.price,
                                                        isSynced = false,
                                                        seller = CartSeller(
                                                            it,
                                                            chosenOffer.seller?.name
                                                        )
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                                SUBSTITUTION -> {
                                    cart[ITM_SELLER_ID]?.get(event.itemId)?.let { existing ->
                                        event.itemId?.let { itemId ->
                                            cart.putElement(
                                                ITM_SELLER_ID,
                                                itemId,
                                                existing.copy(
                                                    acceptsSubstitution = event.acceptsSubstitution,
                                                    isSynced = false,
                                                    comment = event.comment
                                                        ?: ""
                                                )
                                            )
                                        }
                                    }
                                }
                                COMMENT -> {
                                    cart[ITM_SELLER_ID]?.get(event.itemId)?.let {
                                        event.itemId?.let { itemId ->
                                            cart.putElement(
                                                ITM_SELLER_ID,
                                                itemId,
                                                it.copy(
                                                    comment = event.comment
                                                        ?: "",
                                                    isSynced = false,
                                                    acceptsSubstitution = event.acceptsSubstitution
                                                )
                                            )
                                        }
                                    }
                                }

                                DaoCartEventType.QUANTITY_MKP -> Timber.e("should not happen in V2")
                                DaoCartEventType.CART_SUBSTITUTION -> {
                                    cartSubstitution = event.acceptsSubstitution
                                }
                            }
                        }
                        // Finally set the snapshot (if all elements are present)
                        syncedSnapshot.set(
                            dao.snapshotPrice?.let { price ->
                                dao.lastSnapshotDate?.let { date ->
                                    CartSnapshot(
                                        date,
                                        snapshotItems,
                                        cartSubstitution,
                                        if (price < 0) 0.0 else price,
                                        dao.detailsPanier
                                    )
                                }
                            }
                        )
                    }
                } else if (!isPersistedCart) {
                    synchronizedItems?.let {
                        syncedSnapshot.set(null)
                        cart.clear()
                        if (it is FilledSynchronizedItems) {
                            cartSubstitution = it.carts?.firstOrNull {
                                it.cartType == SynchronizedItems.CartType.PDV
                            }?.acceptsSubstitution ?: DEFAULT_ACCEPT_SUBSTITUTION
                            it.carts?.map { syncedCart ->
                                if (syncedCart.cartType == SynchronizedItems.CartType.PDV) {
                                    syncedCart.items.map {
                                        it.product.itemId?.let { itemId ->
                                            cart.putElement(ITM_SELLER_ID, itemId, it)
                                        }
                                    }
                                } else {
                                    syncedCart.items.map { item ->
                                        item.product.marketPlace?.seller?.id?.let { sellerId ->
                                            item.product.itemId?.let { itemId ->
                                                cart.putElement(
                                                    sellerId,
                                                    itemId,
                                                    item.copy(
                                                        offerId = item.product.marketPlace?.offerId
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }.ignoreElement()
    }

    @SuppressLint("CheckResult")
    override fun updateCartSubstitution(
        hasUserAcceptSubstitution: Boolean,
        onSuccess: (() -> Unit)?
    ) {
        dao.insert(
            substitutionCartEvent(
                date = System.currentTimeMillis(),
                hasUserAcceptSubstitution
            )
        )
            .subscribeOn(ItmSchedulers.computation())
            .subscribe({
                onChange.onNext(empty())
                onSuccess?.invoke()
            }, {
                Timber.e(it)
            })
    }

    @SuppressLint("CheckResult")
    override fun updateSubstitution(
        product: Product,
        substitutable: Boolean,
        onSuccess: (() -> Unit)?
    ): Item {
        val currentItem = cart[ITM_SELLER_ID]?.get(product.itemId)
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentComment = currentItem?.comment ?: ""
        val toComplete = mutableListOf<Completable>()
        toComplete += dao.insert(
            substitutionEvent(
                productId = product.idProduit,
                privateData = product.privateData ?: "",
                productJson = productConverter.toJson(product),
                acceptsSubstitution = substitutable,
                comment = currentComment,
                date = System.currentTimeMillis(),
                itemId = product.itemId,
                itemParentId = product.itemParentId,
                catalog = product.toCatalogType()
            )
        )
        Completable.concat(toComplete)
            .subscribeOn(ItmSchedulers.computation())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                onChange.onNext(empty())
                onSuccess?.invoke()
            }, {
                Timber.e(it)
            })
        Item(product, currentCartItemQuantity, substitutable, false, comment = currentComment).let {
            it.product.itemId?.let { itemId ->
                cart.putElement(ITM_SELLER_ID, itemId, it.copy(seller = itmSeller))
            }
            return it
        }
    }

    @SuppressLint("CheckResult")
    override fun addProductToCart(product: Product, units: Int, onSuccess: (() -> Unit)?): Item {
        val currentItem = cart[ITM_SELLER_ID]?.get(product.itemId)
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true
        val currentComment = currentItem?.comment ?: ""
        val toComplete = mutableListOf<Completable>()

        if (units != 0) {
            val event = quantityEvent(
                productId = product.idProduit,
                privateData = product.privateData ?: "",
                productJson = productConverter.toJson(product),
                quantityDiff = units,
                comment = currentComment,
                date = System.currentTimeMillis(),
                itemId = product.itemId,
                itemParentId = product.itemParentId,
                catalog = product.toCatalogType(),
                sellerId = ITM_SELLER_ID,
                lastQuantity = currentCartItemQuantity
            )
            toComplete += mergeQuantityEvent(event)
        }

        Completable.concat(toComplete)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                onChange.onNext(empty())
                onSuccess?.invoke()
            }, {
                Timber.e(it)
            })

        Item(
            product,
            units + currentCartItemQuantity,
            currentSubstitution,
            false,
            comment = currentComment
        ).let {
            it.product.itemId?.let { itemId ->
                cart.putElement(ITM_SELLER_ID, itemId, it.copy(seller = itmSeller))
            }
            return it
        }
    }

    override fun addMkpProductToCart(
        product: Product,
        offerId: String,
        quantityDiff: Int,
        onSuccess: (() -> Unit)?,
        isUserConnected: Boolean
    ): Item {
        val chosenOffer = product.marketPlace?.offers?.firstOrNull { it.offerId == offerId }
        val currentItem = chosenOffer?.seller?.id?.takeUnless {
            chosenOffer.itemId.isNullOrBlank()
        }?.let {
            cart[it]?.get(chosenOffer.itemId)
        }
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0

        val toComplete = mutableListOf<Completable>()

        if (quantityDiff != 0) {
            val cartEvent = quantityEvent(
                productId = product.idProduit,
                quantityDiff = quantityDiff,
                date = System.currentTimeMillis(),
                privateData = "",
                productJson = "",
                itemId = chosenOffer?.itemId,
                itemParentId = chosenOffer?.itemParentId,
                catalog = product.toCatalogType(),
                sellerId = chosenOffer?.seller?.id,
                lastQuantity = currentCartItemQuantity
            )
            toComplete += mergeQuantityEvent(cartEvent)
        }

        dao.writeDetailsPaniers(null)
        Completable.concat(toComplete)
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
        offer?.price?.let {
            price = it * globalQuantity
        }

        Item(
            product,
            quantityDiff + currentCartItemQuantity,
            false,
            false,
            comment = "",
            offerId = offerId,
            price = price
        ).let {
            chosenOffer?.seller?.id?.takeUnless { chosenOffer.itemId.isNullOrBlank() }
                ?.let { sellerId ->
                    cart.putElement(
                        sellerId,
                        chosenOffer.itemId!!,
                        it.copy(
                            seller = CartSeller(
                                sellerId,
                                chosenOffer.seller?.name
                            )
                        )
                    )
                } ?: exceptionReporter.reportException(MkpMalFormedDataException(product))
            return it
        }
    }

    // Merge the new Quantity event with current one in the dao if present
    private fun mergeQuantityEvent(event: DaoCartEvent): Completable {
        return event.sellerId?.let { sellerId ->
            dao.getSellerQuantityEvents(sellerId)
                .flatMapCompletable {
                    if (it.isEmpty()) {
                        // No old event => insert new one
                        dao.insert(event)
                    } else it.lastOrNull { it.itemId == event.itemId }?.let { oldEvent ->
                        // update old event with the new one
                        val mergedEvent = event.copy(
                            quantityDiff = event.quantityDiff + oldEvent.quantityDiff,
                            lastQuantity = oldEvent.lastQuantity,
                            id = oldEvent.id
                        )
                        dao.updateEvent(mergedEvent)
                    } ?: dao.insert(event)
                }
        } ?: dao.insert(event)
    }

    @SuppressLint("CheckResult")
    override fun addOrUpdateComment(product: Product, comment: String): Item {
        val toComplete = mutableListOf<Completable>()
        val currentItem = cart[ITM_SELLER_ID]?.get(product.itemId)
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true

        toComplete += dao.insert(
            commentEvent(
                productId = product.idProduit,
                privateData = product.privateData ?: "",
                productJson = productConverter.toJson(product),
                acceptsSubstitution = currentSubstitution,
                comment = comment,
                date = System.currentTimeMillis(),
                itemId = product.itemId,
                itemParentId = product.itemParentId,
                catalog = product.toCatalogType()
            )
        )
        Completable.concat(toComplete)
            .subscribeOn(ItmSchedulers.computation())
            .subscribe({ onChange.onNext(empty()) }, {
                Timber.e(it)
            })
        Item(product, currentCartItemQuantity, currentSubstitution, false, comment = comment).let {
            it.product.itemId?.let { itemId ->
                cart.putElement(ITM_SELLER_ID, itemId, it.copy(seller = itmSeller))
            }
            return it
        }
    }

    override fun get(idProduct: String, offerId: String?): Item? {
        val item = getItemInCart(idProduct)
        return item?.let {
            if (it.quantityIncrementCount != 0) it else null
        }
    }

    private fun getItemInCart(itemId: String) = cart.values.firstOrNull {
        it[itemId] != null
    }?.get(itemId)

    override fun getAll(cartType: CartType): Collection<Item> {
        return getItemsWithCartType(cartType)
    }

    private fun getItemsWithCartType(cartType: CartType): Collection<Item> {
        val collection: MutableCollection<Item> = mutableListOf()
        when (cartType) {
            MKP -> cart.keys.filter { it != ITM_SELLER_ID }
                .map {
                    cart[it]?.values?.let { items ->
                        collection.addAll(
                            items.filter { it.quantityIncrementCount != 0 }
                        )
                    }
                }
            ITM -> cart[ITM_SELLER_ID]?.values?.filter { it.quantityIncrementCount != 0 }
                ?.toCollection(collection)
            ALL -> getAllCartItems().values.map { itemsPerSeller ->
                collection.addAll(
                    itemsPerSeller.filter { it.quantityIncrementCount != 0 }
                )
            }
        }
        return collection
    }

    // map of <Seller, listOfItems>
    override fun getAllCartItems(): MutableMap<CartSeller, List<Item>> {
        val itemsMap = mutableMapOf<CartSeller, List<Item>>()
        cart.keys.map { sellerId ->
            val seller =
                if (sellerId == ITM_SELLER_ID) itmSeller else cart[sellerId]?.values?.firstOrNull()?.seller
            seller?.let {
                itemsMap.put(
                    it,
                    cart[sellerId]?.values?.filter { it.quantityIncrementCount != 0 }?.toList()
                        ?: emptyList()
                )
            }
        }
        return itemsMap
    }

    override fun delete(productId: String, offerId: String?, onSuccess: (() -> Unit)?) {
        val currentItem =
            getItemsWithCartType(ALL).firstOrNull { it.product.getIdProduct(offerId) == productId }
        currentItem?.let { item ->
            offerId?.let {
                addMkpProductToCart(
                    item.product,
                    quantityDiff = -item.quantityIncrementCount,
                    offerId = offerId,
                    onSuccess = onSuccess,
                    isUserConnected = isUserConnectedInit
                )
            } ?: addProductToCart(item.product, -item.quantityIncrementCount, onSuccess)
        }
    }

    override suspend fun getCartsEvents(): List<CartEvent> = withContext(backgroundDispatcher) {
        dao.getUpdateEvents().map { it.toCartEvent() }
    }

    override suspend fun getCartsSnapshot(): CartSnapshot? = withContext(backgroundDispatcher) {
        val lastSyncDate = dao.lastSnapshotDate
        val price = dao.snapshotPrice

        if (lastSyncDate != null && price != null) {
            CartSnapshot(
                lastSyncDate = lastSyncDate,
                syncedItems = dao.getSnapshotEvents().map {
                    val product = productConverter.fromJson(it.productJson)
                    it.toItem(product.marketPlace)
                },
                acceptSubstitution = dao.substitutable,
                price = price,
                detailsPaniers = dao.detailsPanier
            )
        } else null
    }

    @SuppressLint("CheckResult")
    override fun getElementsForSync(isAlreadyPersistedCart: Boolean): Single<ElementsForSync> {
        return dao.getAllEvents()
            .subscribeOn(ItmSchedulers.computation())
            .map { daoEvents ->
                val (snapshotDaoEvents, otherEvents) = daoEvents.partition { it.type == SNAPSHOT }
                var snapshot: CartSnapshot? = null
                if (lastStateOfUser == isAlreadyPersistedCart) {
                    snapshot = dao.lastSnapshotDate?.let { date ->
                        dao.snapshotPrice?.let { price ->
                            CartSnapshot(
                                date,
                                snapshotDaoEvents.map {
                                    val product = productConverter.fromJson(it.productJson)
                                    it.toItem(product.marketPlace)
                                },
                                acceptSubstitution = dao.substitutable,
                                price,
                                dao.detailsPanier
                            )
                        }
                    }
                }
                lastStateOfUser = isAlreadyPersistedCart
                val cartEvents = otherEvents.map { it.toCartEvent() }

                ElementsForSync(snapshot, cartEvents)
            }
    }

    override suspend fun updateCartsSnapshot(
        validatedItems: List<CartEvent>,
        synchronizedItems: FilledSynchronizedItems,
        cartId: String?
    ): Result<Unit> = withContext(backgroundDispatcher) {
        runSuspendCatching {
            synchronizedItems.conflict?.exceededQuantities?.let(::saveExceededQuantities)
            dao.replaceSnapshot(
                validatedEventIds = validatedItems.map { it.id },
                newEvents = getNewSnapshotEvents(synchronizedItems),
                lastSnapshotDate = synchronizedItems.lastSynchronizedDateTime,
                substitutionStatus = synchronizedItems.acceptsSubstitution,
                snapshotPrice = synchronizedItems.amount,
                isPersistedCart = true,
                detailsPaniers = synchronizedItems.detailPaniers,
                cartId = cartId,
                isPresentAlcoholProduct = synchronizedItems.isPresentAlcoholProduct
            ).andThen(reloadDataCompletable(true, synchronizedItems)).await()
            onChange.onNext(some(synchronizedItems))
        }
    }

    override suspend fun clearCartsSnapshot(): Result<Unit> = withContext(backgroundDispatcher) {
        runSuspendCatching {
            popExceededQuantities()

            dao.replaceSnapshot(
                validatedEventIds = emptyList(),
                newEvents = emptyList(),
                lastSnapshotDate = null,
                substitutionStatus = true,
                snapshotPrice = null,
                isPersistedCart = true,
                detailsPaniers = null,
                cartId = null,
                isPresentAlcoholProduct = false
            ).andThen(reloadDataCompletable(false, null)).await()
            onChange.onNext(some(Empty))
        }
    }

    override fun setSnapshotAfterSyncBlock(
        validatedItems: List<CartEvent>,
        synchronizedItems: SynchronizedItems,
        isPersistedCart: Boolean,
        cartId: String?
    ): Single<SynchronizedItems> {
        val (newEvents, lastSnapshotDate, isSubstitutable, snapshotPrice, detailsPanier: DetailsPaniers?, isPresentAlcoholProduct) = when (synchronizedItems) {
            is Empty -> tuple(
                emptyList<DaoCartEvent>(),
                null,
                false,
                null,
                null,
                false
            )
            is FilledSynchronizedItems -> {
                synchronizedItems.conflict?.exceededQuantities?.let(::saveExceededQuantities)

                val eventsV2 = getNewSnapshotEvents(synchronizedItems)
                tuple(
                    eventsV2,
                    synchronizedItems.lastSynchronizedDateTime,
                    synchronizedItems.acceptsSubstitution,
                    synchronizedItems.amount,
                    synchronizedItems.detailPaniers,
                    synchronizedItems.isPresentAlcoholProduct
                )
            }
        }

        return dao.replaceSnapshot(
            validatedEventIds = validatedItems.map { it.id },
            newEvents = newEvents,
            lastSnapshotDate = lastSnapshotDate,
            substitutionStatus = isSubstitutable,
            snapshotPrice = snapshotPrice,
            isPersistedCart = isPersistedCart,
            detailsPaniers = detailsPanier,
            cartId = cartId,
            isPresentAlcoholProduct = isPresentAlcoholProduct
        ).andThen(reloadDataCompletable(isPersistedCart, synchronizedItems))
            .toSingle {
                onChange.onNext(some(synchronizedItems))
                synchronizedItems
            }
            .subscribeOn(ItmSchedulers.computation())
    }

    private fun getNewSnapshotEvents(
        synchronizedItems: FilledSynchronizedItems
    ): List<DaoCartEvent> {
        val events = mutableListOf<DaoCartEvent>()
        synchronizedItems.carts?.map {
            it.items.map { item ->
                events.add(
                    item.toSnapshotEvent(
                        synchronizedItems.lastSynchronizedDateTime
                    )
                )
            }
        }
        return events
    }

    private fun Item.toSnapshotEvent(lastSynchronizedDateTime: ZonedDateTime) = snapshotEvent(
        productId = product.idProduit,
        privateData = product.privateData ?: "",
        productJson = productConverter.toJson(product),
        acceptsSubstitution = acceptsSubstitution,
        date = lastSynchronizedDateTime.toEpochMilli(),
        quantityDiff = quantityIncrementCount,
        amount = this.price,
        comment = this.comment ?: "",
        itemId = this.product.itemId,
        itemParentId = this.product.itemParentId,
        catalog = this.product.toCatalogType(),
        sellerId = this.product.marketPlace?.seller?.id ?: ITM_SELLER_ID
    )

    /**
     * Drop the basket (on disconnect). Clear the database.
     */
    override fun drop(): Completable {
        dao.cartId = generateAnonymousCartId()
        return dao.clear()
            .subscribeOn(ItmSchedulers.computation())
            .doFinally {
                cart.clear()
                onChange.onNext(empty())
            }
    }

    private var isDeleteRemoteCartOnNextSync: Boolean = false

    override fun markDeleteRemoteCartOnNextSync() {
        isDeleteRemoteCartOnNextSync = true
    }

    override fun popDeleteRemoteCartOnNextSync(): Boolean {
        val value = isDeleteRemoteCartOnNextSync
        isDeleteRemoteCartOnNextSync = false
        return value
    }

    private fun clearSellersLocalCarts(sellersIds: List<String>): Completable {
        return Completable.fromCallable {
            sellersIds.map { dao.removeSellerEvents(it) }
        }.subscribeOn(ItmSchedulers.io())
            .doFinally {
                sellersIds.map {
                    cart.remove(it)
                }
                onChange.onNext(empty())
            }
    }

    override fun clearSellersCarts(sellersIds: List<String>): Completable {
        return clearSellersLocalCarts(sellersIds)
            .doOnComplete { onlinePreferences.removeConsentAnimation() }
            .onErrorComplete()
    }

    /**
     * Clear the basket (user action). Adds a CLEAR_BASKET event with it's sellerId on the stack of events.
     */
    override fun clearSellerCart(isUserConnected: Boolean, sellerId: String): Completable {
        return if (!isUserConnected) {
            Completable.create { emitter ->
                dao.removeSellerEvents(sellerId)
                cart.remove(sellerId)
                onChange.onNext(empty())
                emitter.onComplete()
            }
                .subscribeOn(ItmSchedulers.computation())
        } else {
            clearOnlineCart(sellerId)
        }
    }

    private fun clearOnlineCart(sellerId: String): Completable {
        val accountId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return cartApi.clearSellerCart(accountId = accountId, sellerId = sellerId)
            .doOnComplete {
                dao.removeSellerEvents(sellerId)
                cart.remove(sellerId)
                onChange.onNext(empty())
            }
            .subscribeOn(ItmSchedulers.computation())
    }

    override fun getTotalItems(): Int {
        return getAllCartItems().values.flatMap {
            it.filter { item ->
                item.product.isAvailable && item.quantityIncrementCount > 0
            }
        }.count()
    }

    override fun isStillEventsToProcess(): Single<Boolean> {
        return dao.isStillEventsToProcess()
    }
}

private fun DaoCartEvent.toItem(marketPlace: ProductMarketPlace?) = SnapshotItem(
    productId = productId,
    privateData = privateData,
    acceptSubstitution = acceptsSubstitution,
    quantity = quantityDiff,
    price = amount ?: 0.0,
    comment = comment ?: "",
    offers = marketPlace?.offers ?: emptyList(),
    itemId = itemId,
    itemParentId = itemParentId,
    catalog = catalog,
    sellerId = sellerId,
    sellerName = marketPlace?.seller?.name ?: ITM_SELLER_NAME,
    productJson = productJson,
    modificationDate = date.toZonedDateTime()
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
    comment = comment ?: "",
    itemId = itemId,
    itemParentId = itemParentId,
    catalog = catalog,
    sellerId = sellerId,
    lastQuantity = lastQuantity
)

private fun DaoCartEventType.toDao(): CartEventType = when (this) {
    SNAPSHOT, QUANTITY -> CartEventType.QUANTITY
    SUBSTITUTION -> CartEventType.SUBSTITUTION
    COMMENT -> CartEventType.COMMENT
    QUANTITY_MKP -> CartEventType.QUANTITY_MKP
    CART_SUBSTITUTION -> CartEventType.CART_SUBSTITUTION
}

private fun Product.toCatalogType() = if (isMarketPlace) CatalogType.MKP else CatalogType.PDV

fun <A : Any, B : Any, C : Any> ConcurrentMap<A, ConcurrentMap<B, C>>.putElement(
    key1: A,
    key2: B,
    element: C
) {
    if (this.containsKey(key1)) this[key1]?.set(key2, element)
    else {
        this[key1] = ConcurrentHashMap<B, C>().apply {
            put(key2, element)
        }
    }
}

private val itmSeller = CartSeller(ITM_SELLER_ID, ITM_SELLER_NAME)

class MkpMalFormedDataException(product: Product?) : IllegalStateException(
    "Mkp product data consistency error: $product"
)
