package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * This interface is the aggregation of both usages of the shopping cart :
 * - Being a repository for user interactions
 * - Being a repository for the syncer
 */
interface ShoppingCartRepository : UserShoppingCartRepository, SyncingCartRepository

interface UserShoppingCartRepository {

    /**
     * An observable that emits events whenever something changed on basket representation
     */
    val changes: PublishSubject<Optional<SynchronizedItems>>

    val carts: SynchronizedItems.FilledSynchronizedItems?

    /**
     * Get the current contents of the snapshot (the contents of the basket that are currently
     * synchronized with server.
     */
    val snapshot: CartSnapshot?

    /**
     * Get the current identifier of the cart
     */
    val cartId: String?

    /**
     * Get the flag alcohol present product for the cart.
     */
    val isPresentAlcoholProduct: Boolean

    val cartSubstitution: Boolean

    /**
     * List of the current batch products present in cart.
     */
    val lotListProducts: MutableList<SynchronizedItems.LotProductItem>

    val addToCartEvent: MutableSharedFlow<Pair<Product, Int>>

    /**
     * Obtain the item in cart with the given identifier (or null if it is absent from shoppingCart)
     *
     * idProduct(itemId) is the identifier of every product in new cart
     * idProduct and offerId are the identifiers of products in the old cart
     */
    operator fun get(idProduct: String, offerId: String? = null): Item?

    /**
     * Get all items in the basket.
     */
    fun getAll(cartType: CartType): Collection<Item>

    /**
     * Get all items in the new basket V2.
     * @return map of <Seller, List<products>>
     */
    fun getAllCartItems(): MutableMap<CartSeller, List<Item>>

    /**
     * Delete an element in the basket if it is present. Otherwise does nothing.
     */
    fun delete(productId: String, offerId: String? = null, onSuccess: (() -> Unit)? = null)

    fun updateSubstitution(
        product: Product,
        substitutable: Boolean,
        onSuccess: (() -> Unit)? = null,
    ): Item

    fun updateCartSubstitution(hasUserAcceptSubstitution: Boolean, onSuccess: (() -> Unit)?)

    /**
     * Add products into cart.
     */
    fun addProductToCart(product: Product, units: Int, onSuccess: (() -> Unit)? = null): Item
    fun addMkpProductToCart(
        product: Product,
        offerId: String,
        quantityDiff: Int,
        onSuccess: (() -> Unit)?,
        isUserConnected: Boolean,
    ): Item

    fun addOrUpdateComment(product: Product, comment: String): Item

    suspend fun clearSellerCart(sellerId: String)

    // Get new cart total items count
    fun getTotalItems(): Int

    fun isStillEventsToProcess(): Single<Boolean>

    // Get and clean product that where deleted in a previous sync due to exceededquantities.
    fun popExceededQuantities(): List<Item>
}

/**
 * A repository that responds to background syncing needs
 */
interface SyncingCartRepository {

    val isAnonymousCartEnabled: Boolean

    /**
     * Get the identifier of the anonymous cart, sended by service.
     */
    val anonymousCartId: String?

    /**
     * Get elements that are ready to be synced with distant service
     */
    fun getElementsForSync(isAlreadyPersistedCart: Boolean): Single<ElementsForSync>

    /**
     * Write elements that were reported by sync on distant service.
     * @param validatedItems the items that were acknowledged by the server (and integrated into the snapshot)
     * @param synchronizedItems the contents of the snapshot
     */
    fun setSnapshotAfterSyncBlock(
        validatedItems: List<CartEvent>,
        synchronizedItems: SynchronizedItems,
        isPersistedCart: Boolean,
        cartId: String? = null,
    ): Single<SynchronizedItems>

    /**
     * Drop the contents of the basket (because account requested a disconnect).
     */
    fun drop(): Completable

    fun markDeleteRemoteCartOnNextSync()
    fun popDeleteRemoteCartOnNextSync(): Boolean

    fun clearSellersCarts(sellersIds: List<String> = emptyList()): Completable

    suspend fun getCartsEvents(): List<CartEvent>

    suspend fun getCartsSnapshot(): CartSnapshot?

    suspend fun updateCartsSnapshot(
        validatedItems: List<CartEvent>,
        synchronizedItems: SynchronizedItems.FilledSynchronizedItems,
        cartId: String?,
        anonymousCartId: String?,
    ): Result<Unit>

    suspend fun clearCartsSnapshot(): Result<Unit>
}
