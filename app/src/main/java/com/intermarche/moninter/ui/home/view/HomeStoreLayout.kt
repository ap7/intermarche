package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.support.constraint.Group
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.decorateStoreNameWithColor
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.showPopupMenu
import java.lang.System.currentTimeMillis
import com.intermarche.moninter.utils.toEpochMilli
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

class HomeStoreLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val storeNameView by bindView<TextView>(R.id.home_store_name)
    private val storeSchedulesView by bindView<TextView>(R.id.home_store_schedules)
    private val homeStoreMore by bindView<View>(R.id.home_store_more)
    private val nextTimeSlotGroup by bindView<Group>(R.id.next_time_slot_goup)
    private val nextTimeSlotView by bindView<TextView>(R.id.next_time_slot)
    private val nextTimeSlotImageView by bindView<ImageView>(R.id.next_time_slot_image)


    fun bindStore(store: Store,
                  onChangeStoreClickListener: () -> Unit,
                  onStoreDetailsClickListener: () -> Unit,
                  onTimeSlotsClickListener: () -> Unit) {

        storeNameView.text = store.decorateStoreNameWithColor(context.getColorCompat(color.accent))

        store.computeOpenTillMessage(context, currentTimeMillis()).let {
            if (it == null) {
                storeSchedulesView.go()
            } else {
                storeSchedulesView.text = it
                storeSchedulesView.show()
            }
        }

        setOnClickListener { onStoreDetailsClickListener() }

        homeStoreMore.setOnClickListener { view ->
            val menu = if (store.eCommerceIsAvailable()) R.menu.home_store_menu else R.menu.home_store_no_ecommerce_menu
            view.showPopupMenu(menu) { item ->
                when (item.itemId) {
                    R.id.home_store_menu_change -> onChangeStoreClickListener()
                    R.id.home_store_menu_time_slots -> onTimeSlotsClickListener()
                }
            }
        }
    }

    fun updateNextTimeSlot(nextTimeSlot: NextTimeSlot) {
        nextTimeSlotView.text = nextTimeSlot.timeSlot.formatSlotDate()
        nextTimeSlotImageView.setImageResource(nextTimeSlot.accessMode.toImageRes())
        nextTimeSlotGroup.show(true)
    }

    fun hideNextTImeSlot() {
        nextTimeSlotGroup.go(true)
    }
}

private fun TimeSlot.formatSlotDate() = start.format(DateTimeFormatter.ofPattern("EEEE dd/MM à HH:mm", Locale.FRANCE)).capitalize()