package com.intermarche.moninter.data.local.cart

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey

@Entity(tableName = "sci_shopping_cart_item")
data class ShoppingCartItemEntity(@PrimaryKey @ColumnInfo(name = "product_id") val productId: String,
                                  @ColumnInfo(name = "quantity") val quantity: Int,
                                  @ColumnInfo(name = "acceptsSubstitution") val acceptsSubstitution: Boolean)