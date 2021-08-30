package com.intermarche.moninter.ui.marketplace

import android.annotation.SuppressLint
import android.content.Context
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.shouldShowDateIndicative
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import org.threeten.bp.ZonedDateTime
import java.util.*


class MKPOrderDetailViewModelFactoryBuilder(private val shoppingCart: ShoppingCart, private val userSession: UserSession) {
    fun build(order: OrderPlacedV2Created, tagContext: TagContext): Factory {
        return object : Factory {
            override fun <T : ViewModel?> create(modelClass: Class<T>): T {
                return MKPOrderDetailViewModel(shoppingCart, userSession, tagContext, order) as T
            }

        }
    }
}


class MKPOrderDetailViewModel(override val shoppingCart: ShoppingCart,
                              userSession: UserSession,
                              override val tagContext: TagContext, val order: OrderPlacedV2Created)
    : QuantityUpdateViewModel(shoppingCart,
        userSession = userSession,
        tagContext) {
    val listItemsBoughtMKP = ObservableArrayList<AutobindedViewModel>()


    init {
        initPackages()
    }

    private fun initPackages() {
        listItemsBoughtMKP.apply {
            addAll(order.toProductList().map {
                MKPOrderItemViewHolder(it)
            })
        }
    }

    val statusOrderMkp = order.toOriginalStringFr()

    val whereToDeliver = order.getWhereToDeliver()

    val shouldShowParcel = order.getIfShouldShowFollowParcel()

    val customerName = order.getCustomerName()

    val customerAddress = order.getCustomerAddress()

    val sellerName = order.seller.name

    val shouldShowDeliveryFees = order.getIfShouldShowDeliveryFees()

    val colorBackgroundTop = order.status.color

    val dateParcelPrevision = order.toDatePrevision()

    val shouldShowDateIndicative = order.status.shouldShowDateIndicative()

    val whichIconStatus = order.whichIconForStatus()

    val urlTrackingForParcel = order.getUrlForParcel()

    var titleWhereToDeliverSection = order.getTitleForWhereToDeliver()

    var iconForDeliveryMode = order.getIconForDeliveryMode()

    private val _onEvent: MutableLiveData<TypeEventMKPOrderDetail> = MutableLiveData()
    val onEvent: LiveData<TypeEventMKPOrderDetail> = _onEvent

    fun openWebForParcelUrl() {
        _onEvent.value = TypeEventMKPOrderDetail.AskToDisplayParcelForOrder(urlTrackingForParcel)
    }

    fun makeTheSameOrderAgain() {
        _onEvent.value = TypeEventMKPOrderDetail.AskToMakeTheSameOrderAgain
    }

    fun syncCart() {
        return shoppingCart.syncCart()
    }

    fun getLayoutManager(context: Context) = LinearLayoutManager(context, RecyclerView.VERTICAL, false)

}

@BindingAdapter("getDatePrevision")
fun getDatePrevision(txtView: TextView, dateCreation2: ZonedDateTime) {
    txtView.text = txtView.context.getString(R.string.mkp_detail_delivery_time, DateFormatter.formatParcelTag(dateCreation2))
}

@BindingAdapter("getCartDetails")
fun getCartDetails(txtView: TextView, order: OrderPlacedV2Created) {
    if (order.itemCount == 0) {
        txtView.text = txtView.context.getString(R.string.shopping_cart_item_zero_count)
    } else {
        txtView.text = txtView.context.getString(R.string.mkp_detail_productnb_price, txtView.context.resources.getQuantityString(R.plurals.shopping_cart_item_count, order.itemCount, order.itemCount),
                PriceFormatter.format(Locale.getDefault(), currency, order.amount))
    }
}

@BindingAdapter("getDeliveryFees")
fun getDeliveryFees(txtView: TextView, order: OrderPlacedV2Created) {
    if (order.shippingDetails?.price != null) {
        return if (order.shippingDetails?.price.toString().isBlank()) {
            txtView.text = txtView.resources.getString(R.string.mkp_detail_delivery_fees_free)
        } else {
            txtView.text = txtView.resources.getString(R.string.mkp_detail_delivery_fees, PriceFormatter.format(Locale.getDefault(), currency, order.shippingDetails?.price!!))
        }
    }
    txtView.text = ""
}

sealed class TypeEventMKPOrderDetail {
    class AskToDisplayParcelForOrder(val url: String) : TypeEventMKPOrderDetail()
    object AskToMakeTheSameOrderAgain : TypeEventMKPOrderDetail()
}

data class ProductDisplayForRecyclerViewMkp(val imageUrl: String?,
                                            val description: CharSequence,
                                            val quantityLabel: String,
                                            val product: Product?,
                                            val currency: Currency,
                                            val quantityIncrementCount: Int? = null,
                                            var status: String?,
                                            var totalInitialPriceLabel: Double?,
                                            var totalPriceLabel: Double?)
