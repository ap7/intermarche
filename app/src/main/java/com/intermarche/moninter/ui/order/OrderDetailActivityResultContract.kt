package com.intermarche.moninter.ui.order

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Parcelable
import androidx.activity.result.contract.ActivityResultContract
import com.intermarche.moninter.ui.order.ActionFromOrderDetailResult.SynchroniseCart
import com.intermarche.moninter.ui.order.itm.OrderDetailActivity
import com.intermarche.moninter.ui.order.mkp.MKPOrderDetailActivity
import com.intermarche.moninter.ui.shared.entities.parcelable
import kotlinx.parcelize.Parcelize
import proguard.annotation.Keep

sealed class ActionFromOrderDetailResult {
    object SynchroniseCart : ActionFromOrderDetailResult()
    data class OrderCanceled(val orderType: OrderType) : ActionFromOrderDetailResult()
}

@Keep
@Parcelize
sealed class OrderType(open val orderId: String) : Parcelable {
    data class ITM(override val orderId: String = "") : OrderType(orderId)
    data class MKP(override val orderId: String = "") : OrderType(orderId)
}

class OrderDetailActivityResultContract :
    ActivityResultContract<OrderType, ActionFromOrderDetailResult?>() {
    override fun createIntent(context: Context, input: OrderType): Intent =
        when (input) {
            is OrderType.ITM -> OrderDetailActivity.createIntent(context, input.orderId)
            is OrderType.MKP -> MKPOrderDetailActivity.createIntent(context, input.orderId)
        }

    override fun parseResult(resultCode: Int, intent: Intent?): ActionFromOrderDetailResult? =
        intent?.takeIf {
            resultCode == Activity.RESULT_OK
        }?.let {
            when {
                intent.hasExtra(EXTRA_SYNC_CART_RESULT) -> SynchroniseCart
                intent.hasExtra(EXTRA_ORDER_CANCELED_RESULT) ->
                    intent.parcelable<OrderType>(
                        EXTRA_ORDER_CANCELED_RESULT,
                    )?.let {
                        ActionFromOrderDetailResult.OrderCanceled(it)
                    }

                else -> null
            }
        }

    companion object {
        const val EXTRA_SYNC_CART_RESULT = "EXTRA_SYNC_CART_RESULT"
        const val EXTRA_ORDER_CANCELED_RESULT = "EXTRA_ORDER_CANCELED_RESULT"
    }
}
