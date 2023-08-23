package com.intermarche.moninter.domain.product.search

import androidx.annotation.Keep
import com.intermarche.moninter.domain.product.Product

@Keep
data class SearchSuggestions(
    val families: List<Family>?,
    val products: List<Product>?,
    val propositions: List<String>?,
)

@Keep
data class Family(
    val id: Int,
    val name: String,
)
