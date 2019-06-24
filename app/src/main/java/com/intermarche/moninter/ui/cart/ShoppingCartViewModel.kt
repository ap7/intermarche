package com.intermarche.moninter.ui.cart

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.isPhysical
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ShoppingCartType.EMPTY
import com.intermarche.moninter.ui.cart.ShoppingCartType.INTERMARCHE
import com.intermarche.moninter.ui.cart.ShoppingCartType.PARTENAIRES
import com.intermarche.moninter.ui.cart.ShoppingCartType.TWO_PANIER
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.NoDeliveryOptionsException
import com.intermarche.moninter.ui.checkout.MinModeOrderAmountException
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.ui.store.UIStoreType.BOTH
import com.intermarche.moninter.ui.store.UIStoreType.ECOMMERCE
import com.intermarche.moninter.ui.store.UIStoreType.PHYSICAL
import com.intermarche.moninter.utils.FiveUple
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toJavaArrayList
import com.intermarche.moninter.utils.tuple
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import java.util.Locale

class ShoppingCartViewModel(override val shoppingCart: ShoppingCart,
                            private val userProfile: UserProfile,
                            private val userSession: UserSession,
                            userStoresManager: UserStoresManager,
                            locale: Locale,
                            deliveryMethodsRepository: DeliveryMethodsRepository,
                            private val productCategoryRepository: ProductCategoryRepository,
                            private val androidResources: AndroidResources) : BaseShoppingCartViewModel(shoppingCart = shoppingCart, userStoresManager = userStoresManager, deliveryMethodsRepository = deliveryMethodsRepository, locale = locale) {


    var detailsPaniers : DetailsPaniers? = null

    var listener: Listener? = null

    fun  syncCart(): Completable = shoppingCart.syncForCheckout()

    fun observeShoppingCart(): Observable<FiveUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?>> {
        return Observables.combineLatest(
                shoppingCart.observeItems().distinctUntilChanged(),
                productCategoryRepository.observeUniverses(),
                observeStoreEcommerceStatus(),
                shoppingCart.lastValorisation,
                shoppingCart.detailsPaniers) { items, universes, eCommerceStatus, preOrderStatus , detailsPaniers->
            mapToCartUi(items, universes, eCommerceStatus, preOrderStatus, detailsPaniers)
        }
    }

    private fun mapToCartUi(items: Collection<Item>, universes: List<ProductCategory>, eCommerceStatus: Boolean, preOrderStatus: Optional<PreOrderStatus>, detailsPanier : DetailsPaniers?):
            FiveUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?> {

        detailsPaniers = detailsPanier

        uiCartBenefits = getBenefitsFromStatus(preOrderStatus)

        val animations = preOrderStatus.value?.animations?.let {
            ShoppingCartAnimationsViewModel(it, object : ShoppingCartAnimationsListener {
                override fun onGotoShop(shopId: String) {
                    listener?.onGotoShop(shopId)
                }

                override fun onGotoUrl(url: String) {
                    listener?.onGotoUrl(url)
                }
            })
        }

        return tuple(items.toUiCart(locale,
                                    currency,
                                    androidResources,
                                    totalPrice = shoppingCart.totalPrice,
                                    isUserSignedIn = isUserSignedIn),
                     universes,
                     eCommerceStatus,
                     uiCartBenefits,
                     animations)
    }


    fun getShopCartType() : ShoppingCartType
    {
        detailsPaniers?.let {
            if(it.markertPlaceCart != null && it.pdvCartJson != null)
                return  TWO_PANIER
            else if(it.pdvCartJson != null)
                return  INTERMARCHE
            else if(it.markertPlaceCart != null)
                return  PARTENAIRES
        }
        return EMPTY

    }


    fun deleteUnavailableItems(): List<Pair<Product, Int>> {
        val unAvailable = shoppingCart.getItems().filter { !it.product.isAvailable }
        val undoRemove = unAvailable
                .map {
                    Pair(it.product, it.quantityIncrementCount)
                }
        deleteListItems(items = unAvailable)
        return undoRemove
    }

    fun deleteListItems(items: List<ShoppingCart.Item>) {
        shoppingCart.delete(items.map { it.product }, true)
    }

    fun addListOfProductToCart(productsQuantity: List<Pair<Product, Int>>) {
        productsQuantity.forEach {
            updateItemQuantity(product = it.first, newQuantity = it.second, withSync = false)
        }
        syncCart()
    }

    fun shouldShowCheckoutConflictScreen(): Boolean {
        return shoppingCart.getItems().any { !it.product.isAvailable }
    }

    fun buildFilledSynchronizedItems(): FilledSynchronizedItems {
        val checkoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = ArrayList(), noStockProducts = ArrayList(), unavailableProducts = shoppingCart.getItems().filter {
            !it.product.isAvailable
        }.map {
            it.product.ean13
        }.toJavaArrayList()
        )
        var amount = 0.0
        shoppingCart.getItems().filter {
            !it.product.isAvailable
        }.map {
            amount += it.price
        }
        return FilledSynchronizedItems(lastSynchronizedDateTime = now(), acceptsSubstitution = true, amount = amount, animations = null, invalid = checkoutConflicts, items = shoppingCart.getItems().filter {
            !it.product.isAvailable
        }.toJavaArrayList(), totalDiscount = null, totalLoyaltyCardBenefit = null)
    }

    private fun getBenefitsFromStatus(optPreOrder: Optional<PreOrderStatus>): UiCartBenefits? {
        if (optPreOrder.isPresent) {
            val preOrderStatus = optPreOrder.get()
            return preOrderStatus.toUiCartBenefits(locale, currency, userProfile.hasLoyaltyCard())
        }
        return null
    }

    fun deleteFromShoppingCart(product: Product) {
        shoppingCart.delete(product)
    }

    fun clearShoppingCart() {
        shoppingCart.clear()
    }

    fun addOrUpdateComment(product: Product, comment: String) {
        shoppingCart.addOrUpdateComment(product = product, comment = comment)
    }

    fun updateValorizationNeeds(needsValorization: Boolean) {
        shoppingCart.updateValorizationNeed(needsValorization)
    }


    val isUserSignedIn: Boolean
        get() = userSession.isSignedIn()

    fun signOut() = userSession.signOut()


    private fun observeStoreEcommerceStatus() = userStoresManager.observeStoreStatus()
            .map { status ->
                when (status) {
                    is StorePresent -> status.store.eCommerceIsAvailable()
                    else -> false
                }
            }

    class MinimumOrderAmountNotReachedException(minDeliveryAmount: String) : BusinessException(minDeliveryAmount)
    class NoDeliveryOptionsException : BusinessException()

    fun observeAccount(): Observable<Account> {
        return Observable.create<Account> { emitter -> emitter.onNext(userProfile.getAccount()!!) }
    }

    fun observeStore() = userStoresManager.observeStoreStatus()


    interface Listener : ShoppingCartAnimationsListener

    fun getStoreModeAccessLabel(store: Store, ctx: Context): String {
        var label: String = ctx.getString(R.string.shopping_cart_partenair_access_mode_label)

        for (item: ECommerceService in store.eCommerceServices) {
            if (label.equals(ctx.getString(R.string.shopping_cart_partenair_access_mode_label)))
                label = label + item.accessMode.toLabel(androidResources)
            else
                label = label + ", " + item.accessMode.toLabel(androidResources)
        }
        return label
    }

}

