package com.intermarche.moninter.data.network.product.category

import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.product.category.toDomain
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson.FAMILY
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson.SHOP
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaTypeJson.DESKTOP
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.TypeJson
import com.intermarche.moninter.domain.product.category.ContributionTile.ContributionMedia.MediaLinkType
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.BRAND
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.LIST
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.NAVIGATION
import org.junit.Test

class MappingContributionTileTest {

    private val dataFixture = Data()
    private val contributionMediaJsonFixture by lazy {
        dataFixture.json.contributionMediaJsonFixture
    }
    private val contributionTileJsonFixture by lazy { dataFixture.json.contributionTileJsonFixture }

    @Test
    fun shouldFilterDesktopMediaOnDomainMapping() {
        // GIVEN
        val desktopMedia = contributionMediaJsonFixture.copy(type = DESKTOP)
        val contributionTileJsonFixture = contributionTileJsonFixture.copy(
            medias = listOf(desktopMedia),
        )
        val contributionTiles = listOf(contributionTileJsonFixture)
        // WHEN
        val domainTiles = contributionTiles.toDomain()
        // THEN
        Truth.assertThat(domainTiles).isEmpty()
    }

    @Test
    fun shouldFilterMalformedMediaOnDomainMapping() {
        // GIVEN
        val malformedMediaLink = contributionMediaJsonFixture.copy(link = "")
        val malformedMediaLinkType = contributionMediaJsonFixture.copy(linkType = null)
        val malformedMediaType = contributionMediaJsonFixture.copy(type = null)
        val malformedMediaImage = contributionMediaJsonFixture.copy(imageUrl = null)

        val contributionTileJsonFixture = contributionTileJsonFixture.copy(
            medias = listOf(
                malformedMediaLink,
                malformedMediaLinkType,
                malformedMediaType,
                malformedMediaImage,
            ),
        )
        val contributionTiles = listOf(contributionTileJsonFixture)
        // WHEN
        val domainTiles = contributionTiles.toDomain()
        // THEN
        Truth.assertThat(domainTiles).isEmpty()
    }

    @Test
    fun shouldFilterUnsupportedContributionTypeOnDomainMapping() {
        // GIVEN
        val contributionTileJsonFixture = contributionTileJsonFixture.copy(
            type = null,
            medias = listOf(contributionMediaJsonFixture),
        )
        val contributionTiles = listOf(contributionTileJsonFixture)
        // WHEN
        val domainTiles = contributionTiles.toDomain()
        // THEN
        Truth.assertThat(domainTiles).isEmpty()
    }

    @Test
    fun shouldFilterEmptyMediaOnDomainMapping() {
        // GIVEN
        val contributionTileJsonFixture = contributionTileJsonFixture.copy(
            medias = emptyList(),
        )
        val contributionTileMalformedJsonFixture = contributionTileJsonFixture.copy(
            medias = null,
        )
        val contributionTiles =
            listOf(contributionTileJsonFixture, contributionTileMalformedJsonFixture)
        // WHEN
        val domainTiles = contributionTiles.toDomain()
        // THEN
        Truth.assertThat(domainTiles).isEmpty()
    }

    @Test
    fun shouldReturnEmptyWhenNullContributionOnDomainMapping() {
        // GIVEN
        val contributionTiles = null
        // WHEN
        val domainTiles = contributionTiles.toDomain()
        // THEN
        Truth.assertThat(domainTiles).isEmpty()
    }

    @Test
    fun shouldReturnContributionTilesMediaOnDomainMapping() {
        val familyTypeMedia =
            contributionMediaJsonFixture.copy(linkType = FAMILY, link = "1234/1223")
        val shopTypeMedia =
            contributionMediaJsonFixture.copy(linkType = SHOP, link = "1234")

        val contributionTileJsonFixture = contributionTileJsonFixture.copy(
            medias = listOf(contributionMediaJsonFixture, familyTypeMedia, shopTypeMedia),
        )
        val contributionTiles = listOf(contributionTileJsonFixture)
        // WHEN
        val domainTiles = contributionTiles.toDomain()
        // THEN
        Truth.assertThat(domainTiles).isNotEmpty()
        val medias = domainTiles.first().medias
        Truth.assertThat(medias).isNotEmpty()
        Truth.assertThat(medias.find { it.linkType == MediaLinkType.FAMILY }).isNotNull()
        Truth.assertThat(medias.find { it.linkType == MediaLinkType.SHOP }).isNotNull()
        Truth.assertThat(medias.find { it.linkType == MediaLinkType.URL }).isNotNull()
    }

    @Test
    fun shouldReturnContributionTilesOnDomainMapping() {
        val contributionTileListFixture = contributionTileJsonFixture.copy(
            type = TypeJson.LIST,
            medias = listOf(contributionMediaJsonFixture),
        )
        val contributionTileNavigationFixture =
            contributionTileListFixture.copy(type = TypeJson.NAVIGATION)
        val contributionTileBrandFixture =
            contributionTileListFixture.copy(type = TypeJson.BRAND)

        val contributionTiles = listOf(
            contributionTileListFixture,
            contributionTileNavigationFixture,
            contributionTileBrandFixture,
        )
        // WHEN
        val domainTiles = contributionTiles.toDomain()
        // THEN
        Truth.assertThat(domainTiles).isNotEmpty()
        Truth.assertThat(domainTiles.find { it.type == NAVIGATION }).isNotNull()
        Truth.assertThat(domainTiles.find { it.type == BRAND }).isNotNull()
        Truth.assertThat(domainTiles.find { it.type == LIST }).isNotNull()
    }
}
