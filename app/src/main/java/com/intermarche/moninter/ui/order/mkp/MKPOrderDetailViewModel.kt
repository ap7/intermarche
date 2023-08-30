package com.intermarche.moninter.ui.order.mkp

import android.content.Context
import android.net.Uri
import android.widget.TextView
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.shouldShowDateIndicative
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderStatus
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.order.local.LocalStorageDelegate
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Currency

class MKPOrderDetailViewModelFactoryBuilder(
    private val orderPlacedPagUseCase: OrderPlacedPageUseCase,
    private val localStorageDelegate: LocalStorageDelegate,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagManager: TagManager,
) {
    fun build(orderId: String): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MKPOrderDetailViewModel(
                    orderId,
                    orderPlacedPagUseCase,
                    localStorageDelegate,
                    quantityUpdateUseCase,
                    tagManager,
                ) as T
            }
        }
    }
}

@Suppress("TooManyFunctions")
class MKPOrderDetailViewModel(
    val orderId: String,
    private val orderPlacedPageUseCase: OrderPlacedPageUseCase,
    private val localStorageDelegate: LocalStorageDelegate,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _onEvent: MutableLiveData<TypeEventMKPOrderDetail> = MutableLiveData()
    val onEvent: LiveData<TypeEventMKPOrderDetail> = _onEvent

    var order: OrderPlacedV2Created? = null
    val deliveryFees = ObservableField(0.0)
    val listItemsBoughtMKP = ObservableArrayList<AutobindedViewModel>()
    private var lastInvoiceUri: Uri? = null
    val statusOrderMkp = ObservableInt(R.string.empty)
    val whereToDeliver = ObservableString("")
    val customerName = ObservableString("")
    val customerAddress = ObservableString("")
    val sellerName = ObservableString("")
    val shouldShowDeliveryFees = ObservableBoolean(false)
    val colorBackgroundTop = ObservableInt(OrderStatus.UNKNOWN.color)
    val dateParcelPrevision = ObservableField<ZonedDateTime>()
    val shouldShowUserName = ObservableBoolean(false)
    val shouldShowDateIndicative = ObservableBoolean(false)
    val whichIconStatus = ObservableInt(R.drawable.ic_commande_enregistree)
    val urlTrackingForParcel = ObservableString("")
    val canRateSeller = ObservableBoolean(false)
    val titleWhereToDeliverSection = ObservableInt(R.string.mkp_detail_where_delivery_pdv)
    val iconForDeliveryMode = ObservableInt(R.drawable.ic_drive)
    val canCancelOrder = ObservableBoolean(false)
    val canContactSeller by lazy { FeatureFlippingConfig.isContactMkpSellerEnabled() }
    val isCancelOrderInProgress = ObservableBoolean(false)
    val canConfirmOrderReception = ObservableBoolean(false)
    val isConfirmOrderInProgress = ObservableBoolean(false)
    val itemsCount = ObservableInt(0)
    val price = ObservableField(0.0)
    val isLoading = ObservableBoolean(false)
    val emptyStateViewHolder = ObservableField<EmptyStateViewModel>()

    init {
        fetchOrderDetails()
    }

    fun getItemDecoration(context: Context) = listOf(
        DividerItemDecoration(context, DividerItemDecoration.VERTICAL),
    )

    fun fetchOrderDetails(showSuccessPopup: Boolean = false) {
        isLoading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            orderPlacedPageUseCase.getOrderMkpDetails(
                orderId,
                resources.getString(R.string.days),
            ).onSuccess {
                withContext(Dispatchers.Main) {
                    emptyStateViewHolder.set(null)
                    displayDetails(it)
                    isLoading.set(false)
                    if (FeatureFlippingConfig.isRateMkpSellerEnabled() && showSuccessPopup &&
                        canRateSeller.get()
                    ) {
                        _onEvent.postValue(TypeEventMKPOrderDetail.OpenSellerRatingPopup)
                    }
                }
            }.onFailure {
                withContext(Dispatchers.Main) {
                    emptyStateViewHolder.set(
                        EmptyStateViewModel(
                            titleRes = it.toCommonErrorStringRes(),
                            imageRes = R.drawable.img_warning_connect,
                            actions = listOf(
                                ActionViewModel(
                                    actionRes = R.string.retry,
                                    onClick = { fetchOrderDetails(showSuccessPopup) },
                                ),
                            ),
                        ),
                    )
                    Timber.e(it)
                    isLoading.set(false)
                    _onEvent.value = TypeEventMKPOrderDetail.FetchDetailsEnded
                }
            }
        }
    }

    private fun displayDetails(order: OrderPlacedV2Created) {
        this.order = order
        deliveryFees.set(order.shippingDetails?.price)
        statusOrderMkp.set(order.toOriginalStringRes())
        whereToDeliver.set(order.shippingDetails?.label ?: "")
        customerName.set(order.getCustomerName())
        customerAddress.set(order.getCustomerAddress())
        sellerName.set(order.seller.name ?: "")
        shouldShowDeliveryFees.set(order.shippingDetails?.price != null)
        colorBackgroundTop.set(order.status.color)
        dateParcelPrevision.set(order.toDatePrevision())
        shouldShowUserName.set(order.shippingDetails?.shippingTypeEnum != ShippingTypeEnum.RETPDV)
        shouldShowDateIndicative.set(
            order.status.shouldShowDateIndicative() && order.isDataAvailableToShowDateIndicative(),
        )
        whichIconStatus.set(order.whichIconForStatus())
        titleWhereToDeliverSection.set(order.getTitleForWhereToDeliver())
        iconForDeliveryMode.set(order.getIconForDeliveryMode())
        canCancelOrder.set(
            order.status == OrderStatus.PENDING &&
                FeatureFlippingConfig.isMkpCancelEnabled(),
        )
        canConfirmOrderReception.set(
            order.status in listOf(
                OrderStatus.DELIVERY_IN_PROGRESS,
                OrderStatus.PREPARED,
            ) && FeatureFlippingConfig.isConfirmMkpOrderEnabled(),
        )
        canRateSeller.set(
            FeatureFlippingConfig.isRateMkpSellerEnabled() &&
                order.sellerRating == null &&
                order.status in listOf(OrderStatus.CLOSED, OrderStatus.DELIVERED),
        )
        listItemsBoughtMKP.clear()
        listItemsBoughtMKP.addAll(
            order.items.map { MKPOrderItemViewHolder(it.toProduct()) },
        )
        order.shippingDetails?.urlTracking?.let { it1 -> urlTrackingForParcel.set(it1) }
        price.set(order.amount)
        itemsCount.set(order.itemCount)
        _onEvent.value = TypeEventMKPOrderDetail.FetchDetailsEnded
    }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCleared() {
        super.onCleared()
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            lastInvoiceUri?.let {
                localStorageDelegate.deleteFile(it)
            }
        }
    }

    fun openSellerContact() {
        order?.let {
            _onEvent.value = TypeEventMKPOrderDetail.NavigateToSellerContact(
                it.id,
                it.seller.id,
            )
        }
    }

    fun openSellerMkpInfo() {
        order?.let {
            _onEvent.value = TypeEventMKPOrderDetail.NavigateToSellerInfo(
                Seller(
                    id = it.seller.id,
                    name = it.seller.name,
                ),
            )
        }
    }

    fun makeTheSameOrderAgain() {
        _onEvent.value = TypeEventMKPOrderDetail.AskToMakeTheSameOrderAgain
    }

    fun askCancelOrderConfirmation() {
        _onEvent.value = TypeEventMKPOrderDetail.AskToCancelMkpOrder
    }

    fun cancelMkpOrder() {
        order?.let {
            isCancelOrderInProgress.set(true)
            viewModelScope.launch(backgroundDispatcher) {
                orderPlacedPageUseCase.cancelMkpOrder(it).onSuccess {
                    _onEvent.postValue(TypeEventMKPOrderDetail.CancelMkpOrderSuccess)
                }.onFailure {
                    _onEvent.postValue(TypeEventMKPOrderDetail.CancelMkpOrderFail)
                }.also {
                    isCancelOrderInProgress.set(false)
                }
            }
        }
    }

    fun downloadLastInvoice() {
        order?.let { orderDetails ->
            isLoading.set(true)
            viewModelScope.launch(backgroundDispatcher) {
                lastInvoiceUri?.let {
                    localStorageDelegate.deleteFile(it)
                }
                orderDetails.invoices.maxByOrNull {
                    it.uploadDate
                }?.let { invoice ->
                    val response = orderPlacedPageUseCase.downloadInvoice(
                        orderId = orderDetails.id,
                        invoiceId = invoice.id,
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
                isLoading.set(false)
            }
        }
    }

    fun confirmOrderReception() {
        isConfirmOrderInProgress.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            orderPlacedPageUseCase.confirmOrderReception(orderId)
                .onSuccess {
                    fetchOrderDetails(true)
                }
                .onFailure {
                    Timber.e(it)
                    _onEvent.postValue(
                        TypeEventMKPOrderDetail.ConfirmOrderReceptionError(it),
                    )
                }.also {
                    isConfirmOrderInProgress.set(false)
                }
        }
    }

    fun addProductsToCart() {
        order?.let {
            viewModelScope.launch(backgroundDispatcher) {
                val productsWithQuantity = it.items.map { orderPlacedItem ->
                    orderPlacedItem.toCartProduct(
                        Seller(
                            it.seller.id,
                            it.seller.name,
                            null,
                            null,
                        ),
                    ) to orderPlacedItem.quantity
                }

                quantityUpdateUseCase.addAllToCart(productsWithQuantity)
                productsWithQuantity.forEach { (product, quantity) ->
                    tagManager.tagAddToCart(
                        product = product,
                        newQuantity = quantity,
                        oldQuantity = 0,
                        from = AddToCartFrom.HISTORIC,
                    )
                }
                _onEvent.postValue(TypeEventMKPOrderDetail.ReorderSuccess)
            }
        }
    }

    fun getLayoutManager(context: Context) =
        LinearLayoutManager(context, RecyclerView.VERTICAL, false)
}

