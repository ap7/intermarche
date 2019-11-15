package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.Lifecycle.Event.ON_STOP
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class FavouriteListsViewModel(private val favouriteListsRepository: FavouriteListsRepository) : ViewModel(), LifecycleObserver {

    val isLoading = ObservableBoolean(false)
    var visibilityPullToRefresh = ObservableBoolean(true)
    val listVisibility = ObservableBoolean(false)
    var disposable = CompositeDisposable()
    var emptyState = ObservableField<EmptyStateViewModel>()
    val shoppingList = ObservableArrayList<AutobindedViewModel>()
    fun getItemDecoration(context: Context) = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))

    @OnLifecycleEvent(ON_RESUME)
    fun refreshShoppingList() {
        disposable += favouriteListsRepository.getFavouriteShoppingList()
                .doOnSubscribe { isLoading.set(true) }
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
                .doFinally { isLoading.set(false) }
                .subscribe({ onSuccess(it) }, { onFailure(it) })
    }

    @OnLifecycleEvent(ON_STOP)
    fun clear() {
        disposable.clear()
    }

    private fun onSuccess(list: List<ShoppingListItem>) {
        shoppingList.clear()
        visibilityPullToRefresh.set(true)
        if (list.isEmpty()) {
            listVisibility.set(false)
            emptyState.set(EmptyStateViewModel(titleRes = R.string.favourite_shopping_empty_lists_title,
                                               imageRes = R.drawable.ic_shopping_empty_list_error,
                                               infoRes = R.string.favourite_shopping_empty_lists_description))
        } else {
            listVisibility.set(true)
            emptyState.set(null)
            shoppingList.addAll(list.map { shoppingListItem ->
                FavouriteListItemViewModel(shoppingListItem, {
                    callback?.onListItemClick(it)
                })
            })
        }
    }

    private fun onFailure(throwable: Throwable) {
        Timber.e(throwable)
        listVisibility.set(false)
        visibilityPullToRefresh.set(false)
        emptyState.set(EmptyStateViewModel(titleRes = throwable.toCommonErrorStringRes(), imageRes = drawable.img_warning_connect, actions = listOf(
                ActionViewModel(actionRes = string.retry, onClick = ::refreshShoppingList, isPrimary = false)
        )))
    }

    fun onCreateListClick() {
        callback?.onCreateListClick()
    }

    var callback: FavouriteListsViewModelCallback? = null

    interface FavouriteListsViewModelCallback {
        fun onListItemClick(shoppingListItem: ShoppingListItem)
        fun onCreateListClick()
    }
}

class FavouriteListItemViewModel(val item: ShoppingListItem, val onItemClick: ((ShoppingListItem) -> Unit)? = null,
                                 override val layout: Int = R.layout.favourite_lists_item_layout,
                                 override val variable: Int = BR.model) : AutobindedViewModel {
    val listTitle = item.libelle

    fun getProductsNumber(context: Context): String {
        val productsNumber = item.nbProduct
        return if (productsNumber > 1) {
            context.resources.getString(R.string.favourite_shopping_lists_product_number_plural, productsNumber)
        } else context.resources.getString(R.string.favourite_shopping_lists_product_number, productsNumber)
    }

    fun onItemClick(view: View) {
        onItemClick?.invoke(item)
    }
}

class FavouriteListsViewModelFactory(private val favouriteListsRepository: FavouriteListsRepository) {
    fun supply() = FavouriteListsViewModel(favouriteListsRepository)
}