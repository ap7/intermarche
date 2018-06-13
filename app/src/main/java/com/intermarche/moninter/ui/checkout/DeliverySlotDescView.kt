package com.intermarche.moninter.ui.checkout

import android.view.View
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import kotlinx.android.synthetic.main.delivery_slot_desc.view.*

class DeliverySlotDescView(override val view: View) : ViewHolderDelegate<UiDeliverySlotDesc> {

    override fun bindItem(item: UiDeliverySlotDesc) {
        view.delivery_slot_desc_icon.setImageResource(item.imgRes)
        view.delivery_slot_desc_title.setText(item.titleRes)
        view.delivery_slot_desc_content.setText(item.descRes)
    }

}
