package com.intermarche.moninter.ui.checkout.orderrecap

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.checkout.OrderResponse
import com.intermarche.moninter.domain.checkout.OrderResponse.OrderStatus.SENT_BO
import com.intermarche.moninter.domain.checkout.OrderResponse.OrderStatus.SENT_BO_TIMEOUT
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ui.checkout.packages.ShippingPackageItemViewModel
import com.intermarche.moninter.ui.checkout.recap.RecapDeliveryItemItm
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter

class SellerOrderRecapViewHolder(
    val order: OrderResponse.Order,
    val cartSeller: CartSeller,
    val pickedDeliveryMethod: DeliveryMethod?,
    val pickedTimeSlot: TimeSlot?,
    val pickedServiceProvider: ServiceProviderMetaData?,
    val tagManager: TagManager,
    override val layout: Int = R.layout.seller_order_recap_item_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val transactionId: String = order.id ?: ""

    val recapItems = ObservableArrayList<AutobindedViewModel>()
    val orderStatusTextRes: ObservableInt = ObservableInt(
        when (order.status) {
            SENT_BO -> R.string.order_recap_status_success
            SENT_BO_TIMEOUT -> R.string.order_recap_status_time_out
            else -> R.string.order_recap_status_fail
        },
    )

    val isOrderSuccessful = order.status in listOf(SENT_BO, SENT_BO_TIMEOUT)

    val itemsCountRes = R.string.checkout_footer_items_count
    val itemsCountArg = arrayOf(order.itemsCount)

    private val cashbackValue = order.usedLoyaltyAmount ?: 0.0
    val hasLoyaltyCashback = cashbackValue > 0
    val loyaltyCashback = PriceFormatter.format(price = -cashbackValue)

    private val discountValue = order.discountCodeAmount ?: 0.0
    val hasDiscount = discountValue > 0
    val discount = PriceFormatter.format(price = -discountValue)

    private val couponValue = order.voucherAmount ?: 0.0
    val hasCoupon = couponValue > 0
    val couponDiscount = PriceFormatter.format(price = -couponValue)

    private val briValue = order.totalBriAmount ?: 0.0
    val hasBri = briValue > 0
    val briAmount = PriceFormatter.format(price = -briValue)

    val hasPreparationFees = order.catalog == CatalogType.PDV &&
        order.deliveryType != Store.AccessMode.SHIPPING

    fun getPreparationTextColor(context: Context, isEnabled: Boolean) =
        order.deliveryCost?.toTextColor(context, isEnabled)

    fun getPreparationFeeAmount(context: Context) = order.deliveryCost?.let {
        if (it == 0.0) {
            context.getString(R.string.given_fee)
        } else {
            PriceFormatter.format(price = it)
        }
    }

    val hasDeliveryFees = (
        order.catalog == CatalogType.PDV &&
            order.deliveryType == Store.AccessMode.SHIPPING
        ) ||
        (
            order.catalog == CatalogType.MKP &&
                order.mkpShippingType?.type != ShippingTypeEnum.RETPDV
            )

    fun getDeliveryFeeAmount(context: Context) = order.deliveryCost?.toPriceWithFreeMention(context)
    fun getDeliveryFeeTextColor(context: Context, isEnabled: Boolean) =
        order.deliveryCost?.toTextColor(context, isEnabled)

    private val volumeExtraCostValue = order.volumeExtraCost ?: 0.0
    val hasLiquidFees = volumeExtraCostValue > 0.0
    val volumeExtraCost = PriceFormatter.format(price = volumeExtraCostValue)

    private val housingExtraCostValue = order.housingExtraCost ?: 0.0
    val hasFloorFees = housingExtraCostValue > 0.0
    val housingExtraCost = PriceFormatter.format(price = housingExtraCostValue)

    val totalItemAmount = PriceFormatter.format(price = order.amount)

    val paidAmount = PriceFormatter.format(price = order.paidAmount)

    init {
        getSellerRecapInfo()
    }

    private fun getSellerRecapInfo() {
        recapItems.clear()
        if (cartSeller.id == ITM_SELLER_ID) {
            pickedDeliveryMethod?.let {
                recapItems.add(
                    RecapDeliveryItemItm(
                        pickedTimeSlot,
                        it.accessMode,
                        pickedServiceProvider,
                        ShippingExtraCostViewModel(it),
                        this,
                        isEnabled = isOrderSuccessful,
                        isOrderRecap = true,
                        tagManager = tagManager,
                    ),
                )
            }
        } else {
            order.mkpShippingType?.let {
                recapItems.add(
                    ShippingPackageItemViewModel(
                        packId = 1,
                        timeToShip = null,
                        shippingType = it,
                        isEnabled = isOrderSuccessful,
                        isOrderRecapView = true,
                        days = resources.getString(R.string.days),
                    ),
                )
            }
        }
    }
}

private fun Double.toPriceWithFreeMention(context: Context): String = when (this) {
    0.0 -> context.getString(R.string.free_fee)
    else -> PriceFormatter.format(price = this)
}

private fun Double?.toTextColor(context: Context, isEnabled: Boolean): Int = ContextCompat.getColor(
    context,
    if (!isEnabled || this == null) {
        R.color.grey400
    } else if (this == 0.0) {
        R.color.positive_color
    } else {
        R.color.default_text_color
    },
)
