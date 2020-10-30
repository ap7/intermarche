package com.intermarche.moninter.ui.productList

import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.ShopCategory
import com.intermarche.moninter.domain.store.shop.Shop

abstract  class QueryParams(open var page: Int = 1,
                            open  var filters: List<Query.Filter> = emptyList(),
                            open var sort: Sort = Sort.DEFAULT){
    abstract val isValid : Boolean
    abstract fun toQuery(): Query

}

data class QueryParamsProducts(override var page: Int=1,
                               override var filters: List<Query.Filter> = emptyList(),
                               override var sort: Sort = Sort.DEFAULT,
                               var categoryId: Int? = null) : QueryParams(page,filters,sort) {

    override val isValid: Boolean = categoryId != null
    override fun toQuery(): Query {
        return Query(categoryId = categoryId,
                     pageIndex = page,
                     sortCriteria = sort.criteria,
                     sortOrder = sort.order,
                     filters = filters)
    }




}


data class QueryParamsShop(override var page: Int = 1,
                           override var filters: List<Query.Filter> = emptyList(),
                           override var sort: Sort = Sort.DEFAULT,
                           var shop: Shop? = null,
                           var categoryId: String? = null) :QueryParams(page,filters,sort){

    override val isValid: Boolean = shop != null && categoryId != null
    override fun toQuery() : Query {
        return Query(shopCategory = ShopCategory(shop!!.shopId, categoryId!!),
                     pageIndex = page,
                     filters = filters,
                     sortCriteria = sort.criteria,
                     sortOrder = sort.order)
    }


}

data class QueryParamsSearch(override var page: Int = 1,
                             override var filters: List<Query.Filter> = emptyList(),
                             override var sort: Sort = Sort.DEFAULT,
                             val searchText: String = "",
                             var totalPages: Int = 1):QueryParams(page,filters,sort) {

    override val isValid: Boolean = searchText.isNotEmpty() && page <= totalPages

    override fun toQuery(): Query {
        return Query(text = searchText,
                     pageIndex = page,
                     sortCriteria = sort.criteria,
                     sortOrder = sort.order,
                     filters = filters,
                     totalPages = totalPages)
    }
}

data class InValidQueryParams(override val isValid: Boolean=false) :QueryParams() {
    override fun toQuery()= Query()
}