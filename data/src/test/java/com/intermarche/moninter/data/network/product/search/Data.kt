package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.data.network.product.Data as productData

class Data {

    private val productData by lazy { productData() }
    val domain by lazy { Domain(productData) }
    val json by lazy { Json(productData) }

    class Json(productData: productData) {
        val filter = ProductSearchFilterJson(3, 1, "name", 2)
        val response = ProductsSearchResponseJson(
            metadata = ProductsSearchResponseJson.MetadataJson(1, 2, 3, 4),
            products = listOf(productData.json.product),
            filters = listOf(filter),
            contributionTiles = emptyList(),
            isPresentAlcoholProduct = false,
            redirectionShopId = null,
        )
        val queryMkpON = ProductSearchRequestJson(
            "text",
            1,
            2,
            3,
            "PRIXKG",
            "DECROISSANT",
            listOf(filter),
            listOf(
                CatalogType.PDV.name,
                CatalogType.MKP.name,
            ),
        )
        val queryMkpOFF = ProductSearchRequestJson(
            "text",
            1,
            2,
            3,
            "PRIXKG",
            "DECROISSANT",
            listOf(filter),
            listOf(
                CatalogType.PDV.name,
            ),
        )

        val usualProductsResponse = listOf(productData.json.product)
    }

    class Domain(productData: productData) {
        val filter = Query.Filter("3", FilterType.BRAND, "name", 2)
        val productList = ProductList(
            1,
            3,
            4,
            listOf(productData.domain.puProduct),
            listOf(filter),
            itemsByPage = 2,
            containsAlcohol = false,
            redirectionShopId = null,
        )

        val usualProductList = listOf(productData.domain.puProduct)
        val query = Query(
            "text",
            1,
            Query.ShopCategory("12", "13"),
            2,
            3,
            Query.SortCriteria.PRICE_PER_KILO,
            Query.SortOrder.DESCENDING,
            listOf(filter),
        )
    }
}
