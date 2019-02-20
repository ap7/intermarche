package com.intermarche.moninter.domain.cart

import org.threeten.bp.ZonedDateTime

data class ElementsForSync(
        val snapshot: CartSnapshot?,
        val events: List<CartEvent>
)

data class CartSnapshot(val lastSyncDate: ZonedDateTime,
                        val syncedItems: List<SnapshotItem>,
                        val price: Double)

data class SnapshotItem(val productId: String,
                        val privateData: String,
                        val acceptSubstitution: Boolean,
                        val quantity: Int,
                        val price: Double,
                        val comment:String)
