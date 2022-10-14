package com.intermarche.moninter.ui.order.mkp

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import com.intermarche.moninter.ui.order.mkp.MkpOrderDetailResult.OrderCanceled
import com.intermarche.moninter.ui.order.mkp.MkpOrderDetailResult.SynchroniseCart

sealed class MkpOrderDetailResult {
    object SynchroniseCart : MkpOrderDetailResult()
    object OrderCanceled : MkpOrderDetailResult()
}

class MkpOrderDetailActivityResultContract :
    ActivityResultContract<String, MkpOrderDetailResult?>() {
    override fun createIntent(context: Context, orderId: String): Intent =
        MKPOrderDetailActivity.createIntent(context, orderId)

    override fun parseResult(resultCode: Int, intent: Intent?): MkpOrderDetailResult? =
        intent?.takeIf {
            resultCode == Activity.RESULT_OK
        }?.let {
            when {
                intent.hasExtra(MKPOrderDetailActivity.EXTRA_SYNC_CART_RESULT) -> SynchroniseCart
                intent.hasExtra(MKPOrderDetailActivity.EXTRA_ORDER_CANCELED_RESULT) -> OrderCanceled
                else -> null
            }
        }
}
