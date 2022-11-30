package com.intermarche.moninter.ui.home.v3.homepromotion

import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

data class HomePromotionSliderState(
    val homeShops: List<HomeShop>,
    val selectedHomeShopId: String?,
    val productList: List<CellProductModel> = emptyList(),
    val loading: Boolean = false,
    val isAddToShoListAllowed: Boolean = false,
    val error: Throwable?,
    val isVisible: Boolean = true
)

fun homePromotionSliderEmptyState(isVisible: Boolean = true) = HomePromotionSliderState(
    homeShops = emptyList(),
    selectedHomeShopId = null,
    error = null,
    isVisible = isVisible
)
