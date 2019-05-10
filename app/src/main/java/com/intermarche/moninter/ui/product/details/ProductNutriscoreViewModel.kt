package com.intermarche.moninter.ui.product.details

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductNutriscore
import com.intermarche.moninter.domain.product.details.ProductNutrition

class ProductNutriscoreViewModel(val productNutriscore: ProductNutriscore?, nutrition: ProductNutrition?) {
    val hasNutriscore = productNutriscore != null
    val nutriScoreFirstTabImageUrl = productNutriscore?.pictoUrl
    val nutriScoreFirstTabDescription = productNutriscore?.label
    val nutriScoreSecondTabValuesDescription = productNutriscore?.details?.label
    val nutriScoreSecondTabUnitRefText = productNutriscore?.details?.referenceUnit
    val nutriScoreSecondTabKcalValue = nutrition?.sections?.first()?.groups?.first()?.last()?.value

    fun getNutriScoreSecondTabPercentage(context: Context): String = context.getString(R.string.percent, productNutriscore?.details?.percentage.toString())
}