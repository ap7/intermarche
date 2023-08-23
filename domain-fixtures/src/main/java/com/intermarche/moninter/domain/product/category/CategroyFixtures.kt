package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.FAMILY
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.SHOP
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType.URL
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.BRAND
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.LIST

val categoryWithSubCategories by lazy {
    ProductCategory(
        id = 0,
        name = "name",
        imageUrl = "imageUrl",
        productCount = 1,
        hasSubCategories = true,
    )
}
val categoryWithoutCategories by lazy {
    ProductCategory(
        id = 10,
        name = "name1",
        imageUrl = "imageUrl1",
        productCount = 11,
        hasSubCategories = false,
    )
}

val navigationTileFixture by lazy {
    ContributionTile(
        type = ContributionTile.Type.NAVIGATION,
        medias = listOf(
            mediaLinkFixture,
            mediaShopFixture,
            mediaFamilyFixture,
        ),
        label = "trackingLabel",
    )
}
val listTileFixture by lazy { navigationTileFixture.copy(type = LIST) }
val brandTileFixture by lazy { navigationTileFixture.copy(type = BRAND) }

const val FAKE_MEDIA_URL = "https://placehold.co/1080x540/orange/white.png"

val mediaLinkFixture by lazy {
    ContributionMedia(
        linkType = URL,
        imageUrl = FAKE_MEDIA_URL,
        link = "https://www.intermarche.com/avantages-fidelite",
    )
}

val mediaShopFixture by lazy {
    ContributionMedia(
        linkType = SHOP,
        imageUrl = FAKE_MEDIA_URL,
        link = "1332",
    )
}
val mediaFamilyFixture by lazy {
    ContributionMedia(
        linkType = FAMILY,
        imageUrl = FAKE_MEDIA_URL,
        link = "9255/9256",
    )
}
