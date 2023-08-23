package com.intermarche.moninter.data.local.product.category

import com.intermarche.moninter.data.network.product.category.ProductCategoryJson
import com.intermarche.moninter.domain.product.category.ProductCategory

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }
    val db by lazy { Db() }

    class Json {
        val category2 = ProductCategoryJson(2, "name2", "url2", 2, listOf())
        val category1 = ProductCategoryJson(1, "name1", "url1", 0, listOf(category2))
        val category3 = ProductCategoryJson(3, "name", "url3", null, null)
        val category4 = ProductCategoryJson(4, "name4", "url4", 3, listOf(category1))
        val category5 =
            ProductCategoryJson(5, "name5", "url5", 5, emptyList(), shopId = "1234")
    }

    class Domain {
        val category1 =
            ProductCategory(1, "name1", "url1", 0, true, isPresentAlcoholProduct = false)
        val category2 =
            ProductCategory(2, "name2", "url2", 2, false, isPresentAlcoholProduct = false)
        val category4 =
            ProductCategory(4, "name4", "url4", 3, true, isPresentAlcoholProduct = false)
        val category5 =
            ProductCategory(
                5,
                "name5",
                "url5",
                5,
                false,
                isPresentAlcoholProduct = false,
                shopId = "1234",
            )
    }

    class Db {
        val category1 = ProductCategoryEntity(
            1,
            "name1",
            "url1",
            0,
            true,
            null,
            0,
            imageHomeUrl = null,
            isPresentAlcoholProduct = false,
            imageSquareUrl = null,
        )
        val category2 = ProductCategoryEntity(
            2,
            "name2",
            "url2",
            2,
            false,
            1,
            1,
            imageHomeUrl = null,
            isPresentAlcoholProduct = false,
            imageSquareUrl = null,
        )
        val category3 = ProductCategoryEntity(
            3,
            "name",
            "url3",
            0,
            false,
            null,
            0,
            imageHomeUrl = null,
            isPresentAlcoholProduct = false,
            imageSquareUrl = null,
        )
        val category5 = ProductCategoryEntity(
            5,
            "name5",
            "url5",
            5,
            false,
            null,
            0,
            imageHomeUrl = null,
            isPresentAlcoholProduct = false,
            imageSquareUrl = null,
            shopId = "1234",
        )
    }
}
