package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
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

@Suppress("TooManyFunctions")
class FavouriteListsViewModel(private val favouriteListsRepository: FavouriteListsRepository) :
    ViewModel(), DefaultLifecycleObserver {

    val isLoading = ObservableBoolean(false)
    var visibilityPullToRefresh = ObservableBoolean(true)
    val listVisibility = ObservableBoolean(false)
    var disposable = CompositeDisposable()
    var emptyState = ObservableField<EmptyStateViewModel>()
    val shoppingList = ObservableArrayList<AutobindedViewModel>()
    fun getItemDecoration(context: Context) =
        listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        reloadLists()
    }

    fun reloadLists() {
        refreshingLists(force = false)
    }

    fun onSwipeToRefresh() {
        refreshingLists(force = true)
    }

    private fun refreshingLists(force: Boolean = false) {
        disposable += favouriteListsRepository.getFavouriteShoppingLists(force = force)
            .doOnSubscribe { isLoading.set(true) }
            .observeOn(ItmSchedulers.mainThread())
            .subscribeOn(ItmSchedulers.io())
            .doFinally { isLoading.set(false) }
            .subscribe({ onRefreshSuccess(it) }, { onRefreshFailure(it) })
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        disposable.clear()
    }

    fun clear() {
        disposable.clear()
    }

    private fun onRefreshSuccess(list: List<ShoppingListItem>) {
        shoppingList.clear()
        visibilityPullToRefresh.set(true)
        if (list.isEmpty()) {
            listVisibility.set(false)
            emptyState.set(
                EmptyStateViewModel(
                    titleRes = R.string.favourite_shopping_empty_lists_title,
                    imageRes = R.drawable.ic_shopping_empty_list_error,
                    infoRes = R.string.favourite_shopping_empty_lists_description,
                ),
            )
        } else {
            listVisibility.set(true)
            emptyState.set(null)
            shoppingList.addAll(
                list.map { shoppingListItem ->
                    FavouriteListItemViewModel(shoppingListItem, onItemClick = {
                        callback?.onListItemClick(it)
                    }, onMoreMenuClick = { view: View, item: ShoppingListItem ->
                        val itemPosition = shoppingList.indexOfFirst {
                            (it as FavouriteListItemViewModel).item == item
                        }
                        if (itemPosition != -1) {
                            callback?.onMoreMenuCLick(view, itemPosition)
                        }
                    })
                },
            )
        }
    }

    private fun onRefreshFailure(throwable: Throwable) {
        Timber.e(throwable)
        listVisibility.set(false)
        visibilityPullToRefresh.set(false)
        emptyState.set(
            EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(),
                imageRes = drawable.img_warning_connect,
                actions = listOf(
                    ActionViewModel(
                        actionRes = string.retry,
                        onClick = {
                            refreshingLists(true)
                        },
                        isPrimary = false,
                    ),
                ),
            ),
        )
    }

    fun onCreateListClick() {
        callback?.onCreateListClick()
    }

    fun deleteShoppingList(listId: Int) {
        disposable += favouriteListsRepository.deleteFavouriteShoppingList(listId)
            .doOnSubscribe { isLoading.set(true) }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doFinally {
                isLoading.set(false)
                callback?.notifyAdapter()
            }
            .subscribe({ onDeleteSuccess() }, { onDeleteFailure(it) })
    }

    private fun onDeleteFailure(it: Throwable) {
        Timber.e(it)
        callback?.displayErrorSnackBar(it)
    }

    private fun onDeleteSuccess() {
        reloadLists()
        callback?.onSuccessfulListDelete()
    }

    var callback: FavouriteListsViewModelCallback? = null

    interface FavouriteListsViewModelCallback {
        fun onListItemClick(shoppingListItem: ShoppingListItem)
        fun onCreateListClick()
        fun notifyAdapter()
        fun displayErrorSnackBar(it: Throwable)
        fun onSuccessfulListDelete()
        fun onMoreMenuCLick(view: View, itemPosition: Int)
    }
}

class FavouriteListItemViewModel(
    val item: ShoppingListItem,
    val onItemClick: ((ShoppingListItem) -> Unit)? = null,
    val onMoreMenuClick: ((View, ShoppingListItem) -> Unit)? = null,
    override val layout: Int = R.layout.favourite_lists_item_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val listTitle = item.libelle

    fun getProductsNumber(context: Context): String {
        val productsNumber = item.nbProduct
        return if (productsNumber > 1) {
            context.resources.getString(
                R.string.favourite_shopping_lists_product_number_plural,
                productsNumber,
            )
        } else {
            context.resources.getString(
                R.string.favourite_shopping_lists_product_number,
                productsNumber,
            )
        }
    }

    fun onItemClick(view: View) {
        onItemClick?.invoke(item)
    }

    fun onMoreMenuClick(view: View) {
        onMoreMenuClick?.invoke(view, item)
    }
}

class FavouriteListsViewModelFactory(private val favouriteListsRepository: FavouriteListsRepository) {
    fun supply() = FavouriteListsViewModel(favouriteListsRepository)
}
