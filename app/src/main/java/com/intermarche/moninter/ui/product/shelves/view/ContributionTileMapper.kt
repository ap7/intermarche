package com.intermarche.moninter.ui.product.shelves.view

import android.net.Uri
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.FAMILY
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.SHOP
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.URL
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.NAVIGATION
import com.intermarche.moninter.domain.product.category.ProductCategory

private const val DEEP_LINK_SHOP =
    "${BuildConfig.APP_SCHEME}://${BuildConfig.APP_HOST}/boutique/"
private const val DEEP_LINK_FAMILY =
    "${BuildConfig.APP_SCHEME}://${BuildConfig.APP_HOST}/rayons/"

fun ProductCategory.retrieveNavigationMedia(): ContributionTileUi? =
    this.contributionTiles.filter {
        it.type == NAVIGATION
    }.firstNotNullOfOrNull { tile ->
        tile.medias.firstOrNull()?.let { contributionMedia ->
            contributionMedia.resolveRedirectUri()?.let { uri ->
                ContributionTileUi(
                    imageUrl = contributionMedia.imageUrl,
                    uri = uri,
                    trackingLabel = tile.label
                )
            }
        }
    }

fun ContributionMedia.resolveRedirectUri(): Uri? = runCatching {
    val redirectLink = this.link.trim()
    when (this.linkType) {
        FAMILY -> Uri.parse("$DEEP_LINK_FAMILY$redirectLink")
        SHOP -> Uri.parse("$DEEP_LINK_SHOP$redirectLink")
        URL -> Uri.parse(redirectLink)
    }
}.getOrNull()
