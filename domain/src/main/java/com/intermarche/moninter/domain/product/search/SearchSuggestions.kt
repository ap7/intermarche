package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product


data class SearchSuggestions(val families: List<Family>?,
                             val products: List<Product>?,
                             val propositions: List<String>?)

data class Family(val id: Int,
                  val name: String)