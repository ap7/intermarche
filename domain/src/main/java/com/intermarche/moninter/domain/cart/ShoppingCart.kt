package com.intermarche.moninter.domain.cart

import android.annotation.SuppressLint
import android.os.Parcelable
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.LotProductItem
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Completable
import io.reactivex.CompletableObserver
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.Disposable
import io.reactivex.subjects.BehaviorSubject
import kotlinx.parcelize.Parcelize
import timber.log.Timber

/**
 * The core class that manages a synced shopping cart (only business rules)
 */

class ShoppingCart(
    private val shoppingCartRepository: UserShoppingCartRepository,
    private val syncer: ShoppingCartSyncer,
    private val userSession: UserSession
) : Iterable<Item> {

    /**
     * Compute price based on composite rules :
     * - existence of a price per item, only when computed by server
     * - existence of a global cart price, computed by server for a given set of items
     * - existence of a local product/item price, computed locally
     */

    init {
        Timber.e("CARt_ID $cartId")
    }

    val totalPriceItm: Double
        get() = getCartPrice(ITM_SELLER_ID)

    val totalPriceMkp: Double
        get() {
            val localItem = filterItems(includeNoStock = false, cartType = MKP)
            val localPrice = localItem.sumOf { it.price }

            if (userSession.isSignedIn()) {
                val snapshotPrice =
                    shoppingCartRepository.snapshot?.detailsPaniers?.markertPlaceCart?.montantTotalPanier
                if (snapshotPrice == null) {
                    return localPrice
                } else {
                    val snapshot = shoppingCartRepository.snapshot
                    val listOfOffer: ArrayList<SimilarOffer> = arrayListOf()

                    snapshot?.syncedItems?.forEach {
                        it.offers?.forEach {
                            listOfOffer.add(it)
                        }
                    }

                    val additionalPrice: Double = localItem.sumOf { item: Item ->

                        val snapshotItem = listOfOffer.firstOrNull { item.offerId == it.offerId }
                        Timber.e("Mkp additional Price $snapshotItem")
                        when {
                            snapshotItem == null -> (
                                item.product.marketPlace?.offers?.firstOrNull { item.offerId == it.offerId }?.amount
                                    ?: 0.0
                                ) * item.quantityIncrementCount
                            snapshotItem.quantity == item.quantityIncrementCount -> 0.0
                            snapshotItem.quantity < item.quantityIncrementCount -> snapshotItem.price * (item.quantityIncrementCount - snapshotItem.quantity)
                            else -> 0.0
                        }
                    }
                    Timber.e("Mkp additional Price $additionalPrice")
                    return snapshotPrice + additionalPrice
                }
            }

            val allItems = filterItems(includeNoStock = false, cartType = MKP)
            return allItems.sumOf { it.price }
        }

    fun getSnapShotCartTotalPrice(): Double {
        return shoppingCartRepository.snapshot?.price ?: getItems(ALL).sumOf { it.price }
    }

    fun getCartPrice(sellerId: String): Double {
        val currentItems = filterItems(includeNoStock = false, cartType = ALL, sellerId = sellerId)
        val syncedItems =
            shoppingCartRepository.snapshot?.syncedItems?.filter { it.sellerId == sellerId }
        return computeCartPrice(currentItems, syncedItems)
    }

    fun getTotalCartsPrice(): Double {
        val currentItems = filterItems(includeNoStock = false, cartType = ALL)
        val syncedItems = shoppingCartRepository.snapshot?.syncedItems
        return computeCartPrice(currentItems, syncedItems)
    }

    private fun computeCartPrice(
        currentItems: List<Item>,
        syncedItems: List<SnapshotItem>?
    ): Double {
        return if (!userSession.isSignedIn() || syncedItems == null || !currentItems.containsSnapshot(
                syncedItems.filter { it.itemId != null }.associate { it.itemId!! to it.quantity }
            )
        ) {
            currentItems.sumOf { it.price }
        } else {
            // combine server global price with individual items in basket
            verifiedPriceWithSnapshot(syncedItems, currentItems)
        }
    }

    fun verifiedPriceWithSnapshot(
        syncedItems: List<SnapshotItem>,
        currentItems: List<Item>
    ): Double {
        val syncedPrice = syncedItems.sumOf { it.price }
        val filteredPrice = currentItems.sumOf { item: Item ->
            val syncedItem = syncedItems.firstOrNull { it.itemId == item.product.itemId }
            when {
                syncedItem == null || syncedItem.quantity == 0 -> item.price
                syncedItem.quantity == item.quantityIncrementCount -> 0.0
                syncedItem.quantity < item.quantityIncrementCount -> item.price - syncedItem.price
                else -> throw IllegalStateException("All snapshot items should be at least contained in the cart at that step, so quantityInSnapshot cannot be superior to quantity in cart !")
            }
        }
        return syncedPrice + filteredPrice
    }

    val countUniqueItm: Int
        get() = filterItems(includeNoStock = false, cartType = ITM).size
    val countUniqueMkp: Int
        get() = filterItems(includeNoStock = false, cartType = MKP).size

    val cartId: String?
        get() = shoppingCartRepository.cartId

    var lastValorisationITM: Optional<PreOrderStatus> = empty()
    var lastValorisationMKP: Optional<PreOrderStatus> = empty()

    var lastGlobalCartValorisation: PreOrderStatus? = null
    var lastValorisationForCarts = BehaviorSubject.create<MutableMap<String, PreOrderStatus>>()

    var detailsPaniers: DetailsPaniers? = null
    var lotListProducts: MutableList<LotProductItem>? = mutableListOf()

    fun isPresentAlcoholProduct(): Boolean = shoppingCartRepository.isPresentAlcoholProduct

    fun alcoholPresentObservable(): Observable<Boolean> = shoppingCartRepository.changes.map {
        shoppingCartRepository.isPresentAlcoholProduct
    }.startWith(shoppingCartRepository.isPresentAlcoholProduct)

    fun isCartSubtitutionAccepted() =
        if (countUniqueItm == 0) empty() else Optional(shoppingCartRepository.snapshot?.acceptSubstitution)

    fun cartAcceptsSubstitionObservable(): Observable<Optional<Boolean>> =
        shoppingCartRepository.changes.map {
            isCartSubtitutionAccepted()
        }.startWith(isCartSubtitutionAccepted())

    fun getSellerCount(): Int {
        return shoppingCartRepository.getAllCartItems()
            .filter { it.value.isNotEmpty() }.keys.count()
    }

    fun isItmSellerPresent(): Boolean {
        return shoppingCartRepository.getAllCartItems()
            .filter { it.value.isNotEmpty() }.keys.any { it.id == ITM_SELLER_ID }
    }

    fun getShoppingCartItemQuantity(productId: String, offerId: String? = null): Int? {
        return lotListProducts?.firstOrNull { productId == it.productId }?.quantity
            ?: offerId?.let { this[productId, it]?.quantityIncrementCount }
            ?: this[productId]?.quantityIncrementCount
    }

    fun clearSellerCart(cartSellerId: String): Completable {
        if (cartSellerId == ITM_SELLER_ID) {
            lotListProducts?.clear()
        }
        return shoppingCartRepository.clearSellerCart(
            isUserConnected = userSession.isSignedIn(),
            sellerId = cartSellerId
        )
            .andThen {
                syncCart()
            }
    }

    fun updateCartSubstitution(acceptsSubstitution: Boolean, withSync: Boolean = true) {
        shoppingCartRepository.updateCartSubstitution(acceptsSubstitution) {
            if (withSync) {
                syncCart()
            }
        }
    }

    private fun filterItems(includeNoStock: Boolean, cartType: CartType, sellerId: String? = null) =
        shoppingCartRepository
            .getAll(cartType)
            .keepRelevant(includeNoStock, sellerId)

    fun getItems(cartType: CartType = ITM): Collection<Item> =
        filterItems(includeNoStock = true, cartType = cartType)

    fun getItems(sellerId: String): Collection<Item> =
        filterItems(includeNoStock = true, cartType = ALL).filter { it.seller?.id == sellerId }

    // <map<sellerId, List<Item>>
    fun observeItemsCarts(): Observable<MutableMap<CartSeller, List<Item>>> =
        shoppingCartRepository.changes
            .map {
                storeLotList(it)
                shoppingCartRepository.getAllCartItems()
            }
            .startWith(shoppingCartRepository.getAllCartItems())
            .distinctUntilChanged()
            .subscribeOn(ItmSchedulers.computation())

    fun observeItems(cartType: CartType): Observable<Collection<Item>> =
        shoppingCartRepository
            .changes
            .map {
                storeLotList(it)
                getItems(cartType = cartType)
            }
            .startWith(getItems(cartType))
            .distinctUntilChanged()
            .subscribeOn(ItmSchedulers.io())

    fun isStillEventsToProcess(): Single<Boolean> = shoppingCartRepository.isStillEventsToProcess()

    private fun storeLotList(syncedItems: Optional<SynchronizedItems>) {
        syncedItems.value?.let { synchronizedItems ->
            if (synchronizedItems is FilledSynchronizedItems) {
                synchronizedItems.lotProductsList?.let {
                    lotListProducts?.clear()
                    lotListProducts?.addAll(it)
                }
            }
        }
    }

    fun observeSynchronizedItems(): Observable<SynchronizedItems> {
        return shoppingCartRepository.changes
            .map {
                if (it.isPresent) {
                    it.get()
                } else {
                    SynchronizedItems.Empty
                }
            }
            .startWith(SynchronizedItems.Empty)
            .distinctUntilChanged()
            .subscribeOn(ItmSchedulers.io())
    }

    fun observeChanges(cartType: CartType): Observable<Collection<Item>> =
        shoppingCartRepository
            .changes
            .map {
                storeLotList(it)
                getItems(cartType = cartType)
            }
            .distinctUntilChanged()
            .subscribeOn(ItmSchedulers.io())

    fun observeToolbar(): Observable<Int> = shoppingCartRepository
        .changes
        .map {
            storeLotList(it)
            getTotalItemsCount()
        }
        .startWith(getTotalItemsCount())

    fun getTotalItemsCount(): Int {
        return shoppingCartRepository.getTotalItems()
    }

    fun addProductIntoCart(
        product: Product,
        units: Int,
        withSync: Boolean,
        action: (() -> Unit)? = null,
        offerId: String?
    ) {
        if (withSync) {
            if (offerId == null) {
                shoppingCartRepository.addProductToCart(product, units) { syncCart() }
            } else {
                shoppingCartRepository.addMkpProductToCart(
                    product = product,
                    offerId = offerId,
                    quantityDiff = units,
                    isUserConnected = userSession.isSignedIn(),
                    onSuccess = { syncCart() }
                )
            }
        } else {
            action?.let {
                if (offerId == null) {
                    shoppingCartRepository.addProductToCart(product, units) {
                        it.invoke()
                    }
                } else {
                    shoppingCartRepository.addMkpProductToCart(
                        product = product,
                        offerId = offerId,
                        quantityDiff = units,
                        isUserConnected = userSession.isSignedIn(),
                        onSuccess = { it.invoke() }
                    )
                }
            } ?: kotlin.run {
                if (offerId == null) {
                    shoppingCartRepository.addProductToCart(product, units)
                } else {
                    shoppingCartRepository.addMkpProductToCart(
                        product = product,
                        offerId = offerId,
                        quantityDiff = units,
                        onSuccess = null,
                        isUserConnected = userSession.isSignedIn()
                    )
                }
            }
        }
    }

    fun addProductIntoCartBlocking(
        product: Product,
        units: Int,
        observer: CompletableObserver,
        offerId: String?
    ) {
        if (offerId != null) {
            shoppingCartRepository.addMkpProductToCart(
                product,
                offerId,
                units,
                isUserConnected = userSession.isSignedIn(),
                onSuccess = {
                    syncBlocking()
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe(observer)
                }
            )
        } else {
            shoppingCartRepository.addProductToCart(product, units) {
                syncBlocking()
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe(observer)
            }
        }
    }

    fun addOrUpdateComment(product: Product, comment: String) {
        shoppingCartRepository.addOrUpdateComment(product = product, comment = comment)
    }

    fun delete(
        product: Product,
        withSync: Boolean = true,
        offerId: String?,
        onSuccess: (() -> Unit)? = null
    ) {
        shoppingCartRepository.delete(product.getIdProduct(offerId), offerId, onSuccess)
        if (withSync)
            syncCart()
    }

    fun delete(items: List<Item>, observer: CompletableObserver? = null) {
        var index = items.size - 1
        var endLoop = false
        items.forEach {
            delete(it.product, false, it.offerId) {
                index -= 1
                if (index <= 0 && !endLoop) {
                    syncCart(observer)
                    endLoop = true
                }
            }
        }
    }

    fun updateSubstitutionStatus(
        productsIdToSubstitutionStatus: List<Pair<String, Boolean>>,
        onSuccess: (() -> Unit)?
    ) {
        productsIdToSubstitutionStatus.forEachIndexed { index, pair ->
            shoppingCartRepository.get(pair.first, null)?.let { item ->
                shoppingCartRepository.updateSubstitution(item.product, pair.second, onSuccess = {
                    if (index == (productsIdToSubstitutionStatus.size - 1)) onSuccess?.invoke()
                })
            }
        }
    }

    @SuppressLint("CheckResult")
    fun syncCart(observer: CompletableObserver? = null) {
        if (syncer.valorizationNeeded.value || observer != null) {
            syncForCheckout().subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    observer ?: kotlin.run {
                        object : CompletableObserver {
                            override fun onComplete() {
                            }

                            override fun onSubscribe(d: Disposable) {
                            }

                            override fun onError(e: Throwable) {
                                Timber.e(e)
                            }
                        }
                    }
                )
        } else {
            syncer.notifyChange()
        }
    }

    fun updateValorizationNeed(needsValorization: Boolean) {
        syncer.valorizationNeeded.onNext(needsValorization)
    }

    fun syncForCheckout(): Completable {
        return syncer.forceSyncNow(valorisationNeeded = true)
            .map { syncedItems ->
                if (syncedItems is FilledSynchronizedItems) {
                    detailsPaniers = syncedItems.detailPaniers
                    syncedItems.lotProductsList?.let {
                        lotListProducts?.clear()
                        lotListProducts?.addAll(it)
                    }
                    updateValorisationValues(syncedItems)
                } else {
                    throw EmptyShoppingCartException()
                }
            }.toCompletable()
    }

    private fun updateValorisationValues(syncedItems: FilledSynchronizedItems) {
        lastGlobalCartValorisation = PreOrderStatus(
            syncedItems.totalLoyaltyCardBenefit,
            syncedItems.totalDiscount,
            syncedItems.animations,
            syncedItems.collectors
        )
        val cartsValorizations = mutableMapOf<String, PreOrderStatus>()
        syncedItems.carts?.map { cart ->
            val valorization = cart.valorization
            val sellerId = if (cart.cartType == PDV) {
                ITM_SELLER_ID
            } else cart.seller?.id
            sellerId?.let { id ->
                valorization?.let {
                    cartsValorizations[id] = PreOrderStatus(
                        valorization.totalLoyaltyCardBenefit,
                        valorization.totalDiscount,
                        cart.animations,
                        valorization.collectors
                            ?: emptyList()
                    )
                }
            }
        }
        lastValorisationForCarts.onNext(cartsValorizations)
    }

    fun syncBlocking(): Completable {
        return syncer.forceSyncNowBlocking(true)
            .map { syncedItems ->
                if (syncedItems is FilledSynchronizedItems) {
                    detailsPaniers = syncedItems.detailPaniers
                    syncedItems.lotProductsList?.let {
                        lotListProducts?.clear()
                        lotListProducts?.addAll(it)
                    }
                    updateValorisationValues(syncedItems)
                } else {
                    throw EmptyShoppingCartException()
                }
            }.toCompletable()
    }

    fun retryStepOne(itemsToDelet: List<Item> = emptyList()): Observable<Deliveries> {
        val products = itemsToDelet.map { it.product }.distinctBy { it.idProduit }
        return shoppingCartRepository.deleteListOfProductsToCart(products)
            .toSingleDefault(true)
            .flatMapObservable {
                if (products.size == getItems(ALL).size) {
                    Observable.error(EmptyShoppingCartException())
                } else {
                    syncer.retryStepOneWithBlockingCall()
                }
            }
    }

    fun popExceededQuantities(): List<Product> = shoppingCartRepository.popExceededQuantities()

    operator fun get(idProduct: String, offerId: String? = null): Item? =
        shoppingCartRepository[idProduct, offerId]

    override fun iterator(): Iterator<Item> = getItems(ITM).iterator()

    @Parcelize
    data class Item(
        val product: Product,
        val quantityIncrementCount: Int,
        val acceptsSubstitution: Boolean,
        val isSynced: Boolean,
        val price: Double = product.computePrice(quantityIncrementCount),
        val comment: String? = "",
        val offerId: String? = null,
        val seller: CartSeller? = null
    ) : Parcelable

    @Parcelize
    data class Collector(
        val collectorId: Int,
        val collectorLibelle: String,
        val collectorNumber: Int,
        val collectorPictoUrl: String?
    ) : Parcelable
}

