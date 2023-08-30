package com.intermarche.moninter.ui.store.delivery

import android.content.Context
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.databinding.DeliverySlotBagManagementBinding
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.Day
import com.intermarche.moninter.domain.store.delivery.availableSlots
import com.intermarche.moninter.domain.store.delivery.format
import com.intermarche.moninter.domain.store.delivery.unavailableSlots
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.UiDeliverySlotDesc
import com.intermarche.moninter.ui.checkout.delivery.DeliverySlotDescView
import com.intermarche.moninter.ui.checkout.delivery.OwnBagsItemViewModel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.TimeSlotDividerItemDecoration
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import org.threeten.bp.LocalDate

class TimeSlotsView(
    private val view: RecyclerView,
    private val accessMode: AccessMode,
    private val isInSingleMode: Boolean = false,
    private val days: List<Day>,
    onDeliverySlotSelected: ((UiTimeSlotItem) -> Unit)? = null,
    private val onLegalNoticeMoreInfo: (() -> Unit)? = null,
    private val shippingExtraCostViewModel: ShippingExtraCostViewModel?,
    private val price: Double? = null,
    private val bagsItemViewModel: OwnBagsItemViewModel? = null,
    val tagManager: TagManager,
) {

    private val adapter by unsafeLazy {
        val also = ArrayAdapter(
            MixedDelegate(
                Binder(
                    R.id.type_delivery_slot_legal,
                    R.layout.delivery_slot_legal_notice,
                ) { view -> LegalNoticeView(view) { onLegalNoticeMoreInfo?.invoke() } },
                Binder(
                    R.id.type_delivery_slot_desc,
                    R.layout.delivery_slot_desc,
                ) { view -> DeliverySlotDescView(view) },
                Binder(
                    R.id.type_delivery_slot_bag_management,
                    R.layout.delivery_slot_bag_management,
                ) { view -> BagManagementView(view) },
                Binder(
                    R.id.type_delivery_slot_item,
                    R.layout.delivery_slot_list_item,
                ) { view -> TimeSlotItemView(view, onDeliverySlotSelected, tagManager) },
                Binder(
                    R.id.type_delivery_slot_header,
                    R.layout.delivery_slot_list_header,
                ) { view -> HeaderView(view, accessMode) },
                Binder(
                    R.id.type_delivery_slot_bonus_expiration,
                    R.layout.delivery_slot_ac_warrning,
                ) { view -> BonusExpirationErrorMessageView(view) },
                Binder<Item, ClosedRayonErrorMessage>(
                    R.id.type_delivery_slot_closed_rayon,
                    R.layout.delivery_slots_error_message,
                ) { view ->
                    ClosedRayonErrorMessageView(view)
                },
            ),
        ).also { view.adapter = it }
        also
    }

    init {
        view.apply {
            layoutManager = GridLayoutManager(context, 3).apply {
                spanSizeLookup = object : SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int =
                        when (adapter?.getItemViewType(position)) {
                            R.id.type_delivery_slot_item -> 1
                            else -> 3
                        }
                }
            }
            addItemDecoration(TimeSlotDividerItemDecoration(context))
        }
        setData(days)
    }

    private fun setData(items: Collection<Day>) {
        val listItems = items.fold(mutableListOf<Item>()) { acc, day ->
            acc.apply {
                add(Header(day))
                val closedRayons = day.getClosedRayons()
                if (!closedRayons.isEmpty() && day.availableSlots.isNotEmpty()) {
                    add(ClosedRayonErrorMessage())
                }
                day.availableSlots.takeIf { it.isNotEmpty() }?.let {
                    it.forEach { slot -> add(UiTimeSlotItem(slot, closedRayons)) }
                }
            }
        }
        listItems.add(
            0,
            if (accessMode == AccessMode.SHIPPING) {
                LegalNoticeItem()
            } else {
                UiDeliverySlotDesc(
                    accessMode,
                    isInSingleMode,
                    AndroidResources(view.context),
                    price,
                    shippingExtraCostViewModel,
                )
            },
        )

        bagsItemViewModel?.let {
            if (it.visible) {
                listItems.add(1, BagManagementItem(it))
            }
        }

        adapter.setItems(listItems, notifyChanges = true)
    }

    fun updateSelected(slotId: Int?) {
        adapter.getItems().forEachIndexed { index, item ->
            if (item is UiTimeSlotItem) {
                val selected = item.slot.id == slotId
                if (item.selected != selected) {
                    item.selected = selected
                    adapter.notifyItemChanged(index)
                }
            }
        }
    }

    fun onResume() {
        bagsItemViewModel?.let {
            it.onResume()
            if (it.visible &&
                adapter.itemCount > 1 &&
                adapter.getItemViewType(1) != R.id.type_delivery_slot_bag_management
            ) {
                setData(days)
            }
        }
    }

    /* ***************** */
    /*       VIEWS      */
    /* ***************** */

    data class Header(val day: Day) : Item {
        override val viewType = R.id.type_delivery_slot_header
    }

    class HeaderView(override val view: View, val accessMode: AccessMode) :
        ViewHolderDelegate<Header> {
        private val oldContainer = view.findViewById<View>(R.id.delivery_slot_header_old_format)
        private val newContainer = view.findViewById<View>(R.id.delivery_slot_header_new_format)
        private val day = view.findViewById<TextView>(R.id.delivery_slot_picker_day)
        private val count = view.findViewById<TextView>(R.id.delivery_slot_picker_slots_count)

        private val dayOfWeek = view.findViewById<TextView>(R.id.delivery_slot_picker_day_of_week)
        private val dayNewFormat =
            view.findViewById<TextView>(R.id.delivery_slot_picker_day_new_format)
        private val countNewFormat =
            view.findViewById<TextView>(R.id.delivery_slot_picker_slots_count_new_format)

        override fun bindItem(item: Header) {
            if (accessMode == AccessMode.SHIPPING) {
                newContainer.show()
                oldContainer.go()
                dayOfWeek.apply {
                    val dayOfWeek = item.day.toDayOfWeek(AndroidResources(view.context))
                    if (dayOfWeek.isEmpty()) {
                        dayNewFormat.go()
                        wording = item.day.format()
                    } else {
                        dayNewFormat.show()
                        wording = dayOfWeek
                        dayNewFormat.text = item.day.format()
                    }
                }
                countNewFormat.wording =
                    item.day.toSlotsAvailableCount(AndroidResources(view.context))
            } else {
                newContainer.go()
                oldContainer.show()
                day.wording = item.day.format()
                count.wording = item.day.toSlotsAvailableCount(AndroidResources(view.context))
            }
        }
    }

    class BonusExpirationErrorMessage : Item {
        override val viewType = R.id.type_delivery_slot_bonus_expiration
    }

    class ClosedRayonErrorMessage : Item {
        override val viewType = R.id.type_delivery_slot_closed_rayon
    }

    class ClosedRayonErrorMessageView(override val view: View) :
        ViewHolderDelegate<ClosedRayonErrorMessage> {
        override fun bindItem(item: ClosedRayonErrorMessage) {}
    }

    class BonusExpirationErrorMessageView(override val view: View) :
        ViewHolderDelegate<BonusExpirationErrorMessage> {
        override fun bindItem(item: BonusExpirationErrorMessage) {}
    }

    class BagManagementItem(val viewModel: OwnBagsItemViewModel) : Item {
        override val viewType = R.id.type_delivery_slot_bag_management
    }

    class BagManagementView(override val view: View) : ViewHolderDelegate<BagManagementItem> {
        val bindings = DeliverySlotBagManagementBinding.bind(view)

        override fun bindItem(item: BagManagementItem) {
            bindings.model = item.viewModel
            bindings.executePendingBindings()
        }
    }

    class LegalNoticeItem : Item {
        override val viewType = R.id.type_delivery_slot_legal
    }

    class LegalNoticeView(override val view: View, private val onMoreInfoClicked: () -> Unit) :
        ViewHolderDelegate<LegalNoticeItem> {
        override fun bindItem(item: LegalNoticeItem) {
            view.setOnClickListener {
                onMoreInfoClicked.invoke()
            }
        }
    }
}

// TODO: test
fun Day.toSlotsAvailableCount(resources: AndroidResources) = when {
    unavailableSlots.size == timeSlots.size -> resources.getString(
        R.string.delivery_slot_picker_list_header_unavailable,
    )
    availableSlots.isEmpty() -> resources.getString(R.string.delivery_slot_picker_list_header_full)
    else -> resources.getString(R.string.delivery_shipping_slots_left, availableSlots.size)
}

fun Day.toDayOfWeek(resources: AndroidResources): String {
    val today = LocalDate.now()
    return if (date.toEpochDay() == today.toEpochDay()) {
        resources.getString(R.string.today)
    } else if (date.toEpochDay() == today.toEpochDay() + 1) {
        resources.getString(R.string.tomorrow)
    } else {
        ""
    }
}

internal fun DeliveryMethod.toTitle(context: Context) =
    accessMode.toLabel(AndroidResources(context))
