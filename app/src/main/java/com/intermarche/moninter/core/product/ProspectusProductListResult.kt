package com.intermarche.moninter.core.product

import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts

data class ProspectusProductListResult(override val availableFilters: List<Query.Filter>,
                                       val prospectusProducts:List<ProspectusProduct>,
                                       override val totalProductCount: Int): ProductListResultBase(availableFilters = availableFilters,totalProductCount = totalProductCount)

fun ProspectusProducts.toResult():ProspectusProductListResult {
    val filterList = mutableListOf<Query.Filter>()
    this.filters.brands.mapIndexed { index, name ->
        filterList.add(Query.Filter(id = "brand-${name}",type = Query.Filter.Type.BRAND,name = name,productCount = null,Query.FilterState.ENABLED))
    }
    this.filters.universes.mapIndexed{index, prospectusUniverse ->
        filterList.add(Query.Filter(id = "${prospectusUniverse.id}", Query.Filter.Type.UNIVERSE, name = prospectusUniverse.name, productCount = null, Query.FilterState.ENABLED))
    }
    return ProspectusProductListResult(prospectusProducts = products,availableFilters = filterList,totalProductCount = products.size)
}
