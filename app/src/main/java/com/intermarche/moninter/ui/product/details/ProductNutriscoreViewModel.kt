package com.intermarche.moninter.ui.product.details

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductNutriscore
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.ui.product.details.NutriscoreIdValues.A
import com.intermarche.moninter.ui.product.details.NutriscoreIdValues.B
import com.intermarche.moninter.ui.product.details.NutriscoreIdValues.C
import com.intermarche.moninter.ui.product.details.NutriscoreIdValues.D


class ProductNutriscoreViewModel(val productNutriscore: ProductNutriscore?, nutrition: ProductNutrition?) {
    val hasNutriscore: Boolean
        get() = firstSectionVisibility || secondSectionVisibility
    val firstSectionVisibility = productNutriscore?.id?.isNotEmpty() == true
    val secondSectionVisibility = productNutriscore?.details != null
    val nutriScoreFirstTabImage = productNutriscore?.toNutriScorePictoRes()
    val nutriScoreFirstTabDescription = productNutriscore?.label
    val nutriScoreSecondTabValuesDescription = productNutriscore?.details?.label
    val nutriScoreSecondTabUnitRefText = productNutriscore?.details?.referenceUnit
    val nutriScoreSecondTabKcalValue = nutrition?.sections?.firstOrNull()?.groups?.firstOrNull()?.lastOrNull()?.value

    fun getNutriScoreSecondTabPercentage(context: Context): String = context.getString(R.string.percent, getPercentage(context, productNutriscore))
}

fun getPercentage(context: Context, productNutriscore: ProductNutriscore?): String {
    val percentage = productNutriscore?.details?.percentage
    return percentage?.let {
        if (it < 1) {
            context.getString(R.string.product_details_nutriscore_less_than_one)
        } else percentage.toString()
    } ?: ""
}


private fun ProductNutriscore.toNutriScorePictoRes(): Int = when (this.id) {
    A.toString() -> R.drawable.ic_nutri_score_a
    B.toString() -> R.drawable.ic_nutri_score_b
    C.toString() -> R.drawable.ic_nutri_score_c
    D.toString() -> R.drawable.ic_nutri_score_d
    else -> R.drawable.ic_nutri_score_e
}

private enum class NutriscoreIdValues {
    A, B, C, D, E
}