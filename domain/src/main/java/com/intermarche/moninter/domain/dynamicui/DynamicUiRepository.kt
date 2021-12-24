package com.intermarche.moninter.domain.dynamicui

import io.reactivex.Single

interface DynamicUiRepository {
    fun getCategoryDynamicUi(
        categoryId: String,
        dynamicUiType: DYNAMIC_UI_TYPE
    ): Single<DynamicUiItem>
}

enum class DYNAMIC_UI_TYPE {
    HOME, RAYON
}

const val DYNAMIC_UI_PROMO_ID = "PROMO"
const val DYNAMIC_UI_GAS_PRICES_ID = "GAS_PRICES"
