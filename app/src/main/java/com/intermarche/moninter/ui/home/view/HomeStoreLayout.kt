package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Group
import com.intermarche.moninter.R
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.getNextExceptionalDateLabel
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.showPopupMenu
import java.lang.System.currentTimeMillis
import org.threeten.bp.format.DateTimeFormatter

class HomeStoreLayout(context: Context, attrs: AttributeSet? = null) :
    ConstraintLayout(context, attrs) {

    private val storeNameView by bindView<TextView>(R.id.home_store_name)
    private val storeSchedulesView by bindView<TextView>(R.id.home_store_schedules)
    private val storeSchedulesExceptionalView by bindView<TextView>(R.id.home_store_schedules_exceptional)
    private val homeStoreMore by bindView<View>(R.id.home_store_more)
    private val nextTimeSlotGroup by bindView<Group>(R.id.next_time_slot_group)
    private val nextTimeSlotTitle by bindView<TextView>(R.id.next_time_slot_title)
    private val nextTimeSlotView by bindView<TextView>(R.id.next_time_slot)
    private val nextTimeSlotImageView by bindView<ImageView>(R.id.next_time_slot_image)
    private val nextLadTimeSlotGroup by bindView<Group>(R.id.next_lad_time_slot_group)
    private val nextLadTimeSlotText by bindView<TextView>(R.id.next_lad_time_slot)

    fun bindStore(
        store: Store,
        onChangeStoreClickListener: () -> Unit,
        onStoreDetailsClickListener: () -> Unit,
        onTimeSlotsClickListener: () -> Unit
    ) {

        storeNameView.wording = store.fullStoreName

        store.computeOpenTillMessage(context, currentTimeMillis(), true).let {
            if (it == null) {
                storeSchedulesView.go()
            } else {
                storeSchedulesView.wording = it.toHtmlSpanned()
                storeSchedulesView.show()
            }
        }

        store.getNextExceptionalDateLabel(context).let {
            if (it.isBlank()) {
                storeSchedulesExceptionalView.go()
            } else {
                storeSchedulesExceptionalView.wording = it.toHtmlSpanned()
                storeSchedulesExceptionalView.show()
            }
        }

        setOnClickListener { onStoreDetailsClickListener() }

        homeStoreMore.setOnClickListener { view ->
            val menu =
                if (store.eCommerceIsAvailable()) R.menu.home_store_menu else R.menu.home_store_no_ecommerce_menu
            view.showPopupMenu(menu) { item ->
                when (item.itemId) {
                    R.id.home_store_menu_change -> onChangeStoreClickListener()
                    R.id.home_store_menu_time_slots -> onTimeSlotsClickListener()
                }
            }
        }
    }

    fun updateNextDriveTimeSlot(nextTimeSlot: NextTimeSlot?) {
        nextTimeSlot?.let {
            nextTimeSlotView.wording = it.timeSlot.formatSlotDate(resources.getString(R.string.at))
            nextTimeSlotImageView.setImageResource(it.accessMode.toImageRes())
            nextTimeSlotGroup.show(true)
        } ?: hideNextDriveTimeSlot()
    }

    fun updateNextLadTimeSlot(nextTimeSlot: NextTimeSlot?) {
        nextTimeSlot?.let {
            nextLadTimeSlotText.wording = nextTimeSlot.timeSlot.formatSlotDate(resources.getString(R.string.at))
            nextLadTimeSlotGroup.show(true)
        } ?: nextLadTimeSlotGroup.go()
    }

    fun hideNextTimeSlot() {
        hideNextDriveTimeSlot()
        nextLadTimeSlotGroup.go()
    }

    private fun hideNextDriveTimeSlot() {
        nextTimeSlotGroup.go(true)
        nextTimeSlotView.wording = ""
        nextTimeSlotImageView.setImageResource(0)
    }

    fun displayTimeSlotErrorValues() {
        nextTimeSlotTitle.wording =
            context.resources.getString(R.string.home_next_timeslot_error_title)
        nextTimeSlotView.wording =
            context.resources.getString(R.string.home_next_timeslot_error_message)
        nextTimeSlotImageView.setImageResource(0)
        nextTimeSlotGroup.show(true)
        nextLadTimeSlotGroup.go()
    }
}

private fun TimeSlot.formatSlotDate(at: String) =
    start.format(DateTimeFormatter.ofPattern("EEEE dd/MM '$at' HH:mm", countryLocale)).capitalize()
