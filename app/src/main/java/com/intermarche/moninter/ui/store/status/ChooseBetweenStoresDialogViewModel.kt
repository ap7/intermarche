package com.intermarche.moninter.ui.store.status

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableBoolean
import android.databinding.ObservableInt
import com.intermarche.moninter.core.fullStoreName
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable

class ChooseBetweenStoresDialogViewModelFactory(private val saveDriveStoreInteractor: SaveUserDriveStoreInteractor) {
    fun supply(stores: Array<Store>) = ChooseBetweenStoresDialogViewModel(saveDriveStoreInteractor, stores)
}

class ChooseBetweenStoresDialogViewModel(private val saveDriveStoreInteractor: SaveUserDriveStoreInteractor, stores: Array<Store>) : ViewModel() {
    val candidates = stores.map { CandidateStoreViewModel(it) }

    val isValid = ObservableBoolean(false)

    val isLoading = ObservableBoolean(false)

    val error = ObservableInt(0)

    fun onCheckChanged() {
        candidates.any { it.isChosen.get() }.let { oneIsChecked ->
            isValid.set(oneIsChecked)
        }
    }

    private val compositeDisposable = CompositeDisposable()

    fun terminate() {
        val chosenStore = candidates.firstOrNull { it.isChosen.get() }?.store ?: return

        compositeDisposable += chosenStore.let {
            saveDriveStoreInteractor.execute(it)
                    .subscribeOn(ItmSchedulers.io())
                    .doOnSubscribe {
                        isLoading.set(true)
                        error.set(0)
                    }
                    .doFinally { isLoading.set(false) }
                    .subscribe({ listener?.onStoreChosen() },
                               { error.set(it.toCommonErrorStringRes(true)) })
        }
    }

    interface Listener {
        fun onStoreChosen()
    }

    var listener: Listener? = null

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

class CandidateStoreViewModel(val store: Store) {
    val name = store.fullStoreName
    val isChosen = ObservableBoolean(false)
}