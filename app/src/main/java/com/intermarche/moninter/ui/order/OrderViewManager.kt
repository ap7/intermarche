package com.intermarche.moninter.ui.order

import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.storeLabel
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

class OrderViewManager(private val view: RecyclerView) {

    private val orderAdapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder(R.id.type_order_details_recap_item,
                       R.layout.order_details_list_recap_item,
                       { view -> OrderDetailsRecapView(view) }
                )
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

    fun setData(order: OrderPlaced) {
        orderAdapter.setItems(listOf(order.toUiOrderDetailsRecap(AndroidResources(view.context))))
    }
}

fun OrderPlaced.toUiOrderDetailsRecap(resources: AndroidResources,
                                      locale: Locale = Locale.getDefault()): UiOrderDetailsRecap {
    return UiOrderDetailsRecap(recapItem = this,
                               statusLabel = toStatusLabel(resources),
                               statusColorRes = toStatusColorRes(),
                               pickUpDateTime = toPickUpDateTimeLabel(locale),
                               accessModeLabel = deliveryMethod.toLabel(resources),
                               accessModeImageRes = deliveryMethod.toImageRes(),
                               storeLabel = storeLabel,
                               paymentLabel = toPaymentLabel(resources),
                               cartDetails = toCartDetails(resources, locale))
}

private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM 'à' HH:mm")
internal fun OrderPlaced.toCreationDateTimeLabel(locale: Locale = Locale.getDefault()): String {
    return creationDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize()
}
