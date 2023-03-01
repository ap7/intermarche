package com.intermarche.moninter.ui.checkout.shipping

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.utils.nullIfEmpty

/**
 * ViewModel that represents a DeliveryAddress.
 */
class UserAddressViewModel(val rawAddress: UserAddress) {
    val title = rawAddress.label
    val floor = rawAddress.addressInfo.floor?.resId
    val building = rawAddress.addressInfo.building.nullIfEmpty()
    val address = rawAddress.addressInfo.mainAddress.nullIfEmpty()
    val postbox = rawAddress.addressInfo.postBox.nullIfEmpty()

    val city = "${rawAddress.addressInfo.zipCode} ${rawAddress.addressInfo.cityName}"
    val country = rawAddress.addressInfo.country.label
    val deliveryInstructions =
        ObservableField<String>(rawAddress.addressInfo.adviceForDeliveryMan.nullIfEmpty())

    val isDeliveryInstructionsOn = ObservableBoolean(true)

    fun updateInstructions(instructions: String?) {
        deliveryInstructions.set(instructions)
    }

    fun updateInstructionsSwitch(isOn: Boolean) {
        isDeliveryInstructionsOn.set(isOn)
    }

    fun observeInstructionsChange() = deliveryInstructions.observe()

    fun observeInstructionSwitch() = isDeliveryInstructionsOn.observe()
}

private val Floor.resId: Int
    get() = when (this) {
        Floor.GROUND -> R.string.ground_floor
        Floor.FLOOR_1 -> R.string.floor_1
        Floor.FLOOR_2 -> R.string.floor_2
        Floor.FLOOR_3 -> R.string.floor_3
        Floor.FLOOR_4 -> R.string.floor_4
        Floor.FLOOR_5 -> R.string.floor_5
        Floor.FLOOR_6 -> R.string.floor_6
        Floor.FLOOR_7 -> R.string.floor_7
        Floor.FLOOR_8 -> R.string.floor_8
        Floor.FLOOR_9 -> R.string.floor_9
        Floor.FLOOR_10_PLUS -> R.string.floor_10
    }
