package com.intermarche.moninter.ui.store.restricted

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableBoolean
import android.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.Completable
import io.reactivex.disposables.CompositeDisposable

class PrivateStorePasswordViewModelFactory(private val saveDriveStore: SaveUserDriveStoreInteractor,
                                           private val localPreferences: LocalPreferences,
                                           private val storeRepository: StoreRepository) {
    fun supply(store: Store) = PrivateStorePasswordViewModel(saveDriveStore, localPreferences, storeRepository, store)

}

class PrivateStorePasswordViewModel(private val saveDriveStore: SaveUserDriveStoreInteractor,
                                    private val localPreferences: LocalPreferences,
                                    private val storeRepository: StoreRepository,
                                    private val store: Store) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()

    /* *********************************************
     * Exposed
     * *********************************************/
    val password = ObservableString("")
    val continueButtonWording = ObservableInt(R.string.common_continue)
    val error = ObservableInt(0)
    val isLoading = ObservableBoolean(false)

    fun onContinue() {
        compositeDisposable += storeRepository.checkPassword(store.id, password.get())
                .doOnSubscribe {
                    error.set(0)
                    isLoading.set(true)
                }
                .flatMapCompletable { success ->
                    if (success) {
                        localPreferences.grantAccessToStore(store.id)
                        saveDriveStore.execute(store)
                    } else {
                        Completable.error(AuthFailedException())
                    }
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::onSuccess, ::onFailure)

    }

    private fun onSuccess() {
        isLoading.set(false)
        listener?.onStoreSaved(store)
    }

    fun onCancel() {
        listener?.onCancel()
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    /* *********************************************
     * Internal
     * *********************************************/
    private fun onFailure(throwable: Throwable) {
        isLoading.set(false)
        when (throwable) {
            is AuthFailedException -> {
                error.set(R.string.store_private_wrong_password)
                continueButtonWording.set(R.string.common_continue)
            }
            else -> {
                error.set(throwable.toCommonErrorStringRes(true))
                continueButtonWording.set(R.string.retry)
            }
        }
    }

    /* *********************************************
     * Callbacks
     * *********************************************/
    var listener: Listener? = null

    interface Listener {
        fun onStoreSaved(store: Store)
        fun onCancel()
    }
}

private class AuthFailedException : Exception("Auth failed")