package com.intermarche.moninter.analytics

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.analytics.trackers.pixie.AddToCartPixie
import com.intermarche.moninter.analytics.trackers.pixie.OrderPixieTag
import com.intermarche.moninter.analytics.trackers.pixie.toProductOrderPixie
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.statup.RxStartAppWorker
import com.intermarche.moninter.utils.safeGet
import com.xandr.pixie.Pixie
import com.xandr.pixie.PixieParams
import io.reactivex.Observable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import timber.log.Timber

/***
 * The Universal Pixel provides insights into the interactions
 * that users have with your website so you can easily segment
 * these users and measure actions they take with a single pixel
 *
 * https://docs.xandr.com/bundle/mobile-sdk/page/universal-pixel-sdk-for-android.html
 */

class PixieTagManager(
    private val context: Context,
    private val onlinePreferences: OnlinePreferences,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson,
    private val uniqueIdGenerator: UniqueIdGenerator
) : RxStartAppWorker() {
    companion object {
        const val USER_ID_PARAM_KEY = "user_id"
        const val ANONYMOUS_USER_ID_PARAM_KEY = "anonymous_user_id"
        const val IDENTIFY_EVENT = "identify"
        const val ORDER_KEY = "order"
        const val ORDER_EVENT = "order_completed"
        const val ADD_CART_EVENT = "add_cart"
        const val CART_KEY = "cart"
    }

    @SuppressLint("CheckResult")
    override fun startupWork() {
        Pixie.initialize(
            BuildConfig.PIXIE_ID,
            context
        )
        compositeDisposable += onlinePreferences.observeAccountId()
            .distinctUntilChanged()
            .subscribeOn(ItmSchedulers.io())
            .flatMap {
                val accountId = it.safeGet()
                return@flatMap if (accountId == null) {
                    uniqueIdGenerator.getAdvertisingId().toObservable()
                        .map {
                            Pair(ANONYMOUS_USER_ID_PARAM_KEY, it)
                        }
                } else {
                    Observable.just(Pair(USER_ID_PARAM_KEY, accountId))
                }
            }
            .subscribe({
                val pixieParams = PixieParams()
                pixieParams.put(it.first, it.second)
                val eventSent = Pixie.fireEvent(IDENTIFY_EVENT, pixieParams, context)
                Timber.i("event $IDENTIFY_EVENT $eventSent")
            }, {
                Timber.e(it.toString())
            })
    }

    @DelicateCoroutinesApi
    fun sendPurchase(
        orderId: String,
        items: List<ShoppingCart.Item>
    ) {
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            onlinePreferences.getAuthProfile()?.accountId?.let {
                val orderTag = OrderPixieTag(
                    orderId = orderId,
                    currency = currency.displayName,
                    userId = it,
                    products = items.map { it.toProductOrderPixie() }
                )
                val pixieParams = PixieParams()
                pixieParams.put(USER_ID_PARAM_KEY, it)
                pixieParams.put(ORDER_KEY, gson.toJson(orderTag))
                val eventSent = Pixie.fireEvent(
                    ORDER_EVENT,
                    pixieParams,
                    context
                )
                Timber.i("event $ORDER_EVENT $eventSent")
            }
        }
    }

    @DelicateCoroutinesApi
    fun sendAddToCart(product: Product, auctionId: String, quantity: Int) {
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            val pixieParams = PixieParams()

            onlinePreferences.getAuthProfile()?.accountId?.let {
                pixieParams.put(USER_ID_PARAM_KEY, it)
            } ?: kotlin.run {
                pixieParams.put(
                    ANONYMOUS_USER_ID_PARAM_KEY,
                    uniqueIdGenerator.getAdvertisingId().onErrorReturn { "" }.await()
                )
            }
            pixieParams.put(
                CART_KEY,
                gson.toJson(
                    AddToCartPixie(
                        price = product.price,
                        quantity = quantity,
                        productID = product.idProduit,
                        currency = currency.currencyCode,
                        auctionID = auctionId
                    )
                )
            )
            val eventSent = Pixie.fireEvent(ADD_CART_EVENT, pixieParams, context)
            Timber.i("event $ADD_CART_EVENT $eventSent")
        }
    }
}
