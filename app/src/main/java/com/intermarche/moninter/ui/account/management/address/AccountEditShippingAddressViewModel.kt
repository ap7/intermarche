package com.intermarche.moninter.ui.account.management.address

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.NonNullObservableField
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.ControlledLengthField
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.nullIfEmpty
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class AccountEditShippingAddressViewModelFactory(private val countries: List<Country>, private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor, private val userAddressesRepository: UserAddressesRepository) {
    fun supply(initialAddress: UserAddress?, forceFavorite: Boolean, restrictToStore: Boolean = false) =
            AccountEditShippingAddressViewModel(countries, upsertShippingAddressInteractor, userAddressesRepository, initialAddress, forceFavorite, restrictToStore)
}

/**
 * Edit a user address.
 */
class AccountEditShippingAddressViewModel(private val countries: List<Country>,
                                          private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
                                          userAddressesRepository: UserAddressesRepository,
                                          private val initialAddress: UserAddress?,
                                          val forceFavorite: Boolean,
                                          val restrictToStore: Boolean,
                                          val validator: FormValidator = FormValidator()) : ViewModel() {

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
    val isFavorite = ObservableBoolean(initialAddress?.isMainAddress ?: false)
    val isFlat = NonNullObservableField(initialAddress?.addressInfo?.isFlat ?: true)
    val label = ObservableString(initialAddress?.label ?: "")
    val mainAddress = ObservableField<String>(initialAddress?.addressInfo?.mainAddress)
    val postBox = ObservableField<String>(initialAddress?.addressInfo?.postBox)

    val cityViewModel = EditCityViewModel(userAddressesRepository, restrictToStore).apply {
        zipCode.set(initialAddress?.addressInfo?.zipCode ?: "")
        city.set(initialAddress?.addressInfo?.cityName ?: "")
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
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
        cityViewModel.onCleared()
    }
}