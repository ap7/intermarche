package com.intermarche.moninter.ui.marketplace

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.ui.marketplace.MkpOrderDetailResult.OrderCanceled
import com.intermarche.moninter.ui.marketplace.MkpOrderDetailResult.SynchroniseCart


sealed class MkpOrderDetailResult {
    object SynchroniseCart : MkpOrderDetailResult()
    object OrderCanceled : MkpOrderDetailResult()
}

class MkpOrderDetailActivityResultContract : ActivityResultContract<OrderPlacedV2Created, MkpOrderDetailResult?>() {
    override fun createIntent(context: Context, input: OrderPlacedV2Created): Intent =
            MKPOrderDetailActivity.createIntent(context, input)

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