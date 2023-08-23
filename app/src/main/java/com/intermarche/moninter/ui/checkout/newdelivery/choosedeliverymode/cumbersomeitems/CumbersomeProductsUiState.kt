package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.cumbersomeitems

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class CumbersomeProductsUiState(
    val items: List<ShoppingCart.Item> = emptyList(),
    val showDialog: Boolean = false,
    val title: LabelHolder? = null,
    val message: LabelHolder? = null,
    val ctaLabel: LabelHolder? = null,
)
