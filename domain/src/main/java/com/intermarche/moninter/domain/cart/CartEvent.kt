package com.intermarche.moninter.domain.cart

import androidx.annotation.Keep
import com.intermarche.moninter.domain.BuildConfig
import org.threeten.bp.ZonedDateTime

@Keep
data class CartEvent(
    val id: Long,
    val productId: String,
    val productPrivateData: String?,
    val quantityDiff: Int,
    val needsValorization: Boolean,
    val acceptsSubstitution: Boolean,
    val date: ZonedDateTime,
    val type: CartEventType,
    val comment: String,
    val offerId: String? = null,
    val quantityCount: Int? = null,
    val itemId: String? = null,
    val itemParentId: String? = null,
    val catalog: CatalogType? = null,
    val sellerId: String? = null,
    val lastQuantity: Int? = null,
    val sponsorshipTag: String? = null
)

@Keep
enum class CartEventType {
    QUANTITY, SUBSTITUTION, CART_SUBSTITUTION, COMMENT, QUANTITY_MKP
}

@Keep
enum class CatalogType {
    PDV, MKP
}

val defaultCatalogType by lazy {
    if (BuildConfig.FLAVOR == "pt") {
        listOf(CatalogType.PDV)
    } else {
        listOf(
            CatalogType.PDV,
            CatalogType.MKP
        )
    }
}
