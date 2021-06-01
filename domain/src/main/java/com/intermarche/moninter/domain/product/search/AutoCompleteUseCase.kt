package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single

class AutoCompleteUseCase(private val productSearchRepository: ProductSearchRepository) {
    fun execute(storeId: String, keyWord: String): Single<List<String>> {
        return productSearchRepository.autocompleteV3(storeId, keyWord)
            .map {
                it.propositions ?: emptyList()
            }
            .subscribeOn(ItmSchedulers.io())
    }
}
