package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.rxkotlin.plusAssign
import com.intermarche.moninter.tools.databinding.NonNullObservableField
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.ControlledLengthField
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.store.PlaceSearch
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.nullIfEmpty
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

data class EditShippingAddressAssets(val countries: List<Country>, val upsertShippingAddressInteractor: UpsertShippingAddressInteractor, val userAddressesRepository: UserAddressesRepository)

class AccountEditShippingAddressViewModelPlacesFactory(val editShippingAddressAssets: EditShippingAddressAssets, val initialAddress: UserAddress?, val forceFavorite: Boolean, val restrictToStore: Boolean = false, val placeSearch: PlaceSearch, val locationSource: LocationSource) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return AccountEditShippingAddressViewModel(editShippingAddressAssets.countries, editShippingAddressAssets.upsertShippingAddressInteractor, editShippingAddressAssets.userAddressesRepository, initialAddress, forceFavorite, restrictToStore, locationSource = locationSource, placeSearch = placeSearch) as T
    }
}


/**
 * Edit a user address.
 */
class AccountEditShippingAddressViewModel(private val countries: List<Country>,
                                          private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
                                          userAddressesRepository: UserAddressesRepository,
                                          val initialAddress: UserAddress?,
                                          val forceFavorite: Boolean,
                                          val restrictToStore: Boolean,
                                          val validator: FormValidator = FormValidator(),
                                          placeSearch: PlaceSearch,
                                          locationSource: LocationSource) : PlacesViewModel(placeSearch,
                                                                                            locationSource) {

    private val disposables = CompositeDisposable()

    /* *********************************************
     * Exposed
     * *********************************************/

    val advice = ObservableField<String>(initialAddress?.addressInfo?.adviceForDeliveryMan)
    val building = ObservableField<String>(initialAddress?.addressInfo?.building)
    val country = NonNullObservableField<Country>(initialAddress?.addressInfo?.country
                                                          ?: france)
    val digicode = ObservableField<String>(initialAddress?.addressInfo?.digiCode)
    val floor = ObservableField<Floor>(initialAddress?.addressInfo?.floor)
    val hasElevator = ObservableBoolean(initialAddress?.addressInfo?.hasElevator ?: false)
    val favoriteAddressSwitcherVisibility = ObservableBoolean(!forceFavorite && !(initialAddress?.isMainAddress ?: false))
    val isFavorite = ObservableBoolean(initialAddress?.isMainAddress ?: false)
    val isFlat = NonNullObservableField(initialAddress?.addressInfo?.isFlat ?: true)
    val label = ObservableString(initialAddress?.label ?: "")
    val mainAddress = ObservableField<String>(initialAddress?.addressInfo?.mainAddress)
    val postBox = ObservableField<String>(initialAddress?.addressInfo?.postBox)
    var cityBounds: PublishRelay<LatLonBounds> = PublishRelay.create()
    var getPlacesAutoComplete = true
    val cityViewModel = EditCityViewModel(userAddressesRepository, restrictToStore).apply {
        zipCode.set(initialAddress?.addressInfo?.zipCode ?: "")
        city.set(initialAddress?.addressInfo?.cityName ?: "")
        city.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                city.get()?.let {
                    if (restrictToStore) {
                        disposables += Single.fromCallable {
                            placeSearch.getCityBounds(city = it)
                        }
                                .subscribeOn(ItmSchedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe({
                                               cityBounds.accept(it)
                                           }, {
                                           })
                    }


                }
            }

        })
    }

    override fun newAutoCompleteQuery(text: String): Boolean {
        mainAddress.set(text)
        return super.newAutoCompleteQuery(text)
    }

    init {
        disposables += observePlaceSearchResult()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ optional ->
                               optional.value?.let {
                                   cityViewModel.zipCode.set(it.postalCode ?: "")
                                   cityViewModel.city.set(it.locality ?: "")
                               }
                           }, {
                               Timber.e(it.toString())
                           })

        mainAddress.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                mainAddress.get()?.let {
                    if (!getPlacesAutoComplete) {
                        getPlacesAutoComplete = true
                    } else {
                        newAutoCompleteQuery(it)
                    }
                }
            }
        })
        country.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                countryFilterCode = country.get().code
            }

        })
    }


    val isSubmitting = ObservableBoolean(false)

    /* *********************************************
     * Validators
     * *********************************************/

    val labelValidator = ControlledLengthField(maxLength = 100)
    val zipCodeValidator = PostCodeField { country.get() }
    val buildingValidator = BuildingField
    val addressValidator = AddressField
    val countryValidator = DelegatedField<Country> {
        when (it?.code) {
            null -> Either(false, R.string.signup_error_field_required)
            Country.FRANCE_CODE -> Either.OK
            else -> Either(false, R.string.account_address_only_france)
        }
    }
    val commentValidator = ControlledLengthField(maxLength = 256, maxLengthMessage = R.string.account_address_edit_comment_error_message)
    val floorValidator = DelegatedField<Floor> { floor ->
        if (floor != null || !isFlat.get()) {
            Either.OK
        } else {
            Either(false, R.string.signup_error_field_required)
        }
    }

    fun onEditRestrictedPart() {
        listener?.onEditRestrictedPart()
    }

    /**
     * Validate the form then save results into account.
     */
    fun validate() {
        if (!validator.validateForm()) return
        disposables += upsertShippingAddressInteractor.execute(
                id = initialAddress?.id,
                label = label.get(),
                isMainAddress = forceFavorite || isFavorite.get(),
                addressInfo = UserAddressInfo(
                        floor = if (isFlat.get()) floor.get() else null,
                        building = building.get().nullIfEmpty(),
                        mainAddress = mainAddress.get(),
                        postBox = postBox.get().nullIfEmpty(),
                        cityName = cityViewModel.city.get()!!,
                        country = country.get(),
                        isGroundFloor = !isFlat.get() || floor.get() == Floor.GROUND,
                        isFlat = isFlat.get(),
                        adviceForDeliveryMan = advice.get().nullIfEmpty(),
                        hasElevator = hasElevator.get(),
                        digiCode = digicode.get().nullIfEmpty(),
                        zipCode = cityViewModel.zipCode.get()!!
                ))
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { isSubmitting.set(true) }
                .doFinally { isSubmitting.set(false) }
                .subscribe(
                        { listener?.onAddressSaved() },
                        { throwable ->
                            Timber.e(throwable, "Saving address failed")
                            listener?.onSaveFailed(throwable)
                        }
                )
    }

    /**
     * delete Adress if it's not a principal adress.
     */
    fun deleteAdress() {
        if (!validator.validateForm()) return
        disposables += upsertShippingAddressInteractor.deleteAddress(
                id = initialAddress?.id,
                label = label.get(),
                isMainAddress = forceFavorite || isFavorite.get(),
                addressInfo = UserAddressInfo(
                        floor = if (isFlat.get()) floor.get() else null,
                        building = building.get().nullIfEmpty(),
                        mainAddress = mainAddress.get(),
                        postBox = postBox.get().nullIfEmpty(),
                        cityName = cityViewModel.city.get()!!,
                        country = country.get(),
                        isGroundFloor = !isFlat.get() || floor.get() == Floor.GROUND,
                        isFlat = isFlat.get(),
                        adviceForDeliveryMan = advice.get().nullIfEmpty(),
                        hasElevator = hasElevator.get(),
                        digiCode = digicode.get().nullIfEmpty(),
                        zipCode = cityViewModel.zipCode.get()!!
                ))
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { listener?.onAddressDeleted() },
                        { throwable ->
                            Timber.e(throwable, "deleting address failed")
                            listener?.onDeleteFailed(throwable)
                        }
                )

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
        fun onAddressSaved()
        fun onSaveFailed(throwable: Throwable)
        fun onEditRestrictedPart()
        fun onAddressDeleted()
        fun onDeleteFailed(throwable: Throwable)
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
        cityViewModel.onCleared()
    }

    fun setSecondAddressText(secondeAddressText: String) {
        getPlacesAutoComplete = false
        mainAddress.set(secondeAddressText)

    }
}