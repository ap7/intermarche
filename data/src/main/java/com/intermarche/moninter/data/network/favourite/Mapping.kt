package com.intermarche.moninter.data.network.favourite

import com.intermarche.moninter.domain.favourite.NameShoppingListRequest
import com.intermarche.moninter.domain.favourite.ShoppingList
import com.intermarche.moninter.domain.favourite.ShoppingListItem

fun ShoppingListJson.toDomain() = ShoppingList(this.shoppingList?.map { it.toDomain() }
                                                       ?: emptyList())

fun ShoppingListItemJson.toDomain() = ShoppingListItem(listId = listId,
                                                       libelle = libelle,
                                                       nbProduct = nbProduct)

fun NameShoppingListRequest.toJson() = NameShoppingListRequestJson(
        name = this.name
)