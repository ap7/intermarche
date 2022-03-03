package com.intermarche.moninter.ui.marketplace

import android.content.Context
import android.widget.TextView
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.shouldShowDateIndicative
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.order.ORDER_STATUS.PENDING
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.marketplace.TypeEventMKPOrderDetail.AskToCancelMkpOrder
import com.intermarche.moninter.ui.marketplace.TypeEventMKPOrderDetail.CancelMkpOrderFail
import com.intermarche.moninter.ui.marketplace.TypeEventMKPOrderDetail.CancelMkpOrderSuccess
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Currency
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class MKPOrderDetailViewModelFactoryBuilder(
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val orderPlacedPagUseCase: OrderPlacedPageUseCase
) {
    fun build(order: OrderPlacedV2Created, tagContext: TagContext): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MKPOrderDetailViewModel(
                    shoppingCart,
                    userSession,
                    tagContext,
                    order,
                    orderPlacedPagUseCase
                ) as T
            }
        }
    }
}

class MKPOrderDetailViewModel(
    override val shoppingCart: ShoppingCart,
    userSession: UserSession,
    override val tagContext: TagContext,
    val order: OrderPlacedV2Created,
    private val orderPlacedPagUseCase: OrderPlacedPageUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : QuantityUpdateViewModel(shoppingCart, userSession = userSession, tagContext) {

    val listItemsBoughtMKP = ObservableArrayList<AutobindedViewModel>()
    private val disposablesMkpOrderDetails = CompositeDisposable()

    init {
        initPackages()
    }

    fun getItemDecoration(context: Context) = listOf(
        DividerItemDecoration(context, DividerItemDecoration.VERTICAL)
    )

    private fun initPackages() {
        listItemsBoughtMKP.apply {
            addAll(
                order.toProductList().map {
                    MKPOrderItemViewHolder(it)
                }
            )
        }

        disposablesMkpOrderDetails += orderPlacedPagUseCase.getOrderMkpDetails(
            order.id,
            resources.getString(R.string.days)
        )
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    it.shippingDetails?.urlTracking?.let { it1 -> urlTrackingForParcel.set(it1) }
                }, {
                Timber.e(it)
            }
            )
    }

    override fun onCleared() {
        super.onCleared()
        disposablesMkpOrderDetails.clear()
    }

    val statusOrderMkp = order.toOriginalStringFr()

    val whereToDeliver = order.getWhereToDeliver()

    val customerName = order.getCustomerName()

    val customerAddress = order.getCustomerAddress()

    val sellerName = order.seller.name

    val shouldShowDeliveryFees = order.getIfShouldShowDeliveryFees()

    val colorBackgroundTop = order.status.color

    val dateParcelPrevision = order.toDatePrevision()

    val shouldShowUserName = order.shouldShowCustomerName()

    val shouldShowDateIndicative =
        order.status.shouldShowDateIndicative() && order.isDataAvailableToShowDateIndicative()

    val whichIconStatus = order.whichIconForStatus()

    var urlTrackingForParcel: ObservableString = ObservableString(order.getUrlForParcel())

    var titleWhereToDeliverSection = order.getTitleForWhereToDeliver()

    var iconForDeliveryMode = order.getIconForDeliveryMode()

    val canCancelOrder =
        order.status == PENDING && FeatureFlippingConfig.isMkpCancelEnabled()

    val canContactSeller = FeatureFlippingConfig.isContactMkpSellerEnabled()

    val isCancelOrderInProgress = ObservableBoolean(false)

    private val _onEvent: MutableLiveData<TypeEventMKPOrderDetail> = MutableLiveData()
    val onEvent: LiveData<TypeEventMKPOrderDetail> = _onEvent

    fun openSellerContact() {
        _onEvent.value = TypeEventMKPOrderDetail.NavigateToSellerContact(
            order.id,
            order.seller.id
        )
    }

    fun openWebForParcelUrl() {
        _onEvent.value =
            TypeEventMKPOrderDetail.AskToDisplayParcelForOrder(urlTrackingForParcel.get())
    }

    fun makeTheSameOrderAgain() {
        _onEvent.value = TypeEventMKPOrderDetail.AskToMakeTheSameOrderAgain
    }

    fun askCancelOrderConfirmation() {
        _onEvent.value = AskToCancelMkpOrder
    }

    fun cancelMkpOrder() {
        isCancelOrderInProgress.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            orderPlacedPagUseCase.cancelMkpOrder(order).onSuccess {
                _onEvent.postValue(CancelMkpOrderSuccess)
            }.onFailure {
                _onEvent.postValue(CancelMkpOrderFail)
            }.also {
                isCancelOrderInProgress.set(false)
            }
        }
    }

    fun syncCart() {
        return shoppingCart.syncCart()
    }

    fun getLayoutManager(context: Context) =
        LinearLayoutManager(context, RecyclerView.VERTICAL, false)
}

@BindingAdapter("getDatePrevision")
fun getDatePrevision(txtView: TextView, dateCreation2: ZonedDateTime) {
    txtView.text = txtView.context.getString(
        R.string.mkp_detail_delivery_time,
        DateFormatter.formatParcelTag(dateCreation2)
    )
}

@BindingAdapter("getCartDetails")
fun getCartDetails(txtView: TextView, order: OrderPlacedV2Created) {
    if (order.itemCount == 0) {
        txtView.text = txtView.context.getString(R.string.shopping_cart_item_zero_count)
    } else {
        txtView.text = txtView.context.getString(
            R.string.mkp_detail_productnb_price,
            txtView.context.resources.getQuantityString(
                R.plurals.shopping_cart_item_count,
                order.itemCount,
                order.itemCount
            ),
            PriceFormatter.format(countryLocale, currency, order.amount)
        )
    }
}

@BindingAdapter("getDeliveryFees")
fun getDeliveryFees(txtView: TextView, order: OrderPlacedV2Created) {
    if (order.shippingDetails?.price != null) {
        return if (order.shippingDetails?.price.toString()
            .isBlank() || order.shippingDetails?.price == 0.0
        ) {
            txtView.text = ""
        } else {
            txtView.text = txtView.resources.getString(
                R.string.mkp_detail_delivery_fees,
                PriceFormatter.format(countryLocale, currency, order.shippingDetails?.price!!)
            )
        }
    }
    txtView.text = ""
}

sealed class TypeEventMKPOrderDetail {
    class AskToDisplayParcelForOrder(val url: String) : TypeEventMKPOrderDetail()
    object AskToMakeTheSameOrderAgain : TypeEventMKPOrderDetail()
    object AskToCancelMkpOrder : TypeEventMKPOrderDetail()
    object CancelMkpOrderFail : TypeEventMKPOrderDetail()
    object CancelMkpOrderSuccess : TypeEventMKPOrderDetail()
    data class NavigateToSellerContact(val orderId: String, val sellerId: String) :
        TypeEventMKPOrderDetail()
}

data class ProductDisplayForRecyclerViewMkp(
    val imageUrl: String?,
    val description: CharSequence,
    val quantityLabel: String,
    val product: Product?,
    val currency: Currency,
    val quantityIncrementCount: Int? = null,
    var status: String?,
    var totalInitialPriceLabel: Double?,
    var totalPriceLabel: Double?
)
