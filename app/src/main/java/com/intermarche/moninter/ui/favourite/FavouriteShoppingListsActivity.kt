package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.ItemTouchHelper
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.FavouriteListsViewModel.FavouriteListsViewModelCallback
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment.GeneralFormDialogFragmentListener
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment.PopupContext
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment.PopupContext.CREATE_LIST
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment.PopupContext.RENAME_LIST
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.SwipeLeftRightCallbacks
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.SnackbarType.ERROR
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showPopupMenu
import javax.inject.Inject
import kotlinx.android.synthetic.main.favourite_shopping_lists_activity.*

class FavouriteShoppingListsActivity :
    NavigableShoppingCartToolbarActivity(
        R.layout.favourite_shopping_lists_activity,
        Type.FAVOURITES
    ),
    FavouriteListsViewModelCallback,
    GeneralFormDialogFragmentListener {

    @Inject
    lateinit var favouriteListsViewModelFactory: FavouriteListsViewModelFactory

    private lateinit var favouriteListsViewModel: FavouriteListsViewModel

    override val bindings by bind<com.intermarche.moninter.databinding.FavouriteShoppingListsActivityBinding>(
        R.id.shopping_list_layout
    )

    private var alertDialog: AlertDialog? = null

    private var listIdToDelete: Int = 0

    private val itemTouchHelper by lazy {
        ItemTouchHelper(
            SwipeLeftRightCallbacks(
                context = this,
                leftImageRes = R.drawable.ic_trash_white,
                rightImageRes = R.drawable.ic_edit,
                onLeftSwipe = {
                    deleteShoppingList(it)
                },
                onRightSwipe = {
                    renameShoppingList(it)
                }
            )
        )
    }

    companion object {
        fun createIntent(source: Context) = source.intentFor<FavouriteShoppingListsActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        favouriteListsViewModel = getViewModel {
            favouriteListsViewModelFactory.supply()
        }
        bindings.model = favouriteListsViewModel
        favouriteListsViewModel.callback = this
        itemTouchHelper.attachToRecyclerView(bindings.shoppingListRecycler)
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendShoppingListViewDisplayTag()
    }

    override fun onDestroy() {
        super.onDestroy()
        favouriteListsViewModel.callback = null
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            handleBack(FavouriteActivity.createIntent(this))
        }
        return true
    }

    override fun onListItemClick(shoppingListItem: ShoppingListItem) {
        goTo(
            FavouriteShoppingListDetailsActivity.createIntent(
                this,
                shoppingListItem.listId,
                shoppingListItem.libelle,
                shoppingListItem.nbProduct
            )
        )
    }

    override fun onCreateListClick() {
        notifyAdapter()
        ShoppingListEditTextDialogFragment.newInstance(
            fragmentManager = supportFragmentManager,
            popupContext = PopupContext.CREATE_LIST
        )
    }

    override fun onSuccessfulListOperation(popupContext: PopupContext) {
        if (popupContext == CREATE_LIST) {
            tagManager.tagEvent(
                context = this,
                appellant = getString(R.string.interaction_create_shopping_list),
                eventLabel = getString(R.string.event_label_succes)
            )
        }
        displaySnackbar(
            view = shopping_list_layout,
            message = if (popupContext == CREATE_LIST) R.string.add_shopping_list_snackbar_success
            else R.string.rename_shopping_list_snackbar_success,
            duration = Snackbar.LENGTH_LONG
        )
        favouriteListsViewModel.reloadLists()
    }

    private fun renameShoppingList(adapterPosition: Int) {
        ShoppingListEditTextDialogFragment.newInstance(
            fragmentManager = supportFragmentManager,
            popupContext = RENAME_LIST,
            listId = (favouriteListsViewModel.shoppingList[adapterPosition] as FavouriteListItemViewModel).item.listId
        )
    }

    private fun deleteShoppingList(adapterPosition: Int) {
        alertDialog = showAlertDialog {
            setTitle(R.string.delete_shopping_list_popup_title)
            setMessage(R.string.delete_shopping_list_popup_body)
            setOnDismissListener(
                DialogInterface.OnDismissListener {
                    notifyAdapter()
                }
            )
            setPositiveButton(R.string.delete) { dialog, _ ->
                dialog.dismiss()
                listIdToDelete =
                    (favouriteListsViewModel.shoppingList[adapterPosition] as FavouriteListItemViewModel).item.listId
                favouriteListsViewModel.deleteShoppingList(listId = listIdToDelete)
            }
            setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
        }
    }

    override fun displayErrorSnackBar(it: Throwable) {
        displaySnackbar(
            view = shopping_list_layout,
            message = it.toCommonErrorString(resources),
            actionLabel = R.string.retry,
            snackbarType = ERROR,
            duration = Snackbar.LENGTH_LONG
        ) { favouriteListsViewModel.deleteShoppingList(listIdToDelete) }
    }

    override fun notifyAdapter() {
        shopping_list_recycler.adapter?.notifyDataSetChanged()
    }

    override fun notifyListAdapter() {
        notifyAdapter()
    }

    override fun onSuccessfulListDelete() {
        displaySnackbar(
            view = shopping_list_layout,
            message = R.string.delete_shopping_list_snackbar_success,
            duration = Snackbar.LENGTH_LONG
        )
    }

    override fun onMoreMenuCLick(view: View, itemPosition: Int) {
        val menu = R.menu.favourite_shopping_list_item_menu
        view.showPopupMenu(menu) { item ->
            when (item.itemId) {
                R.id.favourite_shopping_list_menu_delete -> deleteShoppingList(itemPosition)
                R.id.favourite_shopping_list_menu_rename -> renameShoppingList(itemPosition)
            }
        }
    }
}
