package com.intermarche.moninter.data.cart

import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.COMMENT
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.data.network.cart.newcart.CartApi
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import com.intermarche.moninter.domain.cart.CartEventType.CART_SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY_MKP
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
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.some
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toZonedDateTime
import com.intermarche.moninter.utils.tuple
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.PublishSubject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class LocalShoppingCartRepository(
    private val dao: LocalShoppingCartDao,
    private val productConverter: ProductToDatabaseEntityConverter,
    var isUserConnectedInit: Boolean,
    private val onlinePreferences: OnlinePreferences,
    private val cartApi: CartApi,
    private val exceptionReporter: ExceptionReporter
) : ShoppingCartRepository {

    private val compositeDisposable = CompositeDisposable()

    private val cart: MutableMap<String, Item> = ConcurrentHashMap()
    private val cartMkp: MutableMap<String, Item> = ConcurrentHashMap()

    // New cart V2
    // <SellerId, Map<itemId, produit>>
    private val cartV2: MutableMap<String, MutableMap<String, Item>> = ConcurrentHashMap()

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

    override val isPresentAlcoholProduct: Boolean
        get() = dao.isAlcoholPresentProduct

    private fun getAnonymousCartId(): String {
        val currentDate = Calendar.getInstance().time
        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZZZZZ", Locale.FRANCE)
        return "Anonymous -${simpleDateFormat.format(currentDate)}"
    }

    // Store during session the error, to show it on cart screen.
    private val productsSeenInExceededQuantities = mutableListOf<Product>()

    private fun saveExceededQuantities(products: Collection<Product>) {
        if (products.isNotEmpty()) {
            val productsIds = productsSeenInExceededQuantities.map { it.itemId }.toSet()
            productsSeenInExceededQuantities.addAll(products.filterNot { it.itemId in productsIds })
        }
    }

    override fun popExceededQuantities(): List<Product> {
        val res = productsSeenInExceededQuantities.toList()
        productsSeenInExceededQuantities.clear()
        return res
    }

    /* *********************************************
     * Internal
     * *********************************************/

    init {
        compositeDisposable += reloadDataCompletable().subscribe({}, {
            Timber.e(it)
        })
    }

    private fun reloadDataCompletable(
        isUserConnected: Boolean = isUserConnectedInit,
        synchronizedItems: SynchronizedItems? = null
    ): Completable {
        return if (FeatureFlippingConfig.isMkpV2Enabled()) {
            reloadDataCompletableV2(isUserConnected, synchronizedItems)
        } else
            dao.getAllEvents()
                .subscribeOn(ItmSchedulers.computation())
                .map { events ->
                    if (isUserConnected || firstInit) {
                        var cartSubstitution =
                            (synchronizedItems as? FilledSynchronizedItems)?.acceptsSubstitution
                                ?: true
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
                                                cartMkp["${product.idProduit}.${it.offerId}"] =
                                                    Item(
                                                        product = productConverter.fromJson(event.productJson),
                                                        quantityIncrementCount = it.quantity,
                                                        offerId = it.offerId,
                                                        acceptsSubstitution = false,
                                                        isSynced = true,
                                                        price = if (isUserConnected) {
                                                            it.amount
                                                                ?: it.price * it.quantity
                                                        } else {
                                                            it.price * it.quantity
                                                        },
                                                        comment = ""
                                                    )
                                            }
                                        } else {
                                            cart[event.productId] =
                                                event.amount?.let { serverPrice ->
                                                    Item(
                                                        product = productConverter.fromJson(event.productJson),
                                                        quantityIncrementCount = event.quantityDiff,
                                                        acceptsSubstitution = event.acceptsSubstitution,
                                                        price = serverPrice,
                                                        isSynced = true,
                                                        comment = event.comment ?: ""
                                                    )
                                                }
                                                    ?: Item(
                                                        product = productConverter.fromJson(event.productJson),
                                                        quantityIncrementCount = event.quantityDiff,
                                                        acceptsSubstitution = event.acceptsSubstitution,
                                                        isSynced = true,
                                                        comment = event.comment ?: ""
                                                    )
                                        }
                                        snapshotItems.add(event.toItem(product.marketPlace))
                                    }
                                    QUANTITY -> {
                                        val existing = cart[event.productId]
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
                                            comment = event.comment ?: ""
                                        )

                                        cart[event.productId] = newItem
                                    }
                                    SUBSTITUTION -> {
                                        cart[event.productId]?.let { existing ->
                                            cart[event.productId] = existing.copy(
                                                acceptsSubstitution = event.acceptsSubstitution,
                                                isSynced = false,
                                                comment = event.comment
                                                    ?: ""
                                            )
                                        }
                                    }
                                    COMMENT -> {
                                        cart[event.productId]?.let {
                                            cart[event.productId] = it.copy(
                                                comment = event.comment
                                                    ?: "",
                                                isSynced = false,
                                                acceptsSubstitution = event.acceptsSubstitution
                                            )
                                        }
                                    }
                                    CLEAR -> {
                                        cart.clear()
                                        dao.writeSnapshotPrice(null)
                                        dao.writeDetailsPaniers(null)
                                    }
                                    DaoCartEventType.QUANTITY_MKP -> {
                                        val existing =
                                            cartMkp["${event.productId}.${event.offerId}"]
                                        val product = existing?.product
                                            ?: productConverter.fromJson(event.productJson)

                                        cartMkp["${event.productId}.${event.offerId}"] = Item(
                                            product = product,
                                            offerId = event.offerId,
                                            quantityIncrementCount = event.quantityGlobal
                                                ?: 0,
                                            acceptsSubstitution = false,
                                            comment = "",
                                            price = product.offers?.firstOrNull {
                                                it.offerId == event.offerId
                                            }?.price ?: 0.0,
                                            isSynced = false
                                        )
                                    }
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
                    } else if (!isUserConnected) {
                        synchronizedItems?.let {
                            if (it is FilledSynchronizedItems) {
                                it.items.map { syncedItem ->
                                    cart[syncedItem.product.idProduit] = syncedItem
                                }
                            }
                        }
                    }
                }.ignoreElement()
    }

    private fun reloadDataCompletableV2(
        isUserConnected: Boolean = isUserConnectedInit,
        synchronizedItems: SynchronizedItems? = null
    ): Completable {
        return dao.getAllEvents()
            .subscribeOn(ItmSchedulers.computation())
            .map { events ->
                if (isUserConnected || firstInit) {
                    firstInit = false
                    synchronized(cartV2) {
                        cartV2.clear()
                        val snapshotItems = mutableListOf<SnapshotItem>()
                        var cartSubstitution =
                            (synchronizedItems as? FilledSynchronizedItems)?.carts?.firstOrNull { it.cartType == SynchronizedItems.CartType.PDV }?.acceptsSubstitution
                                ?: true
                        events.forEach { event ->
                            when (event.type) {
                                SNAPSHOT -> {
                                    val product = productConverter.fromJson(event.productJson)
                                    if (product.isMarketPlace) {
                                        product.getChosenOffer(product.marketPlace?.offerId)?.let {
                                            product.marketPlace?.seller?.id?.let { sellerId ->
                                                product.itemId?.let { itemId ->
                                                    cartV2.putElement(
                                                        sellerId, itemId,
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
                                                                    it.amount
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
                                            cartV2.putElement(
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
                                        val existing = cartV2[ITM_SELLER_ID]?.get(event.itemId)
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
                                            cartV2.putElement(ITM_SELLER_ID, itemId, newItem)
                                        }
                                    } else {
                                        val existing = cartV2[event.sellerId]?.get(event.itemId)
                                        val product = existing?.product
                                            ?: productConverter.fromJson(event.productJson)
                                        val currentQuantity = existing?.quantityIncrementCount
                                            ?: 0
                                        event.sellerId?.let {
                                            val chosenOffer = product.getChosenOffer(event.offerId)
                                            chosenOffer?.itemId?.let { itemId ->
                                                cartV2.putElement(
                                                    it, itemId,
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
                                    cartV2[ITM_SELLER_ID]?.get(event.itemId)?.let { existing ->
                                        event.itemId?.let { itemId ->
                                            cartV2.putElement(
                                                ITM_SELLER_ID, itemId,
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
                                    cartV2[ITM_SELLER_ID]?.get(event.itemId)?.let {
                                        event.itemId?.let { itemId ->
                                            cartV2.putElement(
                                                ITM_SELLER_ID, itemId,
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
                                CLEAR -> {
                                    cartV2.remove(event.sellerId)
                                    dao.writeSnapshotPrice(null)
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
                } else if (!isUserConnected) {
                    synchronizedItems?.let {
                        syncedSnapshot.set(null)
                        cartV2.clear()
                        if (it is FilledSynchronizedItems) {
                            it.carts?.map { syncedCart ->
                                if (syncedCart.cartType == SynchronizedItems.CartType.PDV) {
                                    syncedCart.items.map {
                                        it.product.itemId?.let { itemId ->
                                            cartV2.putElement(ITM_SELLER_ID, itemId, it)
                                        }
                                    }
                                } else {
                                    syncedCart.items.map { item ->
                                        item.product.marketPlace?.seller?.id?.let { sellerId ->
                                            item.product.itemId?.let { itemId ->
                                                cartV2.putElement(
                                                    sellerId,
                                                    itemId,
                                                    item.copy(offerId = item.product.marketPlace?.offerId)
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

    override fun updateCartSubstitution(
        hasUserAcceptSubstitution: Boolean,
        onSuccess: (() -> Unit)?
    ) {
        compositeDisposable += dao.insert(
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

    override fun updateSubstitution(
        product: Product,
        substitutable: Boolean,
        onSuccess: (() -> Unit)?
    ): Item {
        val currentItem =
            if (FeatureFlippingConfig.isMkpV2Enabled()) cartV2[ITM_SELLER_ID]?.get(product.itemId) else cart[product.idProduit]
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true
        val currentComment = currentItem?.comment ?: ""
        val toComplete = mutableListOf<Completable>()
        if (currentSubstitution != substitutable) {
            toComplete += dao.insert(
                substitutionEvent(
                    productId = product.idProduit,
                    privateData = product.privateData ?: "",
                    productJson = productConverter.toJson(product),
                    acceptsSubstitution = substitutable,
                    comment = currentComment,
                    date = System.currentTimeMillis(),
                    itemId = if (FeatureFlippingConfig.isMkpV2Enabled()) product.itemId else null,
                    itemParentId = product.itemParentId,
                    catalog = product.toCatalogType()
                )
            )
        }

        compositeDisposable += Completable.concat(toComplete)
            .subscribeOn(ItmSchedulers.computation())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                onChange.onNext(empty())
                onSuccess?.invoke()
            }, {
                Timber.e(it)
            })
        Item(product, currentCartItemQuantity, substitutable, false, comment = currentComment).let {
            if (FeatureFlippingConfig.isMkpV2Enabled()) {
                it.product.itemId?.let { itemId ->
                    cartV2.putElement(ITM_SELLER_ID, itemId, it.copy(seller = itmSeller))
                }
            } else {
                cart[product.idProduit] = it
            }
            return it
        }
    }

    override fun addProductToCart(product: Product, units: Int, onSuccess: (() -> Unit)?): Item {
        val currentItem =
            if (FeatureFlippingConfig.isMkpV2Enabled()) cartV2[ITM_SELLER_ID]?.get(product.itemId) else cart[product.idProduit]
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
                itemId = if (FeatureFlippingConfig.isMkpV2Enabled()) product.itemId else null,
                itemParentId = product.itemParentId,
                catalog = product.toCatalogType(),
                sellerId = ITM_SELLER_ID,
                lastQuantity = currentCartItemQuantity
            )
            toComplete += if (FeatureFlippingConfig.isMkpV2Enabled()) {
                mergeQuantityEvent(event)
            } else dao.insert(event)
        }

        compositeDisposable += Completable.concat(toComplete)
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
            if (FeatureFlippingConfig.isMkpV2Enabled()) {
                it.product.itemId?.let { itemId ->
                    cartV2.putElement(ITM_SELLER_ID, itemId, it.copy(seller = itmSeller))
                }
            } else {
                cart[product.idProduit] = it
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
        val currentItem = if (FeatureFlippingConfig.isMkpV2Enabled()) {
            chosenOffer?.seller?.id?.takeUnless {
                chosenOffer.itemId.isNullOrBlank()
            }?.let {
                cartV2[it]?.get(chosenOffer.itemId)
            }
        } else {
            cartMkp["${product.idProduit}.$offerId"]
        }
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0

        val toComplete = mutableListOf<Completable>()

        if (quantityDiff != 0) {
            val cartEvent = if (FeatureFlippingConfig.isMkpV2Enabled())
                quantityEvent(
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
                ) else quantityMkpEvent(
                productId = product.idProduit,
                quantityDiff = quantityDiff,
                quantityGlobal = quantityDiff + currentCartItemQuantity,
                offerId = offerId,
                date = System.currentTimeMillis()
            )
            toComplete += if (FeatureFlippingConfig.isMkpV2Enabled()) {
                mergeQuantityEvent(cartEvent)
            } else dao.insert(cartEvent)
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

        Item(
            product,
            quantityDiff + currentCartItemQuantity,
            false,
            false,
            comment = "",
            offerId = offerId,
            price = price
        ).let {
            if (FeatureFlippingConfig.isMkpV2Enabled()) {
                chosenOffer?.seller?.id?.takeUnless { chosenOffer.itemId.isNullOrBlank() }
                    ?.let { sellerId ->
                        cartV2.putElement(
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
            } else {
                cartMkp["${product.idProduit}.$offerId"] = it
            }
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

    override fun deleteListOfProductsToCart(products: List<Product>): Completable {
        return Flowable.fromIterable(
            products
        ).flatMapCompletable {
            val currentItem =
                if (FeatureFlippingConfig.isMkpV2Enabled()) cartV2[ITM_SELLER_ID]?.get(it.itemId) else cart[it.idProduit]
            val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
            val event = quantityEvent(
                productId = it.idProduit,
                privateData = it.privateData ?: "",
                quantityDiff = 0 - currentCartItemQuantity,
                comment = "",
                productJson = productConverter.toJson(it),
                date = System.currentTimeMillis(),
                itemId = if (FeatureFlippingConfig.isMkpV2Enabled()) it.itemId else null,
                itemParentId = it.itemParentId,
                catalog = it.toCatalogType(),
                sellerId = ITM_SELLER_ID,
                lastQuantity = currentCartItemQuantity
            )
            if (FeatureFlippingConfig.isMkpV2Enabled()) {
                mergeQuantityEvent(event)
            } else dao.insert(event)
        }
            .subscribeOn(ItmSchedulers.computation())
    }

    override fun addOrUpdateComment(product: Product, comment: String): Item {
        val toComplete = mutableListOf<Completable>()
        val currentItem =
            if (FeatureFlippingConfig.isMkpV2Enabled()) cartV2[ITM_SELLER_ID]?.get(product.itemId) else cart[product.idProduit]
        val currentCartItemQuantity = currentItem?.quantityIncrementCount ?: 0
        val currentSubstitution = currentItem?.acceptsSubstitution ?: true

        toComplete += dao.insert(
            commentEvent(
                productId = product.idProduit,
                privateData = product.privateData ?: "",
                productJson = productConverter.toJson(product),
                acceptsSubstitution = cart[product.idProduit]?.acceptsSubstitution
                    ?: true,
                comment = comment,
                date = System.currentTimeMillis(),
                itemId = if (FeatureFlippingConfig.isMkpV2Enabled()) product.itemId else null,
                itemParentId = product.itemParentId,
                catalog = product.toCatalogType()
            )
        )
        compositeDisposable += Completable.concat(toComplete)
            .subscribeOn(ItmSchedulers.computation())
            .subscribe({ onChange.onNext(empty()) }, {
                Timber.e(it)
            })
        Item(product, currentCartItemQuantity, currentSubstitution, false, comment = comment).let {
            if (FeatureFlippingConfig.isMkpV2Enabled()) {
                it.product.itemId?.let { itemId ->
                    cartV2.putElement(ITM_SELLER_ID, itemId, it.copy(seller = itmSeller))
                }
            } else {
                cart[product.idProduit] = it
            }
            return it
        }
    }

    override fun get(idProduct: String, offerId: String?): Item? {
        val item = if (FeatureFlippingConfig.isMkpV2Enabled()) {
            getItemInCartV2(idProduct)
        } else {
            if (offerId == null) {
                cart[idProduct]
            } else {
                cartMkp["$idProduct.$offerId"]
            }
        }
        return item?.let {
            if (it.quantityIncrementCount != 0) it else null
        }
    }

    private fun getItemInCartV2(itemId: String) = cartV2.values.firstOrNull {
        it[itemId] != null
    }?.get(itemId)

    override fun getAll(cartType: CartType): Collection<Item> {
        if (FeatureFlippingConfig.isMkpV2Enabled()) return getItemsWithCartTypeV2(cartType)
        return when (cartType) {
            MKP -> cartMkp.values.filter { it.quantityIncrementCount != 0 }
            ITM -> cart.values.filter { it.quantityIncrementCount != 0 }
            ALL -> {
                val collection: MutableCollection<Item> = mutableListOf()
                collection.addAll(cart.values.filter { it.quantityIncrementCount != 0 })
                collection.addAll(cartMkp.values.filter { it.quantityIncrementCount != 0 })
                collection
            }
        }
    }

    private fun getItemsWithCartTypeV2(cartType: CartType): Collection<Item> {
        val collection: MutableCollection<Item> = mutableListOf()
        when (cartType) {
            MKP -> cartV2.keys.filter { it != ITM_SELLER_ID }
                .map { cartV2[it]?.values?.let { items -> collection.addAll(items.filter { it.quantityIncrementCount != 0 }) } }
            ITM -> cartV2[ITM_SELLER_ID]?.values?.filter { it.quantityIncrementCount != 0 }
                ?.toCollection(collection)
            ALL -> getAllCartItemsV2().values.map { itemsPerSeller ->
                collection.addAll(
                    itemsPerSeller.filter { it.quantityIncrementCount != 0 }
                )
            }
        }
        return collection
    }

    // map of <Seller, listOfItems>
    override fun getAllCartItemsV2(): MutableMap<CartSeller, List<Item>> {
        val itemsMap = mutableMapOf<CartSeller, List<Item>>()
        cartV2.keys.map { sellerId ->
            val seller =
                if (sellerId == ITM_SELLER_ID) itmSeller else cartV2[sellerId]?.values?.firstOrNull()?.seller
            seller?.let {
                itemsMap.put(
                    it,
                    cartV2[sellerId]?.values?.filter { it.quantityIncrementCount != 0 }?.toList()
                        ?: emptyList()
                )
            }
        }
        return itemsMap
    }

    override fun delete(productId: String, offerId: String?, onSuccess: (() -> Unit)?) {
        if (FeatureFlippingConfig.isMkpV2Enabled()) {
            val currentItem =
                getItemsWithCartTypeV2(ALL).firstOrNull { it.product.getIdProduct(offerId) == productId }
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
        } else {
            if (offerId != null) {
                cartMkp["$productId.$offerId"]?.let {
                    addMkpProductToCart(
                        it.product, quantityDiff = -it.quantityIncrementCount,
                        offerId = offerId
                            ?: "",
                        onSuccess = onSuccess, isUserConnected = isUserConnectedInit
                    )
                }
            } else {
                cart[productId]?.let {
                    addProductToCart(it.product, -it.quantityIncrementCount, onSuccess)
                }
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
                            CartSnapshot(
                                date,
                                if (FeatureFlippingConfig.isMkpV2Enabled()) {
                                    snapshotDaoEvents.map {
                                        val product = productConverter.fromJson(it.productJson)
                                        it.toItem(product.marketPlace)
                                    }
                                } else snapshotDaoEvents.filter {
                                    !it.productId.contains("-")
                                }.map { it.toItem(null) },
                                acceptSubstitution = dao.substitutable,
                                price,
                                dao.detailsPanier
                            )
                        }
                    }
                }
                lastStateOfUser = isUserConnected
                val cartEvents = otherEvents.map { it.toCartEvent() }

                ElementsForSync(snapshot, cartEvents)
            }
    }

    override fun setSnapshotAfterSync(
        validatedItems: List<CartEvent>,
        synchronizedItems: SynchronizedItems,
        isUserConnected: Boolean,
        cartId: String?
    ) {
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
                val eventsV2 = getNewSnapshotEventsV2(synchronizedItems)
                tuple(
                    if (FeatureFlippingConfig.isMkpV2Enabled()) eventsV2 else synchronizedItems.items.map {
                        it.toSnapshotEvent(
                            synchronizedItems.lastSynchronizedDateTime
                        )
                    },
                    synchronizedItems.lastSynchronizedDateTime,
                    synchronizedItems.acceptsSubstitution,
                    synchronizedItems.amount,
                    synchronizedItems.detailPaniers,
                    synchronizedItems.isPresentAlcoholProduct
                )
            }
        }

        compositeDisposable += dao.replaceSnapshot(
            validatedEventIds = validatedItems.map { it.id },
            newEvents = newEvents,
            lastSnapshotDate = lastSnapshotDate,
            substitutionStatus = isSubstitutable,
            snapshotPrice = snapshotPrice,
            isUserConnected = isUserConnected,
            detailsPaniers = detailsPanier,
            cartId = cartId,
            isPresentAlcoholProduct = isPresentAlcoholProduct
        )
            .andThen(reloadDataCompletable(isUserConnected, synchronizedItems))
            .doOnComplete { onChange.onNext(some(synchronizedItems)) }
            .subscribeOn(ItmSchedulers.computation())
            .subscribe({}, {
                Timber.e(it)
            })
    }

    override fun setSnapshotAfterSyncBlock(
        validatedItems: List<CartEvent>,
        synchronizedItems: SynchronizedItems,
        isUserConnected: Boolean,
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

                val eventsV2 = getNewSnapshotEventsV2(synchronizedItems)
                tuple(
                    if (FeatureFlippingConfig.isMkpV2Enabled()) eventsV2 else synchronizedItems.items.map {
                        it.toSnapshotEvent(
                            synchronizedItems.lastSynchronizedDateTime
                        )
                    },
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
            isUserConnected = isUserConnected,
            detailsPaniers = detailsPanier,
            cartId = cartId,
            isPresentAlcoholProduct = isPresentAlcoholProduct
        )
            .toSingleDefault(synchronizedItems)
            .flatMap {
                reloadDataCompletable(isUserConnected, it)
                    .toSingleDefault(it)
                    .map {
                        onChange.onNext(some(it))
                        it
                    }
            }
            .subscribeOn(ItmSchedulers.computation())
    }

    private fun getNewSnapshotEventsV2(synchronizedItems: FilledSynchronizedItems): List<DaoCartEvent> {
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
        itemId = if (FeatureFlippingConfig.isMkpV2Enabled()) this.product.itemId else null,
        itemParentId = this.product.itemParentId,
        catalog = this.product.toCatalogType(),
        sellerId = this.product.marketPlace?.seller?.id ?: ITM_SELLER_ID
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
                        cartV2.clear()
                    }
                }
                onChange.onNext(empty())
            }
    }

    private fun clearSellersLocalCarts(sellersIds: List<String>): Completable {
        return Completable.fromCallable {
            sellersIds.map { dao.removeSellerEvents(it) }
        }.subscribeOn(ItmSchedulers.io())
            .doFinally {
                sellersIds.map {
                    cartV2.remove(it)
                }
                onChange.onNext(empty())
            }
    }

    override fun clearSellersCarts(sellersIds: List<String>): Completable {
        return if (FeatureFlippingConfig.isMkpV2Enabled()) {
            clearSellersLocalCarts(sellersIds)
        } else {
            drop(ITM)
        }
            .doOnComplete { onlinePreferences.removeConsentAnimation() }
            .onErrorComplete()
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

    /**
     * Clear the basket (user action). Adds a CLEAR_BASKET event with it's sellerId on the stack of events.
     */
    override fun clearSellerCart(isUserConnected: Boolean, sellerId: String): Completable {
        if (sellerId == ITM_SELLER_ID) {
            productsSeenInExceededQuantities.clear()
        }
        return if (!isUserConnected) {
            Completable.create { emitter ->
                dao.removeSellerEvents(sellerId)
                cartV2.remove(sellerId)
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
            .doOnError {
                dao.removeSellerEvents(sellerId)
                dao.insertEvent(clearEvent(System.currentTimeMillis(), sellerId))
            }
            .doOnComplete {
                dao.removeSellerEvents(sellerId)
            }
            .subscribeOn(ItmSchedulers.computation())
            .doFinally {
                cartV2.remove(sellerId)
                onChange.onNext(empty())
            }
    }

    override fun getTotalItems(): Int {
        return cart.filter { it.value.product.isAvailable && it.value.quantityIncrementCount > 0 }
            .count() + cartMkp.filter { it.value.product.isAvailable && it.value.quantityIncrementCount > 0 }
            .count()
    }

    override fun getTotalItemsV2(): Int {
        return getAllCartItemsV2().values.flatMap {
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
    CLEAR -> CartEventType.CLEAR
    DaoCartEventType.QUANTITY_MKP -> QUANTITY_MKP
    DaoCartEventType.CART_SUBSTITUTION -> CART_SUBSTITUTION
}

private fun Product.toCatalogType() = if (isMarketPlace) CatalogType.MKP else CatalogType.PDV

fun <A, B, C> MutableMap<A, MutableMap<B, C>>.putElement(key1: A, key2: B, element: C) {
    if (!this.containsKey(key1)) {
        this[key1] = mutableMapOf(key2 to element)
    } else this[key1]?.set(key2, element)
}

private val itmSeller = CartSeller(ITM_SELLER_ID, ITM_SELLER_NAME)

class MkpMalFormedDataException(product: Product?) : IllegalStateException(
    "Mkp product data consistency error: $product"
)
