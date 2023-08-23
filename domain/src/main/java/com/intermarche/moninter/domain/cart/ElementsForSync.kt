package com.intermarche.moninter.domain.cart

import androidx.annotation.Keep
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.product.SimilarOffer
import org.threeten.bp.ZonedDateTime

@Keep
data class ElementsForSync(
    val snapshot: CartSnapshot?,
    val events: List<CartEvent>,
)

@Keep
data class CartSnapshot(
    val lastSyncDate: ZonedDateTime,
    val syncedItems: List<SnapshotItem>,
    val acceptSubstitution: Boolean? = true,
    val price: Double,
    val detailsPaniers: DetailsPaniers?,
)

@Keep
data class SnapshotItem(
    val productId: String,
    val privateData: String,
    val acceptSubstitution: Boolean,
    val quantity: Int,
    val price: Double,
    val offers: List<SimilarOffer>? = emptyList(),
    val comment: String,
    val itemId: String? = null,
    val itemParentId: String? = null,
    val catalog: CatalogType? = null,
    val sellerId: String? = null,
    val sellerName: String? = null,
    val productJson: String? = null,
    val modificationDate: ZonedDateTime? = null,
)
