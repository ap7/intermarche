package com.intermarche.moninter.domain.endcap

import com.intermarche.moninter.domain.product.Product
import io.reactivex.Single
import timber.log.Timber

class EndCapUseCase(private val repository: EndCapRepository) {
    fun getEndCapProducts(
        storeId: String,
        familyId: Int,
        eans: List<String>,
    ): Single<List<Product>> =
        repository.getEndCapProducts(
            storeId = storeId,
            familyId = familyId,
            eans = eans,
        ).onErrorReturn {
            Timber.e("Error fetching gondola products: ${it.message}")
            emptyList()
        }
}
