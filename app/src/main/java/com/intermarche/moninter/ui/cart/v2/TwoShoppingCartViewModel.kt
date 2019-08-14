package com.intermarche.moninter.ui.cart.v2

import android.text.Spannable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decorateDiscountTwoShoppingCart
import com.intermarche.moninter.core.decorateTotalCartPrice
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.cart.BaseShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShouldLogoutListener
import com.intermarche.moninter.ui.cart.v2.STATE_CART.DOUBLE
import com.intermarche.moninter.ui.cart.v2.STATE_CART.EMPTY
import com.intermarche.moninter.ui.cart.v2.STATE_CART.MKP_ONLY
import com.intermarche.moninter.ui.cart.v2.STATE_CART.NOT_ECOMERCE
import com.intermarche.moninter.ui.cart.v2.STATE_CART.PDV_ONLY
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.rxkotlin.toSingle
import timber.log.Timber
import java.util.Locale

class TwoShoppingCartViewModel(override val shoppingCart: ShoppingCart,
                               userSession: UserSession,
                               userStoresManager: UserStoresManager,
                               locale: Locale,
                               deliveryMethodsRepository: DeliveryMethodsRepository,
                               private val androidResources: AndroidResources) : BaseShoppingCartViewModel(shoppingCart, locale, userStoresManager, deliveryMethodsRepository, userSession) {

    val isLoading = ObservableBoolean()
    val numberProductIntermarche = ObservableString("")
    val isNotECommerce = ObservableBoolean()
    val isEmptyCarts = ObservableBoolean()
    val visibilityMarketPlaceCartPlace = ObservableBoolean(false)
    val visibilityItmCart = ObservableBoolean(false)
    val discountInterMarche = ObservableField<Spannable>()
    val eCommerceServiceLabel = ObservableString("")
    val eCommerceServiceImageRes = ObservableInt()
    val numberProductMarketPlace = ObservableString("")
    val priceCartInterMarche = ObservableField<Spannable>()
    val priceCartMarketPlace = ObservableField<Spannable>()
    var listener: TwoShoppingCartListener? = null
    val firstStart = ObservableBoolean(true)
    val compositeDisposable = CompositeDisposable()
    var shouldLogoutListener: ShouldLogoutListener? = null

    fun observeShoppingCart() {
        isLoading.set(true)
        compositeDisposable += shoppingCart.syncForCheckout()
                .toSingleDefault(true)
                .onErrorResumeNext {
                    if (it is NeedReLoggingException) {
                        Single.error(it)
                    } else {
                        return@onErrorResumeNext Single.just(true)
                    }

                }
                .flatMapObservable {
                    Observables.combineLatest(
                            shoppingCart.observeItems().distinctUntilChanged(),
                            observeStoreEcommerceStatus(),
                            shoppingCart.lastValorisation,
                            shoppingCart.detailsPaniers,
                            userStoresManager.getStoreOrError()
                                    .flatMapObservable {
                                        Observable.just(it.eCommerceServices)
                                    })

                    { items, eCommerceStatus, preOrderStatus, detailsPaniers, eCommerceServices ->

                        val discount = preOrderStatus.value?.let {
                            it.totalDiscount ?: 0.0
                        } ?: 0.0
                        UiTwoShopping(isEcommerce = eCommerceStatus, numberProductIntermarche = items.size, detailsPaniers = detailsPaniers.value, eCommerceServices = eCommerceServices, discount = discount)
                    }
                }
                .firstOrError()
                .subscribeOn(ItmSchedulers.io())
                .doFinally {
                    isLoading.set(false)
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ uiTwoShopping ->
                               val detailsPaniers = uiTwoShopping.detailsPaniers
                               val stateCart = getStateCart(uiTwoShopping)
                               when (stateCart) {
                                   NOT_ECOMERCE -> {
                                       firstStart.set(false)
                                       isNotECommerce.set(true)
                                       isEmptyCarts.set(false)
                                       visibilityItmCart.set(false)
                                       visibilityMarketPlaceCartPlace.set(false)
                                   }
                                   DOUBLE -> {
                                       firstStart.set(false)
                                       isNotECommerce.set(false)
                                       isEmptyCarts.set(false)
                                       visibilityItmCart.set(true)
                                       visibilityMarketPlaceCartPlace.set(true)
                                       eCommerceServiceLabel.set(getAccessModeLabel(uiTwoShopping.eCommerceServices))
                                       eCommerceServiceImageRes.set(getECommerceServiceImageRes(uiTwoShopping.eCommerceServices))
                                       priceCartInterMarche.set(decorateTotalCartPrice(shoppingCart.totalPrice, locale))
                                       numberProductIntermarche.set(androidResources.getPluralString(R.plurals.product_list_header_results_nbr, uiTwoShopping.numberProductIntermarche, uiTwoShopping.numberProductIntermarche))
                                       if (uiTwoShopping.discount > 0) {
                                           discountInterMarche.set(decorateDiscountTwoShoppingCart(uiTwoShopping.discount, locale, resources = androidResources))
                                       }
                                       detailsPaniers?.markertPlaceCart?.montantTotalPanier?.let {
                                           priceCartMarketPlace.set(decorateTotalCartPrice(it, locale))
                                       }

                                       detailsPaniers?.markertPlaceCart?.nombreArticles?.let {
                                           numberProductMarketPlace.set(androidResources.getPluralString(R.plurals.product_list_header_results_nbr, it, it))
                                       }
                                   }
                                   MKP_ONLY -> {
                                       onMarketPlaceCartClick()
                                   }
                                   PDV_ONLY -> {
                                       listener?.showInterMarcheShoppingCart(true)
                                   }

                                   EMPTY -> {
                                       firstStart.set(false)
                                       visibilityItmCart.set(false)
                                       visibilityMarketPlaceCartPlace.set(false)
                                       isNotECommerce.set(false)
                                       isEmptyCarts.set(true)

                                   }
                               }


                           }, {
                               Timber.e(it.toString())
                               isEmptyCarts.set(true)
                               firstStart.set(false)
                               if (it is NeedReLoggingException) {
                                   signOut()
                                   shouldLogoutListener?.onShouldLogout()
                               }
                           })


    }

    fun onRefresh() {
        compositeDisposable.clear()
        observeShoppingCart()
    }


    fun getAccessModeLabel(eCommerceServices: List<ECommerceService>): String {
        return androidResources.getString(R.string.shopping_cart_partenair_access_mode_label, eCommerceServices.map {
            it.accessMode.toLabel(androidResources)
        }.joinToString())
    }

    fun getECommerceServiceImageRes(eCommerceServices: List<ECommerceService>): Int {
        return if (eCommerceServices.size == 1) {
            eCommerceServices[0].accessMode.toImageRes()
        } else {
            R.drawable.ic_shipping
        }
    }

    fun getStateCart(uiTwoShopping: UiTwoShopping): STATE_CART {
        val detailsPaniers = uiTwoShopping.detailsPaniers
        return if (!uiTwoShopping.isEcommerce) NOT_ECOMERCE else {
            if (detailsPaniers == null) {
                if (uiTwoShopping.numberProductIntermarche > 0) PDV_ONLY else EMPTY
            } else {
                val marketPlaceCart = detailsPaniers.markertPlaceCart
                if (marketPlaceCart == null) {
                    if (uiTwoShopping.numberProductIntermarche > 0) PDV_ONLY else EMPTY
                } else {
                    marketPlaceCart.nombreArticles?.let {
                        return if (it > 0 && uiTwoShopping.numberProductIntermarche > 0) DOUBLE
                        else if (it == 0 && uiTwoShopping.numberProductIntermarche > 0) PDV_ONLY
                        else if (it > 0 && uiTwoShopping.numberProductIntermarche == 0) MKP_ONLY
                        else EMPTY
                    } ?: kotlin.run {
                        if (uiTwoShopping.numberProductIntermarche > 0) PDV_ONLY else EMPTY

                    }
                }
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
}

enum class STATE_CART {
    DOUBLE, MKP_ONLY, PDV_ONLY, EMPTY, NOT_ECOMERCE
}

interface TwoShoppingCartListener {
    fun showInterMarcheShoppingCart(finish: Boolean = false)
    fun onMarketPlaceCartClick()
}

class UiTwoShopping(val isEcommerce: Boolean, val numberProductIntermarche: Int, val detailsPaniers: DetailsPaniers?, val eCommerceServices: List<ECommerceService>, val discount: Double)