package com.intermarche.moninter.ui.account.management.address

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Either
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class EditCityViewModel(private val userAddressesRepository: UserAddressesRepository, restrictToStore: Boolean) : ViewModel() {
    /* *********************************************
     * Listener
     * *********************************************/
    interface Listener {
        fun onAddressValidated()
    }

    var listener: Listener? = null

    private val compositeDiposable = CompositeDisposable()

    /* ****************************************
     * Exposed fields
     * ****************************************/

    val city = ObservableField<String>()
    val cities = ObservableArrayList<Pair<String, String>>()
    val zipCode = ObservableField<String>()
    val isLoading = ObservableBoolean(false)
    val error = ObservableInt()
    val cityError = ObservableInt()

    val cityValidator = DelegatedField<String> {
        when {
            it == null -> Either(false, R.string.signup_error_field_required)
            cities.map { it.second }.contains(it) -> Either.OK
            else -> Either(false, R.string.error_unexpected)
        }
    }

    fun retry() {
        zipCode.get()?.let { compositeDiposable += safelyGetCityNamesForZipcode(it).subscribe() }
    }

    private fun safelyGetCityNamesForZipcode(zipcode: String) = userAddressesRepository
            .getCityNamesForZipcode(zipcode)
            .subscribeOn(ItmSchedulers.io())
            .toMaybe()
            .doOnSubscribe {
                isLoading.set(true)
            }
            .doOnError { throwable ->
                Timber.e(throwable)
                error.set(throwable.toAddressErrorMessage())
                isLoading.set(false)
            }
            .doAfterSuccess { citiesFromServer ->
                error.set(0)
                isLoading.set(false)
                cities.clear()
                cities.addAll(citiesFromServer.map { it to it })
                citiesFromServer.singleOrNull()?.let { city.set(it) }
                        ?: lastValidCity?.let { if (citiesFromServer.contains(it)) city.set(it) }
            }
            .onErrorComplete()

    private var lastValidCity: String? = null

    init {
        compositeDiposable += zipCode.observe()
                .doOnEach { _ ->
                    city.get()?.let { lastValidCity = it }
                    city.set(null)
                    cityError.set(0)
                    error.set(0)
                    cities.clear()
                }
                .filter { it.isValidFrenchZipcode() }
                .flatMapMaybe(::safelyGetCityNamesForZipcode)
                .subscribe()

        if (restrictToStore) {
            compositeDiposable += city.observe()
                    .observeOn(ItmSchedulers.mainThread())
                    .filter { it.isNotBlank() }
                    .doOnEach {
                        cityError.set(0)
                        isLoading.set(true)
                    }
                    .flatMapSingle {
                        userAddressesRepository.isAvailableForCurrentStore(it, zipCode.get()!!)
                                .subscribeOn(ItmSchedulers.io())
                                .doOnError { cityError.set(it.toCommonErrorStringRes()) }
                                .doOnSuccess { valid -> if (!valid) cityError.set(R.string.delivery_shipping_address_zipcode_not_served) }
                                .onErrorResumeNext { Single.just(false) }
                    }
                    .subscribe { success ->
                        isLoading.set(false)
                        if (success) listener?.onAddressValidated()
                    }
        }
    }

    public override fun onCleared() {
        super.onCleared()
        compositeDiposable.clear()
    }

    private fun Throwable.toAddressErrorMessage(): Int = when (this) {
        is ServiceNotFoundException -> R.string.account_address_zipcode_not_found
        else -> this.toCommonErrorStringRes()
    }

}


private fun String.isValidFrenchZipcode(): Boolean = this.length == 5 && this.all { it.isDigit() }