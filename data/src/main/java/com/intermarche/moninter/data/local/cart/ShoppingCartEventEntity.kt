package com.intermarche.moninter.data.local.cart

import androidx.room.ColumnInfo
import androidx.room.Entity
import org.threeten.bp.LocalDateTime

@Entity(tableName = "shopping_cart_event",
        primaryKeys = ["product_id", "date"])
data class ShoppingCartEventEntity(
        @ColumnInfo(name = "product_id") val productId: String,
        @ColumnInfo(name = "private_data") val productPrivateData: String?,
        @ColumnInfo(name = "diff") val quantityDiff: Int,
        @ColumnInfo(name = "date") val date: LocalDateTime,
        @ColumnInfo(name = "accepts_substitution") val acceptsSubstitution: Boolean,
        @ColumnInfo(name = "needs_valorization") val needsValorization: Boolean)
