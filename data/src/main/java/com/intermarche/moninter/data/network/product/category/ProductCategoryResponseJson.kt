package com.intermarche.moninter.data.network.product.category

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson.FAMILY
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson.SHOP
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson.SUB_FAMILY
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson.URL
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaTypeJson.MOBILE
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.TypeJson.BRAND
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.TypeJson.LIST
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.TypeJson.NAVIGATION
import com.intermarche.moninter.domain.product.category.ContributionTile
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType
import com.intermarche.moninter.domain.product.category.ContributionTile.Type
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

@Keep
data class ProductCategoryResponseJson(
    @SerializedName("categories") val categories: List<ProductCategoryJson>,
)

@Keep
data class ProductCategoryJson(
    @SerializedName("id_categorie") val categoryId: Int? = null,
    @SerializedName("libelle") val name: String? = null,
    @SerializedName("image") val imageUrl: String? = null,
    @SerializedName("nb_produits") val productCount: Int? = null,
    @SerializedName("categories") val categories: List<ProductCategoryJson>? = null,
    @SerializedName("images") val images: List<ProductCategoryImageJson>? = null,
    @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean? = null,
    @SerializedName("shopId") val shopId: String? = null,
    @SerializedName("editorialTiles") val contributionTiles: List<ContributionTileJson>? = null,
)

@Keep
data class ContributionTileJson(
    @SerializedName("id")
    val id: String?,
    @SerializedName("label")
    val label: String?,
    @SerializedName("type")
    val type: TypeJson?,
    @SerializedName("medias")
    val medias: List<ContributionMediaJson>?,
) {

    @Keep
    enum class TypeJson {
        @SerializedName("BRAND")
        BRAND,

        @SerializedName("LIST")
        LIST,

        @SerializedName("NAVIGATION")
        NAVIGATION,
    }

    @Keep
    data class ContributionMediaJson(
        @SerializedName("linkType")
        val linkType: MediaLinkTypeJson?,
        @SerializedName("type")
        val type: MediaTypeJson?,
        @SerializedName("imageUrl")
        val imageUrl: String?,
        @SerializedName("link")
        val link: String?,
    ) {

        @Keep
        enum class MediaTypeJson {
            @SerializedName("DESKTOP")
            DESKTOP,

            @SerializedName("MOBILE")
            MOBILE,
        }

        @Keep
        enum class MediaLinkTypeJson {
            @SerializedName("FAMILY")
            FAMILY,

            @SerializedName("SUB_FAMILY")
            SUB_FAMILY,

            @SerializedName("SHOP")
            SHOP,

            @SerializedName("URL")
            URL,
        }
    }
}

@Keep
data class ProductCategoryImageJson(val url: String?, val format: ProductCategoryImageFormat)

@Keep
enum class ProductCategoryImageFormat {
    @SerializedName("Standard")
    STANDARD,

    @SerializedName("Paysage")
    LANDSCAPE,

    @SerializedName("Portrait")
    PORTRAIT,

    @SerializedName("Carré")
    SQUARE,
}

fun ProductCategoryJson.getImageSquareUrl(): String? {
    return images?.firstOrNull { it.format == ProductCategoryImageFormat.SQUARE }?.url
}

fun ContributionTileJson.toDomain(): ContributionTile? {
    val type = type.toDomain()
    val media = medias.toDomain()
    return if (media.isEmpty() || type == null || label.isNullOrBlank()) {
        null
    } else {
        ContributionTile(
            type = type,
            medias = media,
            label = label,
        )
    }
}

private fun Iterable<ContributionMediaJson>?.toDomain(): List<ContributionMedia> =
    this?.mapNotNull {
        it.toDomain()
    } ?: emptyList()

@OptIn(ExperimentalContracts::class)
private fun ContributionMediaJson.toDomain(): ContributionMedia? =
    this.takeIf { this.type == MOBILE }?.let { media ->
        val mediaType = media.linkType.toDomain()
        if (isContributionMediaValid(media.imageUrl, media.link, mediaType)) {
            ContributionMedia(
                linkType = mediaType,
                imageUrl = media.imageUrl,
                link = media.link,
            )
        } else {
            null
        }
    }

@ExperimentalContracts
private fun isContributionMediaValid(
    imageUrl: String?,
    link: String?,
    type: MediaLinkType?,
): Boolean {
    contract {
        returns(true) implies (imageUrl != null && link != null && type != null)
    }
    return !(imageUrl.isNullOrBlank() || link.isNullOrBlank() || type == null)
}

private fun MediaLinkTypeJson?.toDomain(): MediaLinkType? = when (this) {
    FAMILY -> MediaLinkType.FAMILY
    SHOP -> MediaLinkType.SHOP
    URL -> MediaLinkType.URL
    SUB_FAMILY -> MediaLinkType.SUB_FAMILY
    null -> null
}

private fun ContributionTileJson.TypeJson?.toDomain(): Type? = when (this) {
    BRAND -> Type.BRAND
    LIST -> Type.LIST
    NAVIGATION -> Type.NAVIGATION
    null -> null
}
