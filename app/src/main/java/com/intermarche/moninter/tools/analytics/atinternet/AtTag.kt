package com.intermarche.moninter.tools.analytics.atinternet

import com.atinternet.tracker.Cart
import com.atinternet.tracker.Order
import com.atinternet.tracker.Product
import com.intermarche.moninter.tools.analytics.TagParam

sealed class AtTag {
    data class AtEventTag(val id: String,
                          val level2: Int,
                          val name: String,
                          val action: AtActionType,
                          val chapter1: String? = null,
                          val chapter2: String? = null,
                          val chapter3: String? = null,
                          val userId: String? = null,
                          val userCategId: Int? = -1,
                          val customVarApps: List<TagParam> = listOf(),
                          val customVarScreens: List<TagParam> = listOf()) : AtTag()

    data class AtTagOrder(val orderId: String,
                          val turnover: Double,
                          val status: Int,
                          val order: Order,
                          val customVarOrder: List<TagParam> = emptyList(),
                          val cart: Cart,
                          val products: List<Product>) : AtTag()

    class AtAggregate(vararg val attributes: AtTag) : AtTag()

}

enum class AtActionType {
    ACTION_VIEW,
    NAVIGATION,
    TOUCH,
    EXIT
}
