package com.intermarche.moninter.data.network.favourite

import com.google.gson.annotations.SerializedName

data class ShoppingListJson(@SerializedName("listesCourse") val shoppingList: List<ShoppingListItemJson>?)

data class ShoppingListItemJson(@SerializedName("idListeCourses") val listId: Int,
                                @SerializedName("libelle") val libelle: String,
                                @SerializedName("dateCreation") val creationDate: String?,
                                @SerializedName("nombreProduits") val nbProduct: Int)
