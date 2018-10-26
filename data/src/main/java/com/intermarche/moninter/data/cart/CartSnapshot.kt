package com.intermarche.moninter.data.cart

import org.threeten.bp.ZonedDateTime

data class CartSnapshot(val lastSyncDate: ZonedDateTime,
                        val syncedItems: List<SnapshotItem>)

data class SnapshotItem(val productId: String,
                        val privateData: String,
                        val acceptSubstitution: Boolean,
                        val quantity: Int)
