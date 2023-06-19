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
    "{${BuildConfig.APP_SCHEME}://${BuildConfig.APP_SCHEME}/boutique/"
private const val DEEP_LINK_FAMILY =
    "{${BuildConfig.APP_SCHEME}://${BuildConfig.APP_SCHEME}/rayons/"

fun ProductCategory.retrieveNavigationMedia(): ContributionTile? =
    this.contributionTiles.filter {
        it.type == NAVIGATION
    }.flatMap { it.medias }.firstOrNull()?.let { contributionMedia ->
        contributionMedia.resolveRedirectUri()?.let { uri ->
            ContributionTile(
                imageUrl = contributionMedia.imageUrl,
                uri = uri
            )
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