@BindingAdapter("getDatePrevision")
fun getDatePrevision(txtView: TextView, creationDate: ZonedDateTime?) {
    creationDate?.let {
        txtView.text = txtView.context.getString(
            R.string.mkp_detail_delivery_time,
            DateFormatter.formatParcelTag(it),
        )
    }
}

@BindingAdapter("mkpOrderItemCount", "mkpOrderPrice")
fun getCartDetails(txtView: TextView, itemCount: Int, amount: Double) {
    if (itemCount == 0) {
        txtView.text = txtView.context.getString(R.string.shopping_cart_item_zero_count)
    } else {
        txtView.text = txtView.context.getString(
            R.string.mkp_detail_productnb_price,
            txtView.context.resources.getQuantityString(
                R.plurals.shopping_cart_item_count,
                itemCount,
                itemCount,
            ),
            PriceFormatter.format(countryLocale, currency, amount),
        )
    }
}

@BindingAdapter("getDeliveryFees")
fun getDeliveryFees(txtView: TextView, price: Double?) {
    if (price != null) {
        return if (price == 0.0) {
            txtView.text = ""
        } else {
            txtView.text = txtView.resources.getString(
                R.string.mkp_detail_delivery_fees,
                PriceFormatter.format(
                    countryLocale,
                    currency,
                    price,
                ),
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
    data class ConfirmOrderReceptionError(val throwable: Throwable) : TypeEventMKPOrderDetail()
    object OpenSellerRatingPopup : TypeEventMKPOrderDetail()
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
    var totalPriceLabel: Double?,
)