abstract class BaseShoppingCartViewModel(override val shoppingCart: ShoppingCart, val locale: Locale, val userStoresManager: UserStoresManager, val deliveryMethodsRepository: DeliveryMethodsRepository) : QuantityPickerViewModel(shoppingCart) {
    fun observeDeliverySlots(): Single<DeliveryMethods> {
        return userStoresManager.getStoreOrError()
                .flatMap { deliveryMethodsRepository.getDeliveryMethods(it.id) }
                .map { validateCart(it) }
    }

    fun validateCart(deliveryMethods: DeliveryMethods, accessMode: AccessMode? = null): DeliveryMethods {
        val minAmount = deliveryMethods.deliveryMethods.values.minBy { it.minAmount }?.minAmount
                ?: throw NoDeliveryOptionsException()
        if (minAmount > shoppingCart.totalPrice) {
            throw MinimumOrderAmountNotReachedException(PriceFormatter.format(locale, currency, minAmount))
        }
        if (accessMode != null) {
            if (deliveryMethods.deliveryMethods.containsKey(accessMode)) {
                deliveryMethods.deliveryMethods[accessMode]?.minAmount?.let {
                    if (it > shoppingCart.totalPrice) {
                        throw MinModeOrderAmountException(PriceFormatter.format(locale, currency, it))
                    }
                }
            }
        }
        return deliveryMethods
    }

    var uiCartBenefits: UiCartBenefits? = null
    fun getCartSummary(): ShoppingCartSummary {
        return ShoppingCartSummary(shoppingCart.totalPrice,
                                   shoppingCart.countUnique,
                                   uiCartBenefits)
    }


    fun getStoreModeAccessDrawable(store: Store): Int {

        for (item: ECommerceService in store.eCommerceServices) {
            if (item.accessMode.value == SHIPPING.value)
                return R.drawable.ic_shipping
        }
        return store.eCommerceServices.get(0).accessMode.toImageRes()
    }
}


enum class ShoppingCartType {
    TWO_PANIER, INTERMARCHE, PARTENAIRES, EMPTY
}
