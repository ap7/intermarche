package com.intermarche.moninter.domain.product.search

data class FilterGroup(val type: Query.Filter.Type,
                       val filters: List<Query.Filter>)