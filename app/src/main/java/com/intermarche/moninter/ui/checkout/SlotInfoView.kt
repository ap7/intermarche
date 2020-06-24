package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.PartnerType.INTERNE
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.domain.store.delivery.formattedSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class SlotInfoView(val view: View, accessMode: AccessMode, timeSlot: TimeSlot, val pickedPartner: DeliveryMethod.ServiceProviderMetaData?, private val showPartnerDescDialog: (() -> Unit)) {

    private val pickedSlotView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_picked_slot) }
    private val partnerImage by unsafeLazy { view.findViewById<ImageView>(R.id.partner_image) }
    private val partnerShowDescButton by unsafeLazy { view.findViewById<Button>(R.id.partner_desc_button) }

    init {
        view.apply {
            findViewById<TextView>(R.id.delivery_access_mode_title).text = accessMode.toLabel(AndroidResources(view.context))
            view.findViewById<ImageView>(R.id.delivery_access_mode_icon).setImageResource(accessMode.toImageRes())
        }
        pickedSlotView.wording = pickedSlotView.context.getString(R.string.checkout_recap_slots_picked_slot,
                                                                  timeSlot.start.formatDay(),
                                                                  timeSlot.formattedSlot)
        managePartnerSection()
    }

    private fun managePartnerSection() {
        if (!LocalFeatureFlipping.isLadEnabled()) {
            hidePartnerSection()
            return
        }
        pickedPartner?.let {
            if (it.partnerType == INTERNE) {
                hidePartnerSection()
            } else {
                showPartnerSection()
                it.image?.let { imageUrl ->
                    partnerImage.loadUrl(imageUrl)
                } ?: partnerImage.go()

                it.description?.let { desc ->
                    if (desc.isEmpty()) {
                        partnerShowDescButton.go()
                    } else {
                        partnerShowDescButton.show()
                        partnerShowDescButton.setOnClickListener {
                            showPartnerDescDialog.invoke()
                        }
                    }
                } ?: partnerShowDescButton.go()
            }
        } ?: hidePartnerSection()
    }

    private fun showPartnerSection() {
        view.findViewById<ImageView>(R.id.partner_info_image).show()
        view.findViewById<ImageView>(R.id.partner_image).show()
        view.findViewById<TextView>(R.id.partner_desc_text).show()
        partnerShowDescButton.show()
    }

    private fun hidePartnerSection() {
        view.findViewById<ImageView>(R.id.partner_info_image).go()
        view.findViewById<ImageView>(R.id.partner_image).go()
        view.findViewById<TextView>(R.id.partner_desc_text).go()
        partnerShowDescButton.go()
    }
}
