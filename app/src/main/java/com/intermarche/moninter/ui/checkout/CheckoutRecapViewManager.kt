package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.Switch
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.unsafeLazy

open class CheckoutRecapViewManager(private val view: View,
                                    accessMode: Store.AccessMode,
                                    timeSlotInfo: TimeSlotInfo,
                                    onSlotRequested: () -> Unit,
                                    private val storeInfoViewManager: StoreInfoViewManager? = null) {


    //    private val instructionsInputLayout by unsafeLazy { view.findViewById<FormTextInputLayout>(R.id.checkout_instructions_msg_input_layout) }
    private val phoneInputLayout by unsafeLazy { view.findViewById<FormTextInputLayout>(R.id.checkout_recap_tel_input_layout) }
    private val smsPhoneNotificationSwitch by unsafeLazy { view.findViewById<Switch>(R.id.checkout_recap_phone_notification_switch) }

    init {
        SlotInfoView(view = view.findViewById(R.id.delivery_time_slot_detail),
                     accessMode = accessMode,
                     timeSlot = timeSlotInfo,
                     onSlotRequested = onSlotRequested)
        SlotFeesView(view = view.findViewById(R.id.delivery_time_slot_fees),
                     fees = timeSlotInfo.fees)
    }

    fun bindStore(store: Store) {
        storeInfoViewManager?.bindStore(store)
    }

    fun bindPhone(phoneNumber: String?, country: Country, onPhoneTextChange: (String?) -> Unit) {
        phoneInputLayout.apply {
            text = phoneNumber
            textChangeListener = onPhoneTextChange
            validator = { value, required -> Field.PhoneField(MOBILE, { country }).validate(value, required) }
        }
    }

    fun initSwitch(isSwitchOn: Boolean, onSwitchChange: (Boolean) -> Unit) {
        smsPhoneNotificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            phoneInputLayout.apply {
                if (isChecked) {
                    show()
                } else {
                    go()
                    hideKeyboard()
                }
                onSwitchChange(isChecked)
                error = null
            }
        }
        smsPhoneNotificationSwitch.isChecked = isSwitchOn
        if (isSwitchOn) phoneInputLayout.show(false) else phoneInputLayout.go(false)
    }
}