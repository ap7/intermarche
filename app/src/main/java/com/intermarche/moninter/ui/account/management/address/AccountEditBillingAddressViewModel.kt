package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.NonNullObservableField
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.CountryField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.Field.SublocalityField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.store.PlaceSearch
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

data class EditBillingAddressViewModelAssets(val countries: List<Country>, val updateInteractor: UpdateUserBillingAddressInteractor)

class AccountEditBillingAddressViewModelPlacesFactory(private val editBillingAddressViewModelAssets: EditBillingAddressViewModelAssets, val placeSearch: PlaceSearch, val locationSource: LocationSource) {
    fun supply(initialAddress: BillingAddress): AccountEditBillingAddressViewModel = AccountEditBillingAddressViewModel(editBillingAddressViewModelAssets.countries, editBillingAddressViewModelAssets.updateInteractor, initialAddress, placeSearch = placeSearch, locationSource = locationSource)

}

class AccountEditBillingAddressViewModel(countries: List<Country>,
                                         private val updateInteractor: UpdateUserBillingAddressInteractor,
                                         initialAddress: BillingAddress,
                                         @VisibleForTesting val validator: FormValidator = FormValidator(),
                                         placeSearch: PlaceSearch,
                                         locationSource: LocationSource) : PlacesViewModel(placeSearch, locationSource) {

    private val compositeDisposable = CompositeDisposable()

    override fun newAutoCompleteQuery(text: String): Boolean {
        mainAddress.set(text)
        return super.newAutoCompleteQuery(text)
    }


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
    var getPlacesAutoComplete = true

    init {
        compositeDisposable += observePlaceSearchResult()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ optional ->
                               optional?.get()?.let {
                                   city.set(it.locality ?: "")
                                   zipCode.set(it.postalCode ?: "")
                               }
                           }, {
                               Timber.e(it.toString())
                           })
        mainAddress.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                if (!getPlacesAutoComplete) {
                    getPlacesAutoComplete = true
                } else {
                    newAutoCompleteQuery(mainAddress.get())
                }
            }
        })
        country.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                countryFilterCode = country.get().code
            }

        })
    }

    fun setSecondAddressText(secondeAddressText: String) {
        getPlacesAutoComplete = false
        mainAddress.set(secondeAddressText)

    }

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
