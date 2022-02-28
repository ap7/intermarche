package com.intermarche.moninter.analytics

import android.annotation.SuppressLint
import android.content.Context
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.safeGet
import com.xandr.pixie.Event
import com.xandr.pixie.Pixie
import com.xandr.pixie.PixieParams
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    companion object {
        const val USER_ID_PARAM_KEY = "user_id"
        const val ANONYMOUS_USER_ID_PARAM_KEY = "anonymous_user_id"
        const val IDENTIFY_EVENT = "identify"
    }

    @SuppressLint("CheckResult")
    fun initialisation() {
        Pixie.initialize(
            BuildConfig.PIXIE_ID,
            context
        )
        onlinePreferences.observeAccountId()
            .subscribeOn(ItmSchedulers.io())
            .subscribe({
                val pixieParams = PixieParams()
                it.safeGet()?.let { accountId ->
                    pixieParams.put(USER_ID_PARAM_KEY, accountId)
                } ?: kotlin.run {
                    pixieParams.put(ANONYMOUS_USER_ID_PARAM_KEY, UUID.randomUUID().toString())
                }
                val eventSent = Pixie.fireEvent(IDENTIFY_EVENT, pixieParams, context)
                Timber.i("event user $eventSent")
            }, {
            })
    }

    @DelicateCoroutinesApi
    fun sendPurchase(
        totalPrice: Double,
        items: List<ShoppingCart.Item>
    ) {
        GlobalScope.launch(backgroundDispatcher) {
            val pixieParams = buildPixieParamsForOrder(
                totalPrice = totalPrice,
                items = items
            )
            val eventSent = Pixie.fireEvent(Event.PURCHASE, pixieParams, context = context)
            Timber.i("event purchase $eventSent")
        }
    }

    private fun buildPixieParamsForOrder(
        totalPrice: Double,
        items: List<ShoppingCart.Item>
    ): PixieParams {
        val pixieParams = PixieParams()
        pixieParams.Value = totalPrice.toString()
        pixieParams.Currency = currency.currencyCode
        pixieParams.ItemId = items.joinToString(",") { it.product.idProduit }
        pixieParams.ItemName = items.joinToString(",") { it.product.label }
        return pixieParams
    }
}
