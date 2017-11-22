package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.network.NotModifiedException
import io.reactivex.Single
import java.net.HttpURLConnection.HTTP_NOT_MODIFIED

class NetworkProductCategoryRepository(private val productCategoryApi: ProductCategoryApi) {

    fun getCategories(lastHash: String?, storeId: String): Single<Pair<String, List<ProductCategoryJson>>> {
        return productCategoryApi
                .categories(lastHash, storeId)
                .map { response ->
                    when {
                        response.isSuccessful -> Pair(response.headers()["etag"]!!, response.body()!!.categories)
                        response.code() == HTTP_NOT_MODIFIED -> throw NotModifiedException()
                        else -> throw Exception()
                    }
                }
    }
}

