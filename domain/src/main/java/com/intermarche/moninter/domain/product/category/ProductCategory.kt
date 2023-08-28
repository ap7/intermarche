package com.intermarche.moninter.domain.product.category

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.isFrFlavor
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ProductCategory(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val productCount: Int,
    val hasSubCategories: Boolean,
    val isPresentAlcoholProduct: Boolean? = null,
    val shopId: String? = null,
    val imageSquareUrl: String? = null,
    val contributionTiles: List<ContributionTile> = emptyList(),
) : Parcelable

@Parcelize
@Keep
data class SimplifiedProductCategory(
    val id: Int,
    val name: String,
) : Parcelable

val PROMO_SHOP_ID by lazy {
    if (isFrFlavor()) "1332" else "2119"
}

@Keep
val NEWS_SHOP_IDS = listOf("11961", "11805")

@Keep
const val MKP_UNIVERSE_ID = 12195

@Parcelize
data class ContributionTile(
    val type: Type,
    val label: String,
    val medias: List<ContributionMedia>,
) : Parcelable {
    @Keep
    enum class Type {
        BRAND,
        LIST,
        NAVIGATION,
    }

    @Parcelize
    @Keep
    data class ContributionMedia(
        val linkType: MediaLinkType,
        val imageUrl: String,
        val link: String,
    ) : Parcelable {
        @Keep
        enum class MediaLinkType {
            FAMILY,
            SUB_FAMILY,
            SHOP,
            URL,
        }
    }
}
