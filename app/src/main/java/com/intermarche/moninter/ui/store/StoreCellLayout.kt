package com.intermarche.moninter.ui.store

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.core.toOpenings
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.formatPdvAddress
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.store.StoreCellLayout.Companion.ALPHA_ACCESS_MODE
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.drawableBottom
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.setDrawableBottom
import com.intermarche.moninter.utils.setDrawableLeftRes
import com.intermarche.moninter.utils.setDrawableTop
import com.intermarche.moninter.utils.setDrawableTopAlpha
import com.intermarche.moninter.utils.show
import java.lang.System.currentTimeMillis
import java.util.LinkedList

class StoreCellLayout(context: Context, attrs: AttributeSet? = null) :
    CardView(context, attrs) {
    private val storeNameTextView by bindView<TextView>(R.id.store_locator_store_cell_name)
    private val storeDetail by bindView<TextView>(R.id.store_locator_store_cell_detail)
    private val storeAdress by bindView<TextView>(R.id.store_locator_store_cell_adress)
    private val onlineCourse by bindView<TextView>(R.id.online_course)
    private val storeChoose by bindView<Button>(R.id.store_locator_store_cell_choose)
    private val storeLocatorStoreCellServices by bindView<LinearLayout>(
        R.id.store_locator_store_cell_services,
    )
    private lateinit var accessModeViews: LinkedList<TextView>

    companion object {
        const val ALPHA_ACCESS_MODE = 70
    }

    var onStoreClickListener: OnStoreClickListener? = null

    @Suppress("LongMethod")
    fun bind(model: Model, position: Int?) {
        val eventLabel = "${position?.plus(1) ?: 0}"
        val eventName = context.getString(R.string.interaction_store_locator_list_choose)
        accessModeViews = LinkedList(
            mutableListOf(
                findViewById<TextView>(R.id.store_locator_store_cell_mode1).apply { hide() },
                findViewById<TextView>(R.id.store_locator_store_cell_mode2).apply { hide() },
                findViewById<TextView>(R.id.store_locator_store_cell_mode3).apply { hide() },
            ),
        )

        onlineCourse.visibility = View.GONE

        model.storeLabel.let {
            val storeName = it.toString()
                .replace(resources.getString(R.string.label_to_remove_from_store_name), "").trim()
            storeNameTextView.wording = storeName
        }

        storeDetail.wording = model.store.toOpenings(currentTimeMillis())
            .computeOpenTillMessage(context).let {
                if (it == null) {
                    model.storeDetail
                } else {
                    context.getString(R.string.store_locator_cell_detail, model.storeDetail, it)
                }
            }
        storeAdress.wording = model.store.formatPdvAddress()

        setOnClickListener {
            onStoreClickListener?.onStoreClick(model, eventLabel, eventName)
        }
        if (!model.isUserStore) {
            storeChoose.setTextColor(context.getColorCompat(R.color.primary))
            storeChoose.setText(R.string.store_locator_cell_choose_label)
            storeChoose.setDrawableTop(null)
            storeChoose.setOnClickListener {
                onStoreClickListener?.onStoreChosen(
                    model.store,
                    eventLabel,
                    eventName,
                )
            }
            if (model.store.isPrivate) {
                storeChoose.setDrawableBottom(R.drawable.ic_lock)
            } else {
                storeChoose.drawableBottom = null
            }
        } else {
            storeSelected()
        }

        if (model.store.eCommerceServices.isEmpty()) {
            storeLocatorStoreCellServices.go()
        } else {
            storeLocatorStoreCellServices.show()
            model.store.eCommerceServices.displayAccessModeViews(
                accessModeViews,
                model.canBeDelivered,
            )
        }

        if (model.store.isEcommerceOnly) {
            onlineCourse.wording = resources.getString(R.string.store_locator_ecommerce_only)
            onlineCourse.setDrawableLeftRes(R.drawable.ic_course_enligne)
            onlineCourse.show()
        } else if (model.store.isPhysical && !model.store.eCommerceIsAvailable()) {
            onlineCourse.wording =
                resources.getString(R.string.store_locator_ecommerce_not_available)
            onlineCourse.setDrawableLeftRes(R.drawable.ic_course_magasin)
            onlineCourse.show()
        }
    }

    private fun storeSelected() {
        storeChoose.setTextColor(context.getColorCompat(R.color.outline))
        storeChoose.setText(R.string.store_locator_cell_chosen_label)
        storeChoose.setDrawableTop(R.drawable.ic_check_checked)
        storeChoose.drawableBottom = null
        storeChoose.setOnClickListener(null)
    }

    data class Model(
        val store: Store,
        val storeLabel: CharSequence,
        val storeDetail: CharSequence,
        val distance: Int,
        val isUserStore: Boolean,
        val canBeDelivered: Boolean = true,
    ) {

        val storeId = store.id
        val position = store.address.latLon

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other?.javaClass != javaClass) return false

            other as Model

            if (storeId != other.storeId) return false
            if (position != other.position) return false

            return true
        }

        override fun hashCode(): Int {
            var result = storeId.hashCode()
            result = 31 * result + position.hashCode()
            return result
        }
    }

    interface OnStoreClickListener {
        fun onStoreChosen(store: Store, eventLabel: String, eventName: String)
        fun onStoreClick(store: Model, eventLabel: String, eventName: String)
    }
}

internal fun TextView.formatStoreAccessModeIcon(
    accessMode: Store.AccessMode,
    storeCanBeDelivered: Boolean = true,
) {
    show()
    wording = accessMode.toLabel(AndroidResources(context))
    setDrawableTop(accessMode.toImageRes())
    if (accessMode == SHIPPING && !storeCanBeDelivered) setDrawableTopAlpha(ALPHA_ACCESS_MODE)
}

internal fun List<Store.ECommerceService>.displayAccessModeViews(
    accessModeViews: LinkedList<TextView>,
    storeCanBeDelivered: Boolean = true,
) {
    forEach {
        accessModeViews.poll()?.formatStoreAccessModeIcon(it.accessMode, storeCanBeDelivered)
    }
}
