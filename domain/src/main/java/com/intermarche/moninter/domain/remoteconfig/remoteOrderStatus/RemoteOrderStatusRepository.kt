package com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus

import android.graphics.Color
import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.toOriginalString
import io.reactivex.Single
import kotlinx.parcelize.Parcelize

interface RemoteOrderStatusRepository {
    fun fetchRemoteOrderStatusConfig(): Single<RemoteOrderStatusConfig>
}

@Parcelize
@Keep
data class RemoteOrderStatusConfig(
    @SerializedName("mkp") val marketPlaceOrderStatus: List<RemoteOrderStatusItem>,
    @SerializedName("itm") val itmOrderStatus: List<RemoteOrderStatusItem>
) : Parcelable

@Parcelize
@Keep
data class RemoteOrderStatusItem(
    @SerializedName("status") val status: String,
    @SerializedName("label") val label: String,
    @SerializedName("color") val color: String
) : Parcelable

fun RemoteOrderStatusConfig.getRemoteMkpOrderLabel(status: ORDER_STATUS): String? {
    return this.marketPlaceOrderStatus.firstOrNull { it.status == status.toString() }?.label
}

fun RemoteOrderStatusConfig.getRemoteMkpOrderColor(status: ORDER_STATUS): Int? {
    return this.marketPlaceOrderStatus.firstOrNull { it.status == status.toString() }?.color?.let {
        Color.parseColor("#$it")
    }
}

fun RemoteOrderStatusConfig.getRemoteItmOrderLabel(status: OrderPlaced.Status): String? {
    return this.itmOrderStatus.firstOrNull { it.status == status.toOriginalString() }?.label
}

fun RemoteOrderStatusConfig.getRemoteItmOrderColor(status: OrderPlaced.Status): Int? {
    return this.marketPlaceOrderStatus.firstOrNull { it.status == status.toOriginalString() }?.color?.let {
        Color.parseColor("#$it")
    }
}

fun RemoteOrderStatusConfig.getRemoteItmOrderColor(status: OrderPlacedV2Created.Status): Int? {
    return this.marketPlaceOrderStatus.firstOrNull { it.status == status.toOriginalString() }?.color?.let {
        Color.parseColor("#$it")
    }
}
