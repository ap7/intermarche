package com.intermarche.moninter.ui

import android.content.Context
import com.intermarche.moninter.R

fun showAddProductLimitationDialog(context: Context, numberOfProductsToDelete: Int = 0) =
    context.showAlertDialog {
        setTitle(context.resources.getString(R.string.dialog_products_limitation_title))
        setMessage(
            if (numberOfProductsToDelete == 0) {
                context.resources.getString(R.string.dialog_products_limitation_description)
            } else {
                context.resources.getString(
                    R.string.dialog_products_limitation_description_with_products_to_delete_number,
                    numberOfProductsToDelete,
                )
            },
        )
        setPositiveButton(R.string.ok) { dialog, _ ->
            dialog.dismiss()
        }
    }
