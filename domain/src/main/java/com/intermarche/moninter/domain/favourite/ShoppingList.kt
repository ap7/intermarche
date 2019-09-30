package com.intermarche.moninter.domain.favourite

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ShoppingList(val shoppingList: List<ShoppingListItem>) : Parcelable

@Parcelize
data class ShoppingListItem(val listId: Int,
                            val libelle: String,
                            val nbProduct: Int) : Parcelable