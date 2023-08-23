package com.intermarche.moninter.domain.endcap

import com.intermarche.moninter.domain.product.Product
import io.reactivex.Single

interface EndCapRepository {
    fun getEndCapProducts(
        storeId: String,
        familyId: Int,
        eans: List<String>,
    ): Single<List<Product>>
}
