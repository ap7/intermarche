package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.domain.product.category.ProductCategory

data class UiUniverse(val id: Int,
                      val name: String)

fun ProductCategory.toUiUniverse() = UiUniverse(id, name)