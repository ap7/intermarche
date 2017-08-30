package com.intermarche.moninter.data

import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.network.product.ProductApi
import com.intermarche.moninter.network.product.ProductsSearchResponse
import io.reactivex.Single
import java.io.InputStreamReader

interface ProductRepository {
    fun searchProduct(query: Query): Single<List<Product>>
    data class Query(val pos: String, val text: String, val page: Int, val size: Int)
}

class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productApi.search(query.pos, query.text, query.page, query.size)
                .map { response -> response.results.map { it.toProduct() } }
    }

    class MockProductRepository(context: Context) : ProductRepository {

        private val response = context.resources.openRawResource(R.raw.search).use {
            Gson().fromJson(InputStreamReader(it), ProductsSearchResponse::class.java)
        }

        override fun searchProduct(query: Query): Single<List<Product>> {
            return Single.create { emitter ->
                try {
                    emitter.onSuccess(response.results.map { it.toProduct() })
                } catch (e: Exception) {
                    emitter.onError(e)
                }

            }
        }
    }
}