package com.intermarche.moninter.ui.product.details

import android.support.annotation.ColorRes
import android.support.annotation.StringRes
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.NutritionFacts
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProductNutritionFactsViewModel(nutritionFacts: NutritionFacts) {
    val facts: List<AutobindedViewModel> = nutritionFacts.run {
        val data = ArrayList<AutobindedViewModel>()
        var currentLine = 0

        if (energyKJ != null && energyKCal != null) {
            data.add(NutritionFact(backgroundColor = currentLine++.toColor(),
                                   title = R.string.product_nutrition_energy,
                                   value = "$energyKJ KJ ($energyKCal kCal)"))
        }
        fat?.let {
            data.add(NutritionFact(backgroundColor = currentLine++.toColor(),
                                   title = R.string.product_nutrition_fat,
                                   value = it))
        }
        carbohydrates?.let {
            val color = currentLine++.toColor()
            data.add(NutritionFact(backgroundColor = color,
                                   title = R.string.product_nutrition_carbohydrates,
                                   value = it))
            sugar?.let {
                data.add(NutritionFact(backgroundColor = color,
                                       title = R.string.product_nutrition_carbohydrates_sugar,
                                       value = it))

            }
            starch?.let {
                data.add(NutritionFact(backgroundColor = color,
                                       title = R.string.product_nutrition_carbohydrates_starch,
                                       value = it))
            }
            polyols?.let {
                data.add(NutritionFact(backgroundColor = color,
                                       title = R.string.product_nutrition_carbohydrates_polyols,
                                       value = it))
            }

        }

        fibers?.let {
            data.add(NutritionFact(backgroundColor = currentLine++.toColor(),
                                   title = R.string.product_nutrition_fibers,
                                   value = it))

        }

        protein?.let {
            data.add(NutritionFact(backgroundColor = currentLine++.toColor(),
                                   title = R.string.product_nutrition_proteins,
                                   value = it))

        }

        salt?.let {
            data.add(NutritionFact(backgroundColor = currentLine++.toColor(),
                                   title = R.string.product_nutrition_salt,
                                   value = it))

        }

        data
    }

    private fun Int.toColor(): Int = if (this % 2 == 0) R.color.transparent else R.color.off_white

}


class NutritionFact(@ColorRes val backgroundColor: Int,
                    @StringRes val title: Int,
                    val value: CharSequence,
                    override val layout: Int = R.layout.product_detail_nutrition_fact_line,
                    override val variable: Int = BR.model
) : AutobindedViewModel