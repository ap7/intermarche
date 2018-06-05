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
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class EditCityViewModel(private val userAddressesRepository: UserAddressesRepository) : ViewModel() {

    private val compositeDiposable = CompositeDisposable()

    /* ****************************************
     * Exposed fields
     * ****************************************/

    val city = ObservableField<String>()
    val cities = ObservableArrayList<Pair<String, String>>()
    val zipCode = ObservableField<String>()
    val isLoading = ObservableBoolean(false)
    val error = ObservableInt()

    val cityValidator = DelegatedField<String> {
        when {
            it == null -> Either(false, R.string.signup_error_field_required)
            cities.map { it.second }.contains(it) -> Either.OK
            else -> Either(false, R.string.error_unexpected)
        }
    }

    fun retry() {
        compositeDiposable += safelyGetCityNamesForZipcode(zipCode.get()).subscribe()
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
            }
            .onErrorComplete()

    init {
        compositeDiposable += zipCode.observe()
                .doOnEach {
                    city.set(null)
                    cities.clear()
                }
                .filter { it.isValidFrenchZipcode() }
                .flatMapMaybe(::safelyGetCityNamesForZipcode)
                .subscribe()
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