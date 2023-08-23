package com.intermarche.moninter.domain.favourite

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ShoppingList(val shoppingList: List<ShoppingListItem>) : Parcelable

@Parcelize
@Keep
data class ShoppingListItem(
    val listId: Int,
    val libelle: String,
    val nbProduct: Int,
) : Parcelable