private fun Collection<Item>.keepRelevant(includeNoStock: Boolean, sellerId: String?): List<Item> =
    filter {
        (includeNoStock || it.product.stock > 0) && it.quantityIncrementCount > 0 &&
            if (sellerId != null) sellerId == it.seller?.id else true
    }

/**
 * Tells if the collection of items contains all items in the snapshot (provided as argument)
 */
private fun Collection<Item>.containsSnapshot(snapshotQuantitiesPerEans: Map<String, Int>): Boolean {
    val itemsInBasket = this.filter { it.product.itemId != null }
        .associate { it.product.itemId to it.quantityIncrementCount }
    return snapshotQuantitiesPerEans.all { (key, value) ->
        itemsInBasket[key]?.let { it >= value } ?: false
    }
}

// FIXME
fun Item.isEqualTo(other: Item): Boolean {
    if (price != other.price || quantityIncrementCount != other.quantityIncrementCount) return false
    if (!product.isEqualTo(other.product)) return false
    return true
}

// FIXME
fun Product.isEqualTo(other: Product): Boolean {
    if (idProduit != other.idProduit) return false
    return true
}

// FIXME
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

// FIXME
val Collection<Item>.substitutables: List<Item>
    get() = filter { it.product.isSubstitutable && it.product.isAvailable }

// FIXME
val Collection<Item>.isSubstituteAll: Boolean
    get() = substitutables.let { list ->
        if (list.isEmpty()) false else !list.filter { it.product.isAvailable }
            .any { !it.acceptsSubstitution }
    }

enum class CartType {
    MKP, ITM, ALL
}
