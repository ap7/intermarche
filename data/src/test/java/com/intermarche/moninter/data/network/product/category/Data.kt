package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaLinkTypeJson.URL
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.ContributionMediaJson.MediaTypeJson.MOBILE
import com.intermarche.moninter.data.network.product.category.ContributionTileJson.TypeJson.LIST
import com.intermarche.moninter.domain.product.category.ProductCategory

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val response1 by lazy { ProductCategoryResponseJson(listOf(category1, category2)) }
        val category1 by lazy {
            ProductCategoryJson(
                categoryId = 1,
                name = "name1",
                imageUrl = "imageUrl1",
                productCount = 0,
                categories = listOf(category2),
            )
        }
        val category2 by lazy {
            ProductCategoryJson(
                categoryId = 2,
                name = "name2",
                imageUrl = "imageUrl2",
                productCount = 4,
                categories = null,
            )
        }
        val category3 by lazy {
            ProductCategoryJson(
                categoryId = 3,
                name = "name2",
                imageUrl = "imageUrl2",
                productCount = null,
                categories = listOf(),
            )
        }
        val category4 by lazy {
            ProductCategoryJson(
                categoryId = 4,
                name = "name2",
                imageUrl = "imageUrl2",
                productCount = 3,
                categories = listOf(),
            )
        }
        val contributionMediaJsonFixture = ContributionMediaJson(
            link = "linkUrl",
            type = MOBILE,
            imageUrl = "imageUrl1",
            linkType = URL,
        )
        val contributionTileJsonFixture = ContributionTileJson(
            id = "id",
            label = "label",
            type = LIST,
            medias = listOf(contributionMediaJsonFixture),
        )
    }

    class Domain {
        val category1 by lazy { ProductCategory(1, "name1", "imageUrl1", 0, true) }
        val category2 by lazy { ProductCategory(2, "name2", "imageUrl2", 4, false) }
        val category3 by lazy { ProductCategory(3, "name2", "imageUrl2", 0, false) }
        val category4 by lazy { ProductCategory(4, "name2", "imageUrl2", 3, false) }
    }
}
