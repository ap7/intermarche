package com.intermarche.moninter.ui.account.management.address

import android.app.Application
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressInfo
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.NonNullObservableField
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.ControlledLengthField
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.nullIfEmpty
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Maybe
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import proguard.annotation.Keep
import timber.log.Timber

data class EditShippingAddressAssets(
    val countries: List<Country>,
    val upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
    val editShippingAddressUseCase: EditShippingAddressUseCase,
    val userAddressesRepository: UserAddressesRepository
)

@Suppress("LongParameterList")
class AccountEditShippingAddressViewModelPlacesFactory(
    val editShippingAddressAssets: EditShippingAddressAssets,
    val initialAddress: UserAddress?,
    val forceFavorite: Boolean,
    val restrictToStore: Boolean = false,
    val placeSearch: PlaceSearch,
    val locationSource: LocationSource,
    val floors: Map<Floor?, String>,
    val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountEditShippingAddressViewModel(
            editShippingAddressAssets.countries,
            editShippingAddressAssets.upsertShippingAddressInteractor,
            editShippingAddressAssets.editShippingAddressUseCase,
            editShippingAddressAssets.userAddressesRepository,
            initialAddress,
            forceFavorite,
            restrictToStore,
            locationSource = locationSource,
            placeSearch = placeSearch,
            floors = floors,
            application = application
        ) as T
    }
}

/**
 * Edit a user address.
 */
@Suppress("LongParameterList")
class AccountEditShippingAddressViewModel(
    private val countries: List<Country>,
    private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    userAddressesRepository: UserAddressesRepository,
    val initialAddress: UserAddress?,
    val forceFavorite: Boolean,
    val restrictToStore: Boolean,
    val validator: FormValidator = FormValidator(),
    placeSearch: PlaceSearch,
    locationSource: LocationSource,
    private val floors: Map<Floor?, String>,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    application: Application
) : PlacesViewModel(
    placeSearch,
    locationSource,
    application = application
) {

    private val disposables = CompositeDisposable()

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    /* *********************************************
     * Exposed
     * *********************************************/

    val advice = ObservableField<String>(initialAddress?.addressInfo?.adviceForDeliveryMan)
    val building = ObservableField<String>(initialAddress?.addressInfo?.building)
    var country = initialAddress?.addressInfo?.country
        ?: defaultCountry
    val countryText = ObservableField<String>(country.label)
    val floorText = ObservableField<String>(
        initialAddress?.addressInfo?.floor.let {
            floors[it]
        }
    )
    var floorSelected = initialAddress?.addressInfo?.floor
    val digicode = ObservableField<String>(initialAddress?.addressInfo?.digiCode)
    val hasElevator = ObservableBoolean(initialAddress?.addressInfo?.hasElevator ?: false)
    val favoriteAddressSwitcherVisibility =
        ObservableBoolean(!forceFavorite && !(initialAddress?.isMainAddress ?: false))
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
                        disposables += Maybe.fromCallable<LatLonBounds> {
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
    val flatLabel =
        getApplication<Application>().getString(R.string.account_address_edit_flat)
    val houseLabel =
        getApplication<Application>().getString(R.string.account_address_edit_house)
    val addressTypeValueText: ObservableString =
        ObservableString(if (isFlat.get()) flatLabel else houseLabel)
    val addressTypePossibleValue: ObservableField<Array<String>> =
        ObservableField(arrayOf(flatLabel, houseLabel))

    override fun newAutoCompleteQuery(text: String): Boolean {
        mainAddress.set(text)
        return super.newAutoCompleteQuery(text)
    }

    init {
        addressTypeValueText.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                isFlat.set((addressTypeValueText.get() == flatLabel))
            }
        })
        floorText.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                floors.filter { it.value == floorText.get() }.map {
                    it.key
                }.firstOrNull()?.let {
                    floorSelected = it
                }
            }
        })

        disposables += observePlaceSearchResult()
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ optional ->
                optional.value?.let {
                    cityViewModel.zipCode.set(it.zipCode.orEmpty())
                    cityViewModel.city.set(it.city.orEmpty())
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
        countryText.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                countries.firstOrNull { it.label == countryText.get() }?.let {
                    country = it
                    countryFilterCode = it.code
                }
            }
        })
    }

    val isSubmitting = ObservableBoolean(false)

    /* *********************************************
     * Validators
     * *********************************************/

    val labelValidator = ControlledLengthField(maxLength = 100)
    val zipCodeValidator = PostCodeField { country }
    val buildingValidator = BuildingField
    val addressValidator = AddressField
    val countryValidator = DelegatedField<Country> {
        when (it?.code) {
            null -> Either(false, R.string.signup_error_field_required)
            defaultCountry.code -> Either.OK
            else -> Either(false, R.string.account_address_only_default_country)
        }
    }
    val commentValidator = ControlledLengthField(
        maxLength = 256,
        maxLengthMessage = R.string.account_address_edit_comment_error_message
    )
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
                floor = if (isFlat.get()) floorSelected else null,
                building = building.get().nullIfEmpty(),
                mainAddress = mainAddress.get(),
                postBox = postBox.get().nullIfEmpty(),
                cityName = cityViewModel.city.get()!!,
                country = country,
                isGroundFloor = !isFlat.get() || floorSelected == Floor.GROUND,
                isFlat = isFlat.get(),
                adviceForDeliveryMan = advice.get().nullIfEmpty(),
                hasElevator = hasElevator.get(),
                digiCode = digicode.get().nullIfEmpty(),
                zipCode = cityViewModel.zipCode.get()!!
            )
        )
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
    fun deleteAddress() {
        viewModelScope.launch(backgroundDispatcher) {
            if (validator.validateForm()) {
                editShippingAddressUseCase.deleteAddress(
                    id = initialAddress?.id ?: UserAddress.ID_ADDRESS_IN_CREATION
                ).onSuccess { _singleEvent.emit(SingleEvent.OnDeleteSuccess) }
                    .onFailure { _singleEvent.emit(SingleEvent.OnDeleteFailure(it)) }
            }
        }
    }

    /* *********************************************
     * Possible values
     * *********************************************/
    val floorsLabels: ObservableField<Array<String>> = ObservableField(floors.values.toTypedArray())

    fun getAddressTypeValues(): List<Pair<Boolean, String>> = listOf(
        true to flatLabel,
        false to houseLabel
    )

    fun getCountriesLabels() = countries.map { it.label }.toTypedArray()

    /* *********************************************
     * Callbacks
     * *********************************************/
    var listener: Listener? = null

    interface Listener {
        fun onAddressSaved()
        fun onSaveFailed(throwable: Throwable)
        fun onEditRestrictedPart()
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
        cityViewModel.onCleared()
    }

    @Keep
    sealed class SingleEvent {

        @Keep
        object OnDeleteSuccess : SingleEvent()

        @Keep
        data class OnDeleteFailure(val throwable: Throwable) : SingleEvent()
    }
}
