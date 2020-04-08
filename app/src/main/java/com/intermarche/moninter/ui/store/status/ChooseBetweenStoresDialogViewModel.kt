package com.intermarche.moninter.ui.store.status

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class ChooseBetweenStoresDialogViewModelFactory(private val saveDriveStoreInteractor: SaveUserDriveStoreInteractor,
                                                private val userProfile: UserProfile,
                                                private val usualProductsRepository: ProductSearchRepository) {
    fun supply(stores: Array<Store>) = ChooseBetweenStoresDialogViewModel(saveDriveStoreInteractor, stores, userProfile, usualProductsRepository)
}

class ChooseBetweenStoresDialogViewModel(private val saveDriveStoreInteractor: SaveUserDriveStoreInteractor, val stores: Array<Store>, private val userProfile: UserProfile, private val usualProductsRepository: ProductSearchRepository) : ViewModel() {
    val candidates = stores.map { CandidateStoreViewModel(it) }

    val isValid = ObservableBoolean(false)

    val isLoading = ObservableBoolean(false)

    val isCancelProcessLoading = ObservableBoolean(false)

    val isCancelProcessVisible = ObservableBoolean(false)

    //Chose remote pdv account.
    fun onCancelClick() {
        val currentAccountStore = stores.firstOrNull { it.id == userProfile.getAccount()?.storeId }
        val oldStore = stores.firstOrNull { it.id != currentAccountStore?.id }
        currentAccountStore?.let {
            val otherStores = oldStore?.let {
                listOf(it)
            } ?: emptyList()
            saveRemoteAccount(it, otherStores)
        }
    }

    private fun saveRemoteAccount(remoteStore: Store, otherStores: List<Store>) {
        compositeDisposable += saveDriveStoreInteractor.saveStoreLocally(remoteStore)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    error.set(0)
                }
                .doFinally { isLoading.set(false) }
                .subscribe({
                               inValidateCacheAfterChangeStore(otherStores)
                               listener?.onStoreChosen(remoteStore)
                           },
                           {
                               isCancelProcessVisible.set(true)
                               error.set(it.toCommonErrorStringRes(true))
                           })

    }

    val error = ObservableInt(0)

    fun onCheckChanged() {
        candidates.any { it.isChosen.get() }.let { oneIsChecked ->
            isValid.set(oneIsChecked)
        }
    }

    private val compositeDisposable = CompositeDisposable()

    fun terminate() {
        val chosenStore = candidates.firstOrNull { it.isChosen.get() }?.store ?: return
        val oldStore = candidates.filter { !it.isChosen.get() }
                .map { it.store }

        compositeDisposable += chosenStore.let {
            saveDriveStoreInteractor.execute(it)
                    .subscribeOn(ItmSchedulers.io())
                    .doOnSubscribe {
                        isLoading.set(true)
                        isCancelProcessVisible.set(false)
                        error.set(0)
                    }
                    .doFinally { isLoading.set(false) }
                    .subscribe({
                                   inValidateCacheAfterChangeStore(oldStore)
                                   listener?.onStoreChosen()
                               },
                               {
                                   isCancelProcessVisible.set(true)
                                   error.set(it.toCommonErrorStringRes(true))
                               })
        }
    }

    fun inValidateCacheAfterChangeStore(storeIds: List<Store>) {
        userProfile.getAuthProfile()?.accountId?.let { accountId ->
            Observable.fromIterable(storeIds)
                    .flatMap {
                        usualProductsRepository.invalidateCacheUsualProducts(accountId = accountId, store = Optional(it))
                    }
                    .subscribe({
                                   Timber.e("Entry removed")
                               },
                               {
                                   CrashlyticsExceptionReporter.reportNotFatalException(it, "${ChooseBetweenStoresDialogViewModelFactory::class.java.simpleName}inValidateCacheAfterChangeStore")
                                   Timber.e(it.toString())
                               })
        }
    }

    interface Listener {
        fun onStoreChosen(remoteStore: Store? = null)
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