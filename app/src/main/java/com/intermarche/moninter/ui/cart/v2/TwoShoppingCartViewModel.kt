package com.intermarche.moninter.ui.cart.v2

import android.content.Context
import android.text.Spannable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.decorateDiscountTwoShoppingCart
import com.intermarche.moninter.core.decorateTotalCartPrice
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.cart.BaseShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShouldLogoutListener
import com.intermarche.moninter.ui.cart.v2.STATE_CART.DOUBLE
import com.intermarche.moninter.ui.cart.v2.STATE_CART.EMPTY
import com.intermarche.moninter.ui.cart.v2.STATE_CART.MKP_ONLY
import com.intermarche.moninter.ui.cart.v2.STATE_CART.NOT_ECOMERCE
import com.intermarche.moninter.ui.cart.v2.STATE_CART.PDV_ONLY
import com.intermarche.moninter.ui.cart.v2.SYNC_STATE.ABORT
import com.intermarche.moninter.ui.cart.v2.SYNC_STATE.ERROR
import com.intermarche.moninter.ui.cart.v2.SYNC_STATE.OK
import com.intermarche.moninter.ui.cart.v2.TwoShoppingCartViewModel.Companion.SCREEN_NAME_EMPTY_STATE
import com.intermarche.moninter.ui.cart.v2.TwoShoppingCartViewModel.Companion.SCREEN_NAME_NO_E_COMMERCE
import com.intermarche.moninter.ui.cart.v2.TwoShoppingCartViewModel.Companion.SCREEN_NAME_TWO_SHOPPING_CART
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale

