package com.intermarche.moninter.ui.account.management.address

import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Either
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.regex.Pattern

class EditCityViewModel(
    private val userAddressesRepository: UserAddressesRepository,
    restrictToStore: Boolean,
) : ViewModel() {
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

    val city = ObservableField<String>("")
    val cities = ObservableField<Array<String>>(emptyArray())
    val isEnabled = ObservableBoolean(false)

    val zipCode = ObservableField<String>()
    val isLoading = ObservableBoolean(false)
    val error = ObservableInt()
    val cityError = ObservableInt()

    val cityValidator = DelegatedField<String> {
        when {
            it == null || it.isBlank() -> Either(false, R.string.signup_error_field_required)
            cities.get()?.toList()?.contains(it) == true -> Either.OK
            else -> Either(false, R.string.error_unexpected)
        }
    }

    fun retry() {
        zipCode.get()?.let {
            compositeDiposable += safelyGetCityNamesForZipcode(it).subscribe({}, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.zipCode.get()",
                )
            })
        }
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
            cities.set(emptyArray())
            cities.set(citiesFromServer.toTypedArray())
            citiesFromServer.singleOrNull()?.let { city.set(it) }
                ?: lastValidCity?.let { if (citiesFromServer.contains(it)) city.set(it) }
        }
        .onErrorComplete()

    private var lastValidCity: String? = null

    init {
        cities.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                isEnabled.set(cities.get()?.isNotEmpty() ?: false)
            }
        })
        compositeDiposable += zipCode.observe()
            .doOnEach { _ ->
                city.get()?.let { lastValidCity = it }
                city.set("")
                cityError.set(0)
                error.set(0)
                cities.set(emptyArray())
            }
            .filter { it.isValidDefaultCountryZipcode() }
            .flatMapMaybe(::safelyGetCityNamesForZipcode)
            .subscribe({}, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.zipCode.observe()",
                )
            })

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
                .subscribe({ success ->
                    isLoading.set(false)
                    if (success) listener?.onAddressValidated()
                }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.city.observe()",
                    )
                })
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

private fun String.isValidDefaultCountryZipcode(): Boolean = Pattern.matches(
    AppVariantConfig.defaultPostalCode,
    this,
)
