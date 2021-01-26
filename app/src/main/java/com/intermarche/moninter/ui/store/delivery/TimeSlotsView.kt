package com.intermarche.moninter.ui.store.delivery

import android.content.Context
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.availableSlots
import com.intermarche.moninter.domain.store.delivery.format
import com.intermarche.moninter.domain.store.delivery.unavailableSlots
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.Day
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.delivery.DeliverySlotDescView
import com.intermarche.moninter.ui.checkout.UiDeliverySlotDesc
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
import org.threeten.bp.ZonedDateTime

class TimeSlotsView(private val view: RecyclerView,
                    private val accessMode: AccessMode,
                    private val isInSingleMode: Boolean = false,
                    days: List<Day>,
                    private val benefitExpirationDate: ZonedDateTime? = null,
                    onDeliverySlotSelected: ((UiTimeSlotItem) -> Unit)? = null,
                    private val shippingExtraCostViewModel: ShippingExtraCostViewModel?,
                    private val price: Double? = null,
                    private val onNeedBagUpdate: ((Boolean) -> Unit)? = null,
                    private val isMovingForThePlanet: Boolean = false,
                    val tagManager: TagManager) {

    private val adapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder<Item, UiDeliverySlotDesc>(R.id.type_delivery_slot_desc,
                                                 R.layout.delivery_slot_desc,
                                                 { view -> DeliverySlotDescView(view) }
                ),
                Binder<Item, BagManagementItem>(R.id.type_delivery_slot_bag_management,
                                                R.layout.delivery_slot_bag_management,
                                                { view -> BagManagementView(view, onNeedBagUpdate, tagManager) }
                ),
                Binder<Item, UiTimeSlotItem>(R.id.type_delivery_slot_item,
                                             R.layout.delivery_slot_list_item,
                                             { view -> TimeSlotItemView(view, onDeliverySlotSelected) }
                ),
                Binder<Item, Header>(R.id.type_delivery_slot_header,
                                     R.layout.delivery_slot_list_header,
                                     { view -> HeaderView(view, accessMode) }
                ),
                Binder<Item, BonusExpirationErrorMessage>(R.id.type_delivery_slot_bonus_expiration,
                                                          R.layout.delivery_slot_ac_warrning
                                                          , { view -> BonusExpirationErrorMessageView(view) }),
                Binder<Item, ClosedRayonErrorMessage>(R.id.type_delivery_slot_closed_rayon,
                                                      R.layout.delivery_slots_error_message,
                                                      { view ->
                                                          ClosedRayonErrorMessageView(view)
                                                      })
        )).also { view.adapter = it }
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

    private fun setData(items: Collection<DeliveryMethod.Day>) {
        var isLoyaltyWarningAlreadyShown = false
        val listItems = items.fold(mutableListOf<Item>()) { acc, day ->
            acc.apply {
                if (!FeatureFlippingConfig.isExpiredAdvantagesTimeslotEnabled()) {
                    benefitExpirationDate?.let {
                        if (!isLoyaltyWarningAlreadyShown && it.toLocalDate().isBefore(day.date) && day.availableSlots.isNotEmpty()) {
                            add(BonusExpirationErrorMessage())
                            isLoyaltyWarningAlreadyShown = true
                        }
                    }
                }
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
        listItems.add(0, UiDeliverySlotDesc(accessMode, isInSingleMode, AndroidResources(view.context), price, shippingExtraCostViewModel,isInStoreView = true))

        if (accessMode == AccessMode.DRIVE && FeatureFlippingConfig.isBagManagementEnabled()) {
            onNeedBagUpdate?.let { it(true) } // init needBag to true if FF is true
            if (isMovingForThePlanet) {
                listItems.add(1, BagManagementItem())
            }
        }

        adapter.setItems(listItems, notifyChanges = false)
    }

    fun updateSelected(slot: DeliveryMethod.TimeSlot?) {
        adapter.getItems().forEachIndexed { index, item ->
            if (item is UiTimeSlotItem) {
                val selected = item.slot == slot
                if (item.selected != selected) {
                    item.selected = selected
                    adapter.notifyItemChanged(index)
                }
            }
        }
    }

    /* ***************** */
    /*       VIEWS      */
    /* ***************** */

    data class Header(val day: Day) : Item {
        override val viewType = R.id.type_delivery_slot_header
    }

    class HeaderView(override val view: View, val accessMode: AccessMode) : ViewHolderDelegate<Header> {
        private val oldContainer = view.findViewById<View>(R.id.delivery_slot_header_old_format)
        private val newContainer = view.findViewById<View>(R.id.delivery_slot_header_new_format)
        private val day = view.findViewById<TextView>(R.id.delivery_slot_picker_day)
        private val count = view.findViewById<TextView>(R.id.delivery_slot_picker_slots_count)

        private val dayOfWeek = view.findViewById<TextView>(R.id.delivery_slot_picker_day_of_week)
        private val dayNewFormat = view.findViewById<TextView>(R.id.delivery_slot_picker_day_new_format)
        private val countNewFormat = view.findViewById<TextView>(R.id.delivery_slot_picker_slots_count_new_format)

        override fun bindItem(item: Header) {
            if (FeatureFlippingConfig.isLadEnabled() && accessMode == AccessMode.SHIPPING){
                newContainer.show()
                oldContainer.go()
                dayOfWeek.apply {
                    val dayOfWeek = item.day.toDayOfWeek(AndroidResources(view.context))
                    if (dayOfWeek.isEmpty()){
                        dayNewFormat.go()
                        wording = item.day.format()
                    } else {
                        dayNewFormat.show()
                        wording = dayOfWeek
                        dayNewFormat.text = item.day.format()
                    }
                }
                countNewFormat.wording = item.day.toSlotsAvailableCount(AndroidResources(view.context))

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

    class ClosedRayonErrorMessageView(override val view: View) : ViewHolderDelegate<ClosedRayonErrorMessage> {
        override fun bindItem(item: ClosedRayonErrorMessage) { }
    }

    class BonusExpirationErrorMessageView(override val view: View) : ViewHolderDelegate<BonusExpirationErrorMessage> {
        override fun bindItem(item: BonusExpirationErrorMessage) { }
    }

    class BagManagementItem : Item {
        override val viewType = R.id.type_delivery_slot_bag_management
    }

    class BagManagementView(override val view: View, private val onNeedBagUpdate: ((Boolean) -> Unit)?, private val tagManager: TagManager) : ViewHolderDelegate<BagManagementItem> {
        override fun bindItem(item: BagManagementItem) {
            val switchView = view.findViewById<SwitchCompat>(R.id.delivery_slot_moving_for_the_planet_switch)
            onNeedBagUpdate?.let {
                switchView.setOnCheckedChangeListener { _, newValue ->
                    it(!newValue)
                    val context = view.context
                    if (newValue) {
                        tagManager.tagEvent(context, appellant = context.getString(R.string.interaction_drive_move_for_planet_yes), eventLabel = null)
                    } else {
                        tagManager.tagEvent(context, appellant = context.getString(R.string.interaction_drive_move_for_planet_no), eventLabel = null)
                    }
                }
            }
        }
    }
}

//TODO: test
fun DeliveryMethod.Day.toSlotsAvailableCount(resources: AndroidResources) = when {
    unavailableSlots.size == timeSlots.size -> resources.getString(R.string.delivery_slot_picker_list_header_unavailable)
    availableSlots.isEmpty() -> resources.getString(R.string.delivery_slot_picker_list_header_full)
    else -> if (!FeatureFlippingConfig.isLadEnabled()){
        resources.getString(R.string.delivery_slot_picker_list_header_count, availableSlots.size, timeSlots.size)
    } else {
        resources.getString(R.string.delivery_shipping_slots_left, availableSlots.size)
    }
}

fun DeliveryMethod.Day.toDayOfWeek(resources: AndroidResources) : String {
    val today = LocalDate.now()
    return if (date.toEpochDay() == today.toEpochDay()){
        resources.getString(R.string.today)
    } else if (date.toEpochDay() == today.toEpochDay() + 1){
        resources.getString(R.string.tomorrow)
    } else {
        ""
    }
}


internal fun DeliveryMethod.toTitle(context: Context) = accessMode.toLabel(AndroidResources(context))
