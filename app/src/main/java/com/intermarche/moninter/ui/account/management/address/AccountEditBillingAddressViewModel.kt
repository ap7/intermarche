package com.intermarche.moninter.ui.account.management.address

import android.app.Application
import androidx.annotation.VisibleForTesting
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.UpdateUserBillingAddressUseCase
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.CountryField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.Field.SublocalityField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

data class EditBillingAddressViewModelAssets(
    val countries: List<Country>,
    val updateUserBillingAddressUseCase: UpdateUserBillingAddressUseCase,
)

class AccountEditBillingAddressViewModelPlacesFactory(
    private val editBillingAddressViewModelAssets: EditBillingAddressViewModelAssets,
    val placeSearch: PlaceSearch,
    val locationSource: LocationSource,
    val application: Application,
) {
    fun supply(
        initialAddress: BillingAddress,
    ): AccountEditBillingAddressViewModel =
        AccountEditBillingAddressViewModel(
            editBillingAddressViewModelAssets.countries,
            editBillingAddressViewModelAssets.updateUserBillingAddressUseCase,
            initialAddress,
            placeSearch = placeSearch,
            locationSource = locationSource,
            application = application,
        )
}

@Suppress("LongParameterList")
class AccountEditBillingAddressViewModel(
    countries: List<Country>,
    private val updateInteractor: UpdateUserBillingAddressUseCase,
    initialAddress: BillingAddress,
    @get:VisibleForTesting val validator: FormValidator = FormValidator(),
    placeSearch: PlaceSearch,
    locationSource: LocationSource,
    application: Application,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : PlacesViewModel(placeSearch, locationSource, application) {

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
    val countryText = ObservableField(initialAddress.country.label)
    val mainAddress = ObservableString(initialAddress.address)
    val postBox = ObservableField<String>(initialAddress.sublocality)
    val zipCode = ObservableString(initialAddress.zipCode)
    var getPlacesAutoComplete = true
    var countrySelected = initialAddress.country
    private val addressId = initialAddress.id

    init {
        compositeDisposable += observePlaceSearchResult()
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ optional ->
                optional?.get()?.let {
                    city.set(it.city.orEmpty())
                    zipCode.set(it.zipCode.orEmpty())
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
        countryText.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                countries.firstOrNull { it.label == countryText.get() }?.let {
                    countryFilterCode = it.code
                    countrySelected = it
                }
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
    val countries = countries.map { it.label }.toTypedArray()

    /* *********************************************
     * Validators
     * *********************************************/
    val addressValidator = AddressField
    val buildingValidator = BuildingField
    val cityValidator = CityField
    val countryValidator = CountryField(countries)
    val zipCodeValidator = PostCodeField { countrySelected }
    val postBoxValidator = SublocalityField

    /* *********************************************
     * Validate
     * *********************************************/
    fun validate() {
        viewModelScope.launch(backgroundDispatcher) {
            if (validator.validateForm()) {
                isSubmitting.set(true)
                updateInteractor.execute(
                    id = addressId,
                    mainAddress = mainAddress.get(),
                    country = countrySelected,
                    cityName = city.get(),
                    postBox = postBox.get(),
                    building = building.get(),
                    postCode = zipCode.get(),
                ).onSuccess {
                    isSubmitting.set(false)
                    listener?.onAddressSaved()
                }.onFailure {
                    isSubmitting.set(false)
                    listener?.onSaveError(it)
                }
            }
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
