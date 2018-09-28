package com.intermarche.moninter.ui.account.management.address

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.NonNullObservableField
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.CountryField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.Field.SublocalityField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import io.reactivex.disposables.CompositeDisposable

class AccountEditBillingAddressViewModelFactory(private val countries: List<Country>, private val updateInteractor: UpdateUserBillingAddressInteractor) {

    fun supply(initialAddress: BillingAddress): AccountEditBillingAddressViewModel = AccountEditBillingAddressViewModel(countries, updateInteractor, initialAddress)

}

class AccountEditBillingAddressViewModel(countries: List<Country>,
                                         private val updateInteractor: UpdateUserBillingAddressInteractor,
                                         initialAddress: BillingAddress,
                                         @VisibleForTesting val validator: FormValidator = FormValidator()) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()

    /* *********************************************
     * Exposed form fields
     * *********************************************/

    val building = ObservableField<String>(initialAddress.building)
    val city = ObservableString(initialAddress.city)
    val country = NonNullObservableField(initialAddress.country)
    val floor = ObservableField<Floor>(initialAddress.floor)
    val mainAddress = ObservableString(initialAddress.address)
    val postBox = ObservableField<String>(initialAddress.sublocality)
    val zipCode = ObservableString(initialAddress.zipCode)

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
    val postBoxValidator = SublocalityField

    /* *********************************************
     * Validate
     * *********************************************/
    fun validate() {
        if (validator.validateForm()) {
            isSubmitting.set(true)

            compositeDisposable += updateInteractor.forceUpdateAddress(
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