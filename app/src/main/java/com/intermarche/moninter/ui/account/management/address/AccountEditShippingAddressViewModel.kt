package com.intermarche.moninter.ui.account.management.address

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.Field.AddressField
import com.intermarche.moninter.ui.Field.BuildingField
import com.intermarche.moninter.ui.Field.CityField
import com.intermarche.moninter.ui.Field.ControlledLengthField
import com.intermarche.moninter.ui.Field.CountryField
import com.intermarche.moninter.ui.Field.PostCodeField
import com.intermarche.moninter.ui.FormValidator

class AccountEditShippingAddressViewModelFactory(private val countries: List<Country>) {
    fun supply(initialAddress: UserAddress?) = AccountEditShippingAddressViewModel(countries, initialAddress)
}

/**
 * Edit a user address.
 */
class AccountEditShippingAddressViewModel(private val countries: List<Country>,
                                          private val initialAddress: UserAddress?,
                                          val validator: FormValidator = FormValidator()) : ViewModel() {

    val advice = ObservableField<String>(initialAddress?.addressInfo?.adviceForDeliveryMan)
    val building = ObservableField<String>(initialAddress?.addressInfo?.building)
    val city = ObservableField<String>(initialAddress?.addressInfo?.cityName)
    val country = ObservableField<Country>(initialAddress?.addressInfo?.country)
    val digicode = ObservableField<String>(initialAddress?.addressInfo?.digiCode)
    val floor = ObservableField<Floor>(initialAddress?.addressInfo?.floor)
    val hasElevator = ObservableBoolean(initialAddress?.addressInfo?.hasElevator ?: false)
    val isFavorite = ObservableBoolean(initialAddress?.isMainAddress ?: false)
    val isFlat = ObservableField<Boolean>(initialAddress?.addressInfo?.isFlat ?: true)
    val label = ObservableField<String>(initialAddress?.label)
    val mainAddress = ObservableField<String>(initialAddress?.addressInfo?.mainAddress)
    val postBox = ObservableField<String>(initialAddress?.addressInfo?.postBox)
    val zipCode = ObservableField<String>(initialAddress?.addressInfo?.zipCode)

    /* *********************************************
     * Validators
     * *********************************************/

    val labelValidator = ControlledLengthField(maxLength = 100)
    val zipCodeValidator = PostCodeField { country.get() }
    val cityValidator = CityField
    val buildingValidator = BuildingField
    val addressValidator = AddressField
    val countryValidator = CountryField(countries)
    val commentValidator = ControlledLengthField(maxLength = 128, maxLengthMessage = R.string.account_address_edit_comment_error_message)

    fun validate() {
        if (validator.validateForm()) {
            // TODO invoke UpsertAddressInteractor when service exists
            // listener?.onFormValidated()
        }
    }

    /* *********************************************
     * Possible values
     * *********************************************/
    fun getFloorValues(context: Context): List<Pair<Floor, String>> = Floor.values().zip(context.resources.getStringArray(R.array.address_floors))

    fun getAddressTypeValues(context: Context): List<Pair<Boolean, String>> = listOf(
            true to context.getString(R.string.account_address_edit_flat),
            false to context.getString(R.string.account_address_edit_house)
    )

    fun getCountries(): List<Pair<Country, String>> = countries.map { it to it.label }

    /* *********************************************
     * Callbacks
     * *********************************************/
    var listener: Listener? = null

    interface Listener {
        fun onFormValidated()
    }
}