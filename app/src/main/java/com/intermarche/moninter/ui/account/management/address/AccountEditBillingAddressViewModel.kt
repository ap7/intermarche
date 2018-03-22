package com.intermarche.moninter.ui.account.management.address

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.Field.AddressField
import com.intermarche.moninter.ui.Field.BuildingField
import com.intermarche.moninter.ui.Field.CityField
import com.intermarche.moninter.ui.Field.CountryField
import com.intermarche.moninter.ui.Field.PostCodeField
import com.intermarche.moninter.ui.FormValidator
import io.reactivex.disposables.CompositeDisposable

class AccountEditBillingAddressViewModelFactory(private val countries: List<Country>, private val updateInteractor: UpdateUserBillingAddressInteractor) {

    fun supply(initialAddress: UserAddress): AccountEditBillingAddressViewModel = AccountEditBillingAddressViewModel(countries, updateInteractor, initialAddress)

}

class AccountEditBillingAddressViewModel(countries: List<Country>,
                                         private val updateInteractor: UpdateUserBillingAddressInteractor,
                                         initialAddress: UserAddress,
                                         @VisibleForTesting val validator: FormValidator = FormValidator()) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()

    /* *********************************************
     * Exposed form fields
     * *********************************************/

    val building = ObservableField<String>(initialAddress.addressInfo.building)
    val city = ObservableField<String>(initialAddress.addressInfo.cityName)
    val country = ObservableField<Country>(initialAddress.addressInfo.country)
    val floor = ObservableField<Floor>(initialAddress.addressInfo.floor)
    val mainAddress = ObservableField<String>(initialAddress.addressInfo.mainAddress)
    val postBox = ObservableField<String>(initialAddress.addressInfo.postBox)
    val zipCode = ObservableField<String>(initialAddress.addressInfo.zipCode)

    val isSubmitting = ObservableBoolean(false)

    /* *********************************************
     * Enum values for spinners
     * *********************************************/
    fun getFloorValues(context: Context): List<Pair<Floor, String>> = Floor.values().zip(context.resources.getStringArray(R.array.address_floors))

    val countries = countries.map { it to it.label }

    /* *********************************************
     * Validators
     * *********************************************/
    val addressValidator = AddressField
    val buildingValidator = BuildingField
    val cityValidator = CityField
    val countryValidator = CountryField(countries)
    val zipCodeValidator = PostCodeField(country::get)

    /* *********************************************
     * Validate
     * *********************************************/
    fun validate() {
        if (validator.validateForm()) {
            isSubmitting.set(true)

            updateInteractor.forceUpdateAddress(
                    mainAddress = mainAddress.get(),
                    floor = floor.get(),
                    country = country.get(),
                    cityName = city.get(),
                    postBox = postBox.get(),
                    building = building.get(),
                    postCode = zipCode.get()
            )
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe(
                            {
                                isSubmitting.set(false)
                                listener?.onAddressSaved()
                            },
                            { throwable ->
                                isSubmitting.set(false)
                                listener?.onSaveError(throwable)
                            })

        }
    }

    /* *********************************************
     * Listeners
     * *********************************************/
    var listener: Listener? = null

    interface Listener {
        fun onAddressSaved()
        fun onSaveError(throwable: Throwable)
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}