package com.intermarche.moninter.ui.product.details

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductInfo
import com.intermarche.moninter.utils.android.toHtmlSpanned

class ProductInfoViewModel(private val productInfo: ProductInfo?) {
    val hasOrigin = productInfo?.origin != null

    fun getOrigin(context: Context) = StringBuilder().run {
        productInfo?.origin?.origin?.let {
            append(context.getString(R.string.product_details_origin_country, it))
        }
        productInfo?.origin?.raisedAt?.let {
            append(context.getString(R.string.product_details_origin_raised_at, it))
        }
        productInfo?.origin?.killedAt?.let {
            append(context.getString(R.string.product_details_origin_killed_at, it))
        }
        toString()
    }

    val specie = productInfo?.origin?.specie

    val advantages = productInfo?.advantages?.toHtmlSpanned()

    val ingredients = productInfo?.ingredients?.toHtmlSpanned()

    val allergens = productInfo?.allergens?.joinToString(separator = ", ")?.toUpperCase()

    val producer = productInfo?.producer?.toHtmlSpanned()

    val useful = when {
        productInfo?.notice == null -> productInfo?.legal?.toHtmlSpanned()
        productInfo.legal == null -> productInfo.notice?.toHtmlSpanned()
        else -> (productInfo.notice + "<br>" + productInfo.legal).toHtmlSpanned()
    }
}
