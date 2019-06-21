package com.intermarche.moninter.ui.product.details

import androidx.annotation.ColorRes
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.ProductNutritionSection
import com.intermarche.moninter.domain.product.details.ProductNutritionSectionValue
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProductNutritionFactsViewModel(productNutrition: ProductNutrition) {

    companion object {
        const val NUTRITION_ENERGY_Label = "Energie"
    }

    var currentLine = 0
    val sections: List<AutobindedViewModel> = productNutrition.run {
        val data = ArrayList<AutobindedViewModel>()
        this.sections?.map {
            currentLine = 0
            data.add(NutritionGroup(it.label, generateNutritionList(it)))
        }
        data
    }

    private fun generateNutritionList(it: ProductNutritionSection): List<AutobindedViewModel> {
        val data = ArrayList<AutobindedViewModel>()
        val energyGroup = it.groups?.filter { listElement -> listElement.firstOrNull()?.label == NUTRITION_ENERGY_Label }
        if (energyGroup?.isNotEmpty() == true) {
            val energyKJ = energyGroup.first().first()
            val energyKCal = energyGroup.first().last()
            currentLine++
            data.add(NutritionFact(backgroundColor = currentLine.toColor(),
                                   title = energyKJ.label,
                                   value = "${energyKJ.value} (${energyKCal.value})"))
        }
        it.groups?.filterNot {
            it.firstOrNull()?.label == NUTRITION_ENERGY_Label
        }?.map {
            currentLine++
            addLine(it, data)
        }

        return data
    }

    private fun addLine(list: List<ProductNutritionSectionValue>, data: ArrayList<AutobindedViewModel>) {
        list.map { item ->
            data.add(NutritionFact(backgroundColor = currentLine.toColor(),
                                   title = item.label,
                                   value = item.value))
        }
    }

    private fun Int.toColor(): Int = if (this % 2 == 0) R.color.transparent else R.color.off_white

}


class NutritionFact(@ColorRes val backgroundColor: Int,
                    val title: String,
                    val value: CharSequence,
                    override val layout: Int = R.layout.product_detail_nutrition_fact_line,
                    override val variable: Int = BR.model
) : AutobindedViewModel

class NutritionGroup(val title: String,
                     val list: List<AutobindedViewModel>,
                     override val layout: Int = R.layout.product_details_nutrition,
                     override val variable: Int = BR.model) : AutobindedViewModel