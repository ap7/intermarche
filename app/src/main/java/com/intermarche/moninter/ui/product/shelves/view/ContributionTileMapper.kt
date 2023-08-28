package com.intermarche.moninter.ui.product.shelves.view

import android.net.Uri
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.FAMILY
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.SHOP
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.SUB_FAMILY
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.URL
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.NAVIGATION
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.system.resolveDeeplinkUriForPath

private const val DEEP_LINK_SHOP_BASE_PATH = "/boutique/"
private const val DEEP_LINK_FAMILY_BASE_PATH = "/rayons/"

fun ProductCategory.retrieveNavigationMedia(): List<ContributionTileUi> =
    this.contributionTiles.filter {
        it.type == NAVIGATION
    }.mapNotNull { tile ->
        tile.medias.firstOrNull()?.let { contributionMedia ->
            contributionMedia.resolveRedirectUri()?.let { uri ->
                ContributionTileUi(
                    imageUrl = contributionMedia.imageUrl,
                    uri = uri,
                    trackingLabel = tile.label,
                    type = tile.type,
                )
            }
        }
    }

fun ContributionMedia.resolveRedirectUri(): Uri? = runCatching {
    val redirectLink = this.link.trim()
    when (this.linkType) {
        FAMILY, SUB_FAMILY -> "$DEEP_LINK_FAMILY_BASE_PATH$redirectLink".resolveDeeplinkUriForPath()
        SHOP -> "$DEEP_LINK_SHOP_BASE_PATH$redirectLink".resolveDeeplinkUriForPath()
        URL -> Uri.parse(redirectLink)
    }
}.getOrNull()