class TwoShoppingCartViewModel(override val shoppingCart: ShoppingCart,
                               userSession: UserSession,
                               userStoresManager: UserStoresManager,
                               locale: Locale,
                               deliveryMethodsRepository: DeliveryMethodsRepository,
                               private val androidResources: AndroidResources,
                               tagContext: TagContext) : BaseShoppingCartViewModel(shoppingCart, locale, userStoresManager, deliveryMethodsRepository, userSession, tagContext = tagContext) {

    val isLoading = ObservableBoolean()
    val numberProductIntermarche = ObservableString("")
    private var numberOfAvailableItmProducts: Int = 0
    val isNotECommerce = ObservableBoolean()
    val isEmptyCarts = ObservableBoolean()
    val visibilityMarketPlaceCartPlace = ObservableBoolean(false)
    val visibilityItmCart = ObservableBoolean(false)
    val discountInterMarche = ObservableField<Spannable>()
    val discountMkp = ObservableField<Spannable>()
    val eCommerceServiceLabel = ObservableString("")
    val eCommerceServiceImageRes = ObservableInt()
    val numberProductMarketPlace = ObservableString("")
    val priceCartInterMarche = ObservableField<Spannable>()
    val priceCartMarketPlace = ObservableField<Spannable>()
    var listener: TwoShoppingCartListener? = null
    val firstStart = ObservableBoolean(true)
    val compositeDisposable = CompositeDisposable()
    var shouldLogoutListener: ShouldLogoutListener? = null
    var emptyStateCartViewModel: ObservableField<EmptyStateCartViewModel> = ObservableField()
    var shouldSendScreenTag: BehaviorSubject<Boolean> = BehaviorSubject.create<Boolean>().apply { this.onNext(false) }
    var notECommerceViewModel: ObservableField<NotECommerceViewModel> = ObservableField()
    fun observeShoppingCart(isFirstStart: Boolean = false, withSync: Boolean = false) {
        if (isFirstStart) {
            firstStart.set(true)
        } else {
            isLoading.set(true)
        }
        val syncSingle: Single<SYNC_STATE> = if (withSync) {
            shoppingCart.syncBlocking()
                    .toSingleDefault(SYNC_STATE.OK)
                    .onErrorResumeNext {
                        return@onErrorResumeNext Single.just(SYNC_STATE.ERROR)
                    }
        } else {
            Single.just(ABORT)
        }
        compositeDisposable +=
                syncSingle.flatMapObservable {
                    Observables.combineLatest(
                            observeStoreEcommerceStatus(),
                            shoppingCart.lastValorisationITM,
                            shoppingCart.lastValorisationMKP,
                            userStoresManager.getStoreOrError()
                                    .flatMapObservable {
                                        Observable.just(it.eCommerceServices)
                                    }
                    )
                    { eCommerceStatus, preOrderStatusItm, preOrderStatusMkp, eCommerceServices ->

                        val discountItm = preOrderStatusItm.value?.let {
                            it.totalDiscount ?: 0.0
                        } ?: 0.0
                        val discountMkp = preOrderStatusMkp.value?.let {
                            it.totalDiscount ?: 0.0
                        } ?: 0.0
                        var numberProductMkp = shoppingCart.getItems(MKP).size
                        var mkpTotalCart = shoppingCart.totalPriceMkp
                        var interMarcheTotalCart = shoppingCart.totalPriceItm
                        var numberProductItm = shoppingCart.getItems(ITM).size
                        if (it == OK && userSession.isSignedIn()) {
                            val detailsPaniersMkpTotalCart = shoppingCart.detailsPaniers?.markertPlaceCart?.montantTotalPanier
                            val detailsPaniersNumberProductMkp = shoppingCart.detailsPaniers?.markertPlaceCart?.nombreArticles
                            val detailsPaniersItmTotlalCart = shoppingCart.detailsPaniers?.pdvCar?.montantTotalPanier
                            val detailsPaniersNumberProductItm = shoppingCart.detailsPaniers?.pdvCar?.nombreArticles
                            if (detailsPaniersNumberProductMkp != null) numberProductMkp = detailsPaniersNumberProductMkp
                            if (detailsPaniersMkpTotalCart != null) mkpTotalCart = detailsPaniersMkpTotalCart
                            if (detailsPaniersItmTotlalCart != null) interMarcheTotalCart = detailsPaniersItmTotlalCart
                            if (detailsPaniersNumberProductItm != null) numberProductItm = detailsPaniersNumberProductItm
                        }

                        UiTwoShopping(isEcommerce = eCommerceStatus, numberProductIntermarche = numberProductItm, numberProductMkp = numberProductMkp, eCommerceServices = eCommerceServices, discountItm = discountItm, discountMkp = discountMkp, interMarcheTotalCart = interMarcheTotalCart, mkpTotalCart = mkpTotalCart)
                    }
                }
                        .firstOrError()
                        .subscribeOn(ItmSchedulers.io())
                        .doFinally {
                            firstStart.set(false)
                            isLoading.set(false)
                        }
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({ uiTwoShopping ->
                                       Timber.e("uiTwoShopping ${uiTwoShopping.toString()}")
                                       val stateCart = getStateCart(uiTwoShopping)
                                       stateCart.screenName?.let {
                                           listener?.updateScreenName(it)
                                       }
                                       when (stateCart) {
                                           NOT_ECOMERCE -> {
                                               emptyStateCartViewModel.set(null)
                                               notECommerceViewModel.set(NotECommerceViewModel {
                                                   listener?.onStoreSelectorClick()
                                               })
                                               firstStart.set(false)
                                               isNotECommerce.set(true)
                                               isEmptyCarts.set(false)
                                               visibilityItmCart.set(false)
                                               visibilityMarketPlaceCartPlace.set(false)
                                               shouldSendScreenTag.onNext(true)
                                           }
                                           DOUBLE -> {
                                               emptyStateCartViewModel.set(null)
                                               firstStart.set(false)
                                               isNotECommerce.set(false)
                                               isEmptyCarts.set(false)
                                               visibilityItmCart.set(true)
                                               visibilityMarketPlaceCartPlace.set(true)
                                               eCommerceServiceLabel.set(getAccessModeLabel(uiTwoShopping.eCommerceServices))
                                               eCommerceServiceImageRes.set(getECommerceServiceImageRes(uiTwoShopping.eCommerceServices))
                                               priceCartInterMarche.set(decorateTotalCartPrice(uiTwoShopping.interMarcheTotalCart, locale))
                                               numberProductIntermarche.set(androidResources.getPluralString(R.plurals.product_list_header_results_nbr, numberOfAvailableItmProducts, uiTwoShopping.numberProductIntermarche))
                                               if (uiTwoShopping.discountItm > 0) {
                                                   discountInterMarche.set(decorateDiscountTwoShoppingCart(uiTwoShopping.discountItm, locale, resources = androidResources))
                                               }
                                               if (uiTwoShopping.discountMkp > 0) {
                                                   discountMkp.set(decorateDiscountTwoShoppingCart(uiTwoShopping.discountMkp, locale, resources = androidResources))
                                               }
                                               priceCartMarketPlace.set(decorateTotalCartPrice(uiTwoShopping.mkpTotalCart, locale))

                                               numberProductMarketPlace.set(androidResources.getPluralString(R.plurals.product_list_header_results_nbr, uiTwoShopping.numberProductMkp, uiTwoShopping.numberProductMkp))
                                               shouldSendScreenTag.onNext(true)
                                           }
                                           MKP_ONLY -> {
                                               emptyStateCartViewModel.set(null)
                                               listener?.onMarketPlaceCartClick(true)
                                               shouldSendScreenTag.onNext(false)
                                           }
                                           PDV_ONLY -> {
                                               emptyStateCartViewModel.set(null)
                                               listener?.showInterMarcheShoppingCart(true)
                                               shouldSendScreenTag.onNext(false)
                                           }

                                           EMPTY -> {
                                               shouldSendScreenTag.onNext(true)
                                               firstStart.set(false)
                                               visibilityItmCart.set(false)
                                               visibilityMarketPlaceCartPlace.set(false)
                                               isNotECommerce.set(false)
                                               isEmptyCarts.set(true)
                                               emptyStateCartViewModel.set(EmptyStateCartViewModel(userSession.isSignedIn()) {
                                                   listener?.onEmptyCartStateClick(userSession.isSignedIn())
                                               })
                                           }
                                       }


                                   }, {
                                       Timber.e(it.toString())
                                       isEmptyCarts.set(true)
                                       visibilityItmCart.set(false)
                                       visibilityMarketPlaceCartPlace.set(false)
                                       emptyStateCartViewModel.set(EmptyStateCartViewModel(userSession.isSignedIn()) {
                                           listener?.onEmptyCartStateClick(userSession.isSignedIn())
                                       })
                                       firstStart.set(false)
                                       if (it is NeedReLoggingException) {
                                           signOut()
                                           shouldLogoutListener?.onShouldLogout()
                                       }
                                   })


    }

    fun onRefresh() {
        compositeDisposable.clear()
        observeShoppingCart(withSync = true)
    }


    private fun getAccessModeLabel(eCommerceServices: List<ECommerceService>): String {
        return androidResources.getString(R.string.shopping_cart_partenair_access_mode_label, eCommerceServices.map {
            it.accessMode.toLabel(androidResources)
        }.joinToString())
    }

    private fun getECommerceServiceImageRes(eCommerceServices: List<ECommerceService>): Int {
        return if (eCommerceServices.size == 1) {
            eCommerceServices[0].accessMode.toImageRes()
        } else {
            R.drawable.ic_shipping
        }
    }

    fun getStateCart(uiTwoShopping: UiTwoShopping): STATE_CART {

        val countMkp = uiTwoShopping.numberProductMkp
        val countItm = uiTwoShopping.numberProductIntermarche
        return if (!uiTwoShopping.isEcommerce) NOT_ECOMERCE else {
            if (countMkp == 0) {
                if (countItm > 0) PDV_ONLY else EMPTY
            } else {
                if (countItm > 0) DOUBLE else MKP_ONLY
            }
        }
    }

    fun onInterMarcheCartClick() {
        listener?.showInterMarcheShoppingCart()

    }

    fun onMarketPlaceCartClick() {
        listener?.onMarketPlaceCartClick()

    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    companion object {
        const val SCREEN_NAME_EMPTY_STATE = "TwoShoppingCartActivity_empty_state"
        const val SCREEN_NAME_NO_E_COMMERCE = "TwoShoppingCartActivity_no_ecommerce"
        const val SCREEN_NAME_TWO_SHOPPING_CART = "TwoShoppingCartActivity"
    }
}

enum class STATE_CART(val screenName: String? = null) {
    DOUBLE(screenName = SCREEN_NAME_TWO_SHOPPING_CART), MKP_ONLY, PDV_ONLY, EMPTY(SCREEN_NAME_EMPTY_STATE), NOT_ECOMERCE(SCREEN_NAME_NO_E_COMMERCE)
}

interface TwoShoppingCartListener {
    fun showInterMarcheShoppingCart(finish: Boolean = false)
    fun onMarketPlaceCartClick(finish: Boolean = false)
    fun onEmptyCartStateClick(isUserConnected: Boolean)
    fun onStoreSelectorClick()
    fun updateScreenName(screenName: String)
}

class NotECommerceViewModel(val callback: () -> Unit) {
    fun onStoreSelectorClick() {
        callback.invoke()
    }
}

class EmptyStateCartViewModel(private val isUserConnected: Boolean, val callback: () -> Unit) {

    fun getEmptyStateDescription(context: Context): String {
        return if (!isUserConnected) {
            context.getString(R.string.shopping_cart_not_connected_empty_message)
        } else {
            if (LocalFeatureFlipping.isFavouriteProductsListEnabled()) {
                context.getString(R.string.shopping_cart_empty_message)
            } else context.getString(R.string.shopping_cart_empty_message_legacy)
        }
    }

    fun getEmptyStateActionButtonText(context: Context): String {
        return if (!isUserConnected) {
            context.getString(R.string.shopping_cart_empty_not_connected_action_label)
        } else {
            if (LocalFeatureFlipping.isFavouriteProductsListEnabled()) {
                context.getString(R.string.shopping_cart_empty_action_label)
            } else context.getString(R.string.shopping_cart_empty_action_label_legacy)
        }
    }

    fun onActionEmptyClicked() {
        callback.invoke()
    }
}

enum class SYNC_STATE {
    OK, ABORT, ERROR
}

data class UiTwoShopping(val isEcommerce: Boolean, val numberProductIntermarche: Int, val numberProductMkp: Int, val interMarcheTotalCart: Double, val mkpTotalCart: Double, val eCommerceServices: List<ECommerceService>, val discountItm: Double, val discountMkp: Double)