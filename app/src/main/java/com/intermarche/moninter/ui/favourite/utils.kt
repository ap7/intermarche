package com.intermarche.moninter.ui.favourite

import android.app.Activity
import android.content.Context
import android.view.View
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.SnackbarType.ERROR
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.rootView

fun displayConfirmationSnackBar(context: Context, listItem: ListItemViewModel,view:View?=null) {
    (context as? Activity)?.displaySnackbar(messageResId = R.string.favourite_shopping_update_list_snackbar_message,
                                            actionResId = R.string.favourite_shopping_update_list_snackbar_action,
                                            snackbarType = ERROR,
                                            view = view?:context.rootView,
                                            duration = Snackbar.LENGTH_LONG) { launchListDetailsActivity(context = context, listItem = listItem) }
}

private fun launchListDetailsActivity(context: Context, listItem: ListItemViewModel) {
    (context as? Activity)?.goTo(FavouriteShoppingListDetailsActivity.createIntent(context, listItem.listId, listItem.name, listSize = listItem.item.nbProduct))
}