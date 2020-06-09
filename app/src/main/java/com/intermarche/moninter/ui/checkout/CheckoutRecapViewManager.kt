package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.Switch
import androidx.constraintlayout.widget.Group
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.wording
import com.intermarche.moninter.utils.unsafeLazy

open class CheckoutRecapViewManager(private val view: View,
                                    accessMode: AccessMode,
                                    timeSlotInfo: TimeSlotInfo,
                                    private val country: Country,
                                    private val storeInfoViewManager: StoreInfoViewManager? = null,
                                    val tagManager: TagManager,
                                    pickedDeliveryPartner: Pair<ServiceProvider, ServiceProviderMetaData?>?,
                                    showPartnerDescDialog: (() -> Unit)) {

    private val phoneInputLayout by unsafeLazy { view.findViewById<FormTextInputLayout>(R.id.checkout_recap_tel_input_layout) }
    private val smsPhoneNotificationSwitch by unsafeLazy { view.findViewById<Switch>(R.id.checkout_recap_phone_notification_switch) }
    private val storeGroupView by unsafeLazy { view.findViewById<Group>(R.id.checkout_recap_store_group) }
    private val addressGroupView by unsafeLazy { view.findViewById<Group>(R.id.checkout_recap_address_group) }

    init {
        SlotInfoView(view = view.findViewById(R.id.delivery_time_slot_detail),
                     accessMode = accessMode,
                     timeSlot = timeSlotInfo.timeSlot,
                     pickedPartner = pickedDeliveryPartner?.second,
                     showPartnerDescDialog = { showPartnerDescDialog.invoke() })
        SlotFeesView(view = view.findViewById(R.id.delivery_time_slot_fees),
                     fees = timeSlotInfo.fees)
    }

    fun bindStore(store: Store) {
        storeInfoViewManager?.bindStore(store)
    }

    fun bindPhone(phoneNumber: String?, onPhoneTextChange: (String?) -> Unit) {
        phoneInputLayout.apply {
            wording = phoneNumber
            textChangeListener = onPhoneTextChange
        }
    }

    fun initSwitch(isSwitchOn: Boolean, onSwitchChange: (Boolean) -> Unit) {
        smsPhoneNotificationSwitch.isChecked = isSwitchOn
        phoneInputLayout.updateUi(isSwitchOn)

        smsPhoneNotificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            val context = view.context
            tagManager.tagEvent(context, appellant = context.getString(R.string.interaction_checkout_inform_sms), eventLabel = null)
            phoneInputLayout.updateUi(isChecked)
            onSwitchChange(isChecked)
        }
    }

    private fun FormTextInputLayout.updateUi(isChecked: Boolean) {
        if (isChecked) {
            show()
            validator = { value, required -> PhoneField(MOBILE, { country }).validate(value, required) }
        } else {
            go()
            validator = { _, _ -> Either.OK }
            hideKeyboard()
        }
        error = null
    }

    fun showStoreView() {
        addressGroupView.go()
        storeGroupView.show()
    }

    fun showShippingView() {
        addressGroupView.show()
        storeGroupView.go()
    }
}
