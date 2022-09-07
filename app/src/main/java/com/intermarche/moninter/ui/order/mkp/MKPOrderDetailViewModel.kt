package com.intermarche.moninter.ui.order.mkp

import android.content.Context
import android.net.Uri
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
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.shouldShowDateIndicative
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.order.ORDER_STATUS.PENDING
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.order.local.LocalStorageDelegate
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Currency
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class MKPOrderDetailViewModelFactoryBuilder(
    private val orderPlacedPagUseCase: OrderPlacedPageUseCase,
    private val localStorageDelegate: LocalStorageDelegate,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagManager: TagManager
) {
    fun build(order: OrderPlacedV2Created): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MKPOrderDetailViewModel(
                    order,
                    orderPlacedPagUseCase,
                    localStorageDelegate,
                    quantityUpdateUseCase,
                    tagManager
                ) as T
            }
        }
    }
}

class MKPOrderDetailViewModel(
    val order: OrderPlacedV2Created,
    private val orderPlacedPageUseCase: OrderPlacedPageUseCase,
    private val localStorageDelegate: LocalStorageDelegate,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    val listItemsBoughtMKP = ObservableArrayList<AutobindedViewModel>()
    private val disposablesMkpOrderDetails = CompositeDisposable()
    private var lastInvoiceUri: Uri? = null

    init {
        initPackages()
    }

    fun getItemDecoration(context: Context) = listOf(
        DividerItemDecoration(context, DividerItemDecoration.VERTICAL)
    )

    private fun initPackages() {
        listItemsBoughtMKP.apply {
            addAll(
                order.items.map { MKPOrderItemViewHolder(it.toProduct()) }
            )
        }

        disposablesMkpOrderDetails += orderPlacedPageUseCase.getOrderMkpDetails(
            order.id,
            resources.getString(R.string.days)
        )
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    it.shippingDetails?.urlTracking?.let { it1 -> urlTrackingForParcel.set(it1) }
                    _onEvent.value = TypeEventMKPOrderDetail.FetchDetailsEnded
                }, {
                Timber.e(it)
                _onEvent.value = TypeEventMKPOrderDetail.FetchDetailsEnded
            }
            )
    }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCleared() {
        super.onCleared()
        disposablesMkpOrderDetails.clear()
        GlobalScope.launch(backgroundDispatcher) {
            lastInvoiceUri?.let {
                localStorageDelegate.deleteFile(it)
            }
        }
    }

    val statusOrderMkp = order.toOriginalStringFr()

    val whereToDeliver = order.shippingDetails?.label ?: ""

    val customerName = order.getCustomerName()

    val customerAddress = order.getCustomerAddress()

    val sellerName = order.seller.name

    val shouldShowDeliveryFees = order.shippingDetails?.price != null

    val colorBackgroundTop = order.status.color

    val dateParcelPrevision = order.toDatePrevision()

    val shouldShowUserName = order.shippingDetails?.shippingTypeEnum != ShippingTypeEnum.RETPDV

    val shouldShowDateIndicative =
        order.status.shouldShowDateIndicative() && order.isDataAvailableToShowDateIndicative()

    val whichIconStatus = order.whichIconForStatus()

    var urlTrackingForParcel: ObservableString = ObservableString(
        order.shippingDetails?.urlTracking ?: ""
    )

    var titleWhereToDeliverSection = order.getTitleForWhereToDeliver()

    var iconForDeliveryMode = order.getIconForDeliveryMode()

    val canCancelOrder =
        order.status == PENDING && FeatureFlippingConfig.isMkpCancelEnabled()

    val canContactSeller = FeatureFlippingConfig.isContactMkpSellerEnabled()

    val isCancelOrderInProgress = ObservableBoolean(false)
    val isLoadingInvoiceInProgress = ObservableBoolean(false)

    private val _onEvent: MutableLiveData<TypeEventMKPOrderDetail> = MutableLiveData()
    val onEvent: LiveData<TypeEventMKPOrderDetail> = _onEvent

    fun openSellerContact() {
        _onEvent.value = TypeEventMKPOrderDetail.NavigateToSellerContact(
            order.id,
            order.seller.id
        )
    }

    fun openSellerMkpInfo() {
        _onEvent.value = TypeEventMKPOrderDetail.NavigateToSellerInfo(
            Seller(
                id = order.seller.id,
                name = order.seller.name,
            )
        )
    }

    fun makeTheSameOrderAgain() {
        _onEvent.value = TypeEventMKPOrderDetail.AskToMakeTheSameOrderAgain
    }

    fun askCancelOrderConfirmation() {
        _onEvent.value = TypeEventMKPOrderDetail.AskToCancelMkpOrder
    }

    fun cancelMkpOrder() {
        isCancelOrderInProgress.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            orderPlacedPageUseCase.cancelMkpOrder(order).onSuccess {
                _onEvent.postValue(TypeEventMKPOrderDetail.CancelMkpOrderSuccess)
            }.onFailure {
                _onEvent.postValue(TypeEventMKPOrderDetail.CancelMkpOrderFail)
            }.also {
                isCancelOrderInProgress.set(false)
            }
        }
    }

    fun downloadLastInvoice() {
        isLoadingInvoiceInProgress.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            lastInvoiceUri?.let {
                localStorageDelegate.deleteFile(it)
            }
            order.invoices.maxByOrNull {
                it.uploadDate
            }?.let { invoice ->
                val response = orderPlacedPageUseCase.downloadInvoice(
                    orderId = order.id,
                    invoiceId = invoice.id
                )
                response.mapCatching { input ->
                    localStorageDelegate.saveInvoiceFile(invoice.filename, input)
                }.onSuccess {
                    lastInvoiceUri = it
                    _onEvent.postValue(TypeEventMKPOrderDetail.ShareInvoiceFile(it))
                }.onFailure {
                    _onEvent.postValue(TypeEventMKPOrderDetail.DownloadInvoiceError)
                }
            } ?: _onEvent.postValue(TypeEventMKPOrderDetail.DownloadInvoiceError)
            isLoadingInvoiceInProgress.set(false)
        }
    }

    fun addProductsToCart() = viewModelScope.launch(backgroundDispatcher) {
        val productsWithQuantity = order.items.map { orderPlacedItem ->
            orderPlacedItem.toCartProduct(
                Seller(
                    order.seller.id,
                    order.seller.name,
                    null,
                    null
                )
            ) to orderPlacedItem.quantity
        }

        quantityUpdateUseCase.addAllToCart(productsWithQuantity)
        productsWithQuantity.forEach { (product, quantity) ->
            tagManager.tagAddToCart(
                product = product,
                newQuantity = quantity,
                oldQuantity = 0,
                form = TagManager.ADD_TO_CART_FROM.HISTORIC
            )
        }
        _onEvent.postValue(TypeEventMKPOrderDetail.ReorderSuccess)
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
                PriceFormatter.format(
                    countryLocale,
                    currency,
                    order.shippingDetails?.price!!
                )
            )
        }
    }
    txtView.text = ""
}

sealed class TypeEventMKPOrderDetail {
    object AskToMakeTheSameOrderAgain : TypeEventMKPOrderDetail()
    object AskToCancelMkpOrder : TypeEventMKPOrderDetail()
    object CancelMkpOrderFail : TypeEventMKPOrderDetail()
    object CancelMkpOrderSuccess : TypeEventMKPOrderDetail()
    object ReorderSuccess : TypeEventMKPOrderDetail()
    data class NavigateToSellerContact(val orderId: String, val sellerId: String) :
        TypeEventMKPOrderDetail()

    object FetchDetailsEnded : TypeEventMKPOrderDetail()

    object DownloadInvoiceError : TypeEventMKPOrderDetail()
    data class ShareInvoiceFile(val uri: Uri) : TypeEventMKPOrderDetail()
    data class NavigateToSellerInfo(val seller: Seller) : TypeEventMKPOrderDetail()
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
