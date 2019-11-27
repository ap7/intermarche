package com.intermarche.moninter.ui.favourite

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.Lifecycle.Event.ON_STOP
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class FavouriteViewModel(private val storesManager: UserStoresManager,
                         private val userSession: UserSession) : ViewModel(), LifecycleObserver {

    val layoutVisibility = ObservableBoolean(false)

    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()

    fun onFavouriteProductsClick() = callback?.launchFavouriteProductsActivity()

    fun onFavouriteListsClick() = callback?.launchFavouriteListsActivity()

    private var disposable = CompositeDisposable()

    @OnLifecycleEvent(ON_RESUME)
    fun onResume() {
        if (!userSession.isSignedIn()) {
            showNotConnectedEmptyState()
        } else observeStoreState()
    }


    private fun observeStoreState() {
        disposable += storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               when (it) {
                                   is StorePresent -> {
                                       if (it.store.eCommerceIsAvailable()) {
                                           emptyStateViewModel.set(null)
                                           layoutVisibility.set(true)
                                       } else showNotEcomEmptyState()
                                   }
                                   else -> callback?.handleStoreState(it)
                               }
                           }, {
                               Timber.e(it)
                           })

    }

    @OnLifecycleEvent(ON_STOP)
    fun onStop() {
        disposable.clear()
    }

    private fun showNotEcomEmptyState() {
        emptyStateViewModel.set(EmptyStateViewModel(titleRes = string.favourite_activity_not_ecommerce_pdv_title,
                                                    imageRes = drawable.img_usual_products,
                                                    infoRes = string.favourite_activity_not_ecommerce_pdv_description,
                                                    actions = listOf(
                                                            ActionViewModel(actionRes = string.home_change_store,
                                                                            onClick = {
                                                                                callback?.onChangePdv()
                                                                            },
                                                                            isPrimary = true)
                                                    )))
    }

    private fun showNotConnectedEmptyState() {
        emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.favourite_activity_not_connected_title,
                                                    imageRes = R.drawable.img_usual_products,
                                                    infoRes = R.string.favourite_activity_not_connected_description,
                                                    actions = listOf(ActionViewModel(actionRes = string.usual_products_not_signed_state_sign_up,
                                                                                     onClick = { callback?.onSignUpClick() },
                                                                                     isPrimary = true),
                                                                     ActionViewModel(actionRes = string.usual_products_not_signed_state_sign_in,
                                                                                     onClick = { callback?.onSignInClick() },
                                                                                     isPrimary = false,
                                                                                     actionDescriptionRes = string.favourite_activity_create_account))))
    }

    var callback: Callback? = null

    interface Callback {
        fun launchFavouriteProductsActivity()
        fun launchFavouriteListsActivity()
        fun onChangePdv()
        fun onSignUpClick()
        fun onSignInClick()
        fun handleStoreState(storeStatus: StoreStatus)
    }
}

class FavouriteViewModelFactory(val storesManager: UserStoresManager, val userSession: UserSession) {
    fun supply() = FavouriteViewModel(storesManager, userSession = userSession)
}