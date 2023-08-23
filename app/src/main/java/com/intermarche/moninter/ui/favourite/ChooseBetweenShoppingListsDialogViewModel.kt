package com.intermarche.moninter.ui.favourite

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class ChooseBetweenShoppingListsDialogViewModelFactory(
    var favouriteListsRepository: FavouriteListsRepository,
) {
    fun supply(product: Product) = ChooseBetweenShoppingListsDialogViewModel(
        favouriteListsRepository = favouriteListsRepository,
        product = product,
    )
}

class ChooseBetweenShoppingListsDialogViewModel(
    private val favouriteListsRepository: FavouriteListsRepository,
    val product: Product,
) : ViewModel(), DefaultLifecycleObserver {

    val isLoading = ObservableBoolean(false)
    val isButtonLoading = ObservableBoolean(false)
    val isRetryVisible = ObservableBoolean(false)
    val isValid = ObservableBoolean(false)
    val isError = ObservableBoolean(false)
    val error = ObservableInt(0)
    var disposable = CompositeDisposable()
    val shoppingList = ObservableArrayList<ListItemViewModel>()

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        refreshShoppingList()
    }

    private fun refreshShoppingList() {
        disposable += favouriteListsRepository.getFavouriteShoppingLists(force = false)
            .doOnSubscribe { isLoading.set(true) }
            .observeOn(ItmSchedulers.mainThread())
            .subscribeOn(ItmSchedulers.io())
            .doFinally { isLoading.set(false) }
            .subscribe({ onSuccess(it) }, { onFailure(it) })
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        clear()
    }

    private fun clear() {
        disposable.clear()
    }

    private fun onSuccess(list: List<ShoppingListItem>) {
        shoppingList.clear()
        isError.set(false)
        isRetryVisible.set(false)
        shoppingList.addAll(
            list.map { shoppingListItem ->
                ListItemViewModel(shoppingListItem)
            },
        )
    }

    private fun onFailure(throwable: Throwable) {
        Timber.e(throwable)
        isError.set(true)
        isRetryVisible.set(true)
        error.set(throwable.toCommonErrorStringRes())
    }

    fun onRetryClick() {
        refreshShoppingList()
    }

    fun onCheckChanged() {
        isValid.set(true)
    }

    fun onCreateNewListClick() {
        listener?.closePopup()
        listener?.displayListCreationPopup()
    }

    fun onAddToListClick() {
        val selectedListItem = shoppingList.firstOrNull { it.isChosen.get() }
        selectedListItem?.listId?.let {
            favouriteListsRepository.updateProductsInList(
                listId = it.toString(),
                productList = listOf(product),
                isAddCall = true,
            )
                .doOnSubscribe {
                    isButtonLoading.set(true)
                    isRetryVisible.set(false)
                }
                .doFinally {
                    isButtonLoading.set(false)
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    isError.set(false)
                    listener?.onSuccessfullCall(selectedListItem)
                }, { throwable ->
                    isError.set(true)
                    error.set(throwable.toCommonErrorStringRes())
                })
        }
    }

    fun onCancelClick() {
        listener?.closePopup()
    }

    var listener: ShoppingListChooserPopupListener? = null

    interface ShoppingListChooserPopupListener {
        fun closePopup()
        fun onSuccessfullCall(shoppingListItem: ListItemViewModel)
        fun displayListCreationPopup()
    }
}

class ListItemViewModel(val item: ShoppingListItem) {
    val name = item.libelle
    val listId = item.listId
    val isChosen = ObservableBoolean(false)
}
