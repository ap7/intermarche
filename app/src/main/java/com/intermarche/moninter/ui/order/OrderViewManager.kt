package com.intermarche.moninter.ui.order

import android.text.Spannable
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.formatQuantity
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.isActive
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.resolveQuantity
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.product.ReadOnlyProductView
import com.intermarche.moninter.ui.shared.views.product.UiReadOnlyProduct
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale
import com.intermarche.moninter.utils.capitalize

class OrderViewManager(private val view: RecyclerView,
                       private val isEcommerceAvailable: Boolean,
                       onCancelOrderClicked: (orderNumber: String) -> Unit,
                       onAddReminderClicked: (order: OrderPlaced) -> Unit,
                       onDisplayInvoiceClicked: (invoiceUrl: String) -> Unit,
                       onRelaunchButtonClicked: () -> Unit
) {

    private val orderAdapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder(R.id.type_order_details_recap_item,
                       R.layout.order_details_list_recap_item
                ) { view -> OrderDetailsRecapView(view, isEcommerceAvailable, onCancelOrderClicked, onAddReminderClicked, onDisplayInvoiceClicked, onRelaunchButtonClicked) },
                Binder(R.id.type_read_only_product_item,
                       R.layout.product_list_item_read_only
                ) { view -> ReadOnlyProductView(view, true) }
        )).also { view.adapter = it }
    }

    init {
        view.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }

    fun setData(order: OrderPlaced, remoteOrderStatusConfig: RemoteOrderStatusConfig?) {
        val resources = AndroidResources(view.context)
        val itemList = mutableListOf<Item>(order.toUiOrderDetailsRecap(resources, remoteOrderStatusConfig = remoteOrderStatusConfig))
                .apply { addAll(order.toProductList(resources = resources)) }

        orderAdapter.setItems(itemList)
    }

    fun startLoading() {
        cancelButton()?.startAnimation()
    }

    fun endLoading() {
        cancelButton()?.revertAnimation()
    }

    private fun cancelButton(): LoadingButton? {
        return view.findViewHolderForAdapterPosition(0)?.itemView?.findViewById(R.id.order_details_cancel_button)
    }
}

fun OrderPlaced.toUiOrderDetailsRecap(resources: AndroidResources,
                                      locale: Locale = Locale.getDefault(),
                                      remoteOrderStatusConfig: RemoteOrderStatusConfig? = null) =
        UiOrderDetailsRecap(recapItem = this,
                            orderNumber = orderNumber,
                            statusLabel = toStatusLabel(resources, remoteOrderStatusConfig),
                            statusColorRes = toStatusColorRes(resources, remoteOrderStatusConfig),
                            pickUpDateTime = toPickUpDateTimeLabel(locale),
                            accessModeLabel = deliveryMethod.toLabel(resources),
                            accessModeImageRes = deliveryMethod.toImageRes(),
                            storeLabel = this.getStoreLabel(resources),
                            storeAddress = storeAddress,
                            paymentLabel = toPaymentLabel(resources),
                            cartDetails = toCartDetails(resources, locale),
                            shouldShowCancellationStatus = isActive,
                            isCancelable = isCancelable,
                            canHaveEventReminder = canHaveReminder,
                            canDisplayInvoice = canDisplayInvoice,
                            canDisplayBarcode = canDisplayBarcode,
                            canDisplayRelaunchOrder = canDisplayRelaunchOrder,
                            invoiceUrl = invoiceUrl)

fun OrderPlaced.toProductList(locale: Locale = Locale.getDefault(),
                              resources: AndroidResources): List<UiReadOnlyProduct> = items.map { it.toProduct(locale, currency, resources) }

fun OrderPlaced.Item.toProduct(locale: Locale, currency: Currency, resources: AndroidResources): UiReadOnlyProduct {
    return UiReadOnlyProduct(product = product,
                             description = decorateLabel,
                             imageUrl = imageUrl,
                             totalPriceLabel = decorateTotalPrice(resources, locale, currency),
                             totalInitialPriceLabel = decoratePriceBeforeDiscount(locale, currency),
                             quantityLabel = getQuantityLabel(locale),
                             locale = locale,
                             currency = currency,
                             resources = resources,
                             quantityIncrementCount = quantityIncrementCount,
                             status = "")
}


internal val OrderPlaced.canHaveReminder: Boolean
    get() = when (status) {
        Status.PENDING_VALIDATION,
        Status.READY,
        Status.IN_PREPARATION,
        Status.CONFIRMED -> true
        else -> false
    }

internal val OrderPlaced.canDisplayInvoice: Boolean
    get() = status == Status.DELIVERED && !invoiceUrl.isNullOrEmpty()

internal val OrderPlaced.canDisplayRelaunchOrder: Boolean
    get() = status in listOf(Status.DELIVERED, Status.DENIED, Status.CANCELED, Status.CONTACT_STORE)

private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM 'à' HH:mm")
internal fun OrderPlaced.toCreationDateTimeLabel(locale: Locale = Locale.getDefault()): String {
    return creationDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize()
}

fun OrderPlaced.Item.getQuantityLabel(locale: Locale): String = when (type) {
    Product.ProductType.PVI -> formatQuantity(resolveQuantity(firstQuantityIncrement, quantityIncrement, quantityIncrementCount), type, locale)
    Product.ProductType.PPV, Product.ProductType.PUV, Product.ProductType.PUP, Product.ProductType.PU -> quantityIncrementCount.toString()
}

val OrderPlaced.Item.decorateLabel
        : CharSequence
    get() = decorateLabel(label, brand)

fun OrderPlaced.Item.decorateTotalPrice(resources: AndroidResources, locale: Locale, currency: Currency)
        : Spannable {
    return decoratePrice(amountPaid, locale, currency, resources, null)
}

fun OrderPlaced.Item.decoratePriceBeforeDiscount(locale: Locale, currency: Currency): Spannable? {
    return product?.decoratePriceBeforeDiscount(locale, currency, quantityIncrementCount)
}
