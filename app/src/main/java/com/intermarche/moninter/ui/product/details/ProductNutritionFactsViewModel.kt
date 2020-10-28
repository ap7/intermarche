package com.intermarche.moninter.ui.product.details

import android.annotation.SuppressLint
import android.graphics.Color
import androidx.annotation.ColorRes
import androidx.annotation.LayoutRes
import androidx.databinding.ObservableArrayList
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.ScoreNutritionLevel
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.ProductNutritionSection
import com.intermarche.moninter.domain.product.details.ProductNutritionSectionValue
import com.intermarche.moninter.feature_flipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.isNullOrEmpty

class ProductNutritionFactsViewModel(private val productNutrition: ProductNutrition, private val scoreLevelsRepository: ScoreLevelsRepository, var innit: Boolean = false, private val onInnitNutritionExplanationClicked: (() -> Unit)?) {

    companion object {
        const val NUTRITION_ENERGY_Label = "Energie"
    }

    var currentLine = 0
    var sections: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()

    init {
        buildSections()
    }

    @SuppressLint("CheckResult")
    private fun buildSections() {
        if (sections.isNotEmpty()) {
            sections.clear()
            currentLine = 0
        }
        if (innit) {
            scoreLevelsRepository.getScoreNutritionInitLevel()
                    .subscribe({ levels ->
                                   if (!levels.isNullOrEmpty()) {
                                       sections.add(InnitNutritionExplanationViewModel(onInnitNutritionExplanationClicked = onInnitNutritionExplanationClicked))
                                       sections.addAll(productNutrition.sections?.map {
                                           NutritionGroup(it.label, generateNutritionList(it, levels))
                                       } ?: emptyList())
                                   }
                               }, {

                               })
        } else {
            sections.addAll(productNutrition.sections?.map {
                NutritionGroup(it.label, generateNutritionList(it, null))
            } ?: emptyList())
        }


    }


    fun showInnitMode(show: Boolean) {
        innit = show
        buildSections()
    }

    private fun generateNutritionList(it: ProductNutritionSection, scoreNutritionLevels: List<ScoreNutritionLevel>?): List<AutobindedViewModel> {
        val data = ArrayList<AutobindedViewModel>()
        val energyGroup = it.groups?.filter { listElement -> listElement.firstOrNull()?.label == NUTRITION_ENERGY_Label }
        if (energyGroup?.isNotEmpty() == true) {
            val energyKJ = energyGroup.first().first()
            val energyKCal = energyGroup.first().last()
            currentLine++
            data.add(NutritionFact(backgroundColor = currentLine.toColor(),
                                   title = energyKJ.label,
                                   colorInit = energyKJ.getColorInit(scoreNutritionLevels)
                                           ?: energyKCal.getColorInit(scoreNutritionLevels),
                                   value = "${energyKJ.value}\n(${energyKCal.value})",
                                   layout = getLayoutLine())
            )
        }
        it.groups?.filterNot {
            it.firstOrNull()?.label == NUTRITION_ENERGY_Label
        }?.map {
            currentLine++
            addLine(it, data, scoreNutritionLevels)
        }

        return data
    }

    private fun addLine(list: List<ProductNutritionSectionValue>, data: ArrayList<AutobindedViewModel>, scoreNutritionLevels: List<ScoreNutritionLevel>?) {
        list.map { item ->
            data.add(NutritionFact(backgroundColor = currentLine.toColor(),
                                   title = item.label,
                                   colorInit = item.getColorInit(scoreNutritionLevels),
                                   value = item.value,
                                   layout = getLayoutLine()))
        }
    }

    @LayoutRes
    private fun getLayoutLine():Int{
        return if (!FeatureFlippingConfig.isScoreInnitEnabled()) R.layout.product_detail_nutrition_fact_line_legacy else if (innit)R.layout.product_detail_nutrition_fact_innit_line else R.layout.product_detail_nutrition_fact_line
    }
    private fun ProductNutritionSectionValue.getColorInit(scoreNutritionLevels: List<ScoreNutritionLevel>?): Int? {
        return scoreNutritionLevels?.filter { it.key != null }?.find {
            it.key == this.InnitRating?.key
        }?.color?.run { Color.parseColor(this) }
    }

    private fun Int.toColor(): Int = if (this % 2 == 0) R.color.transparent else R.color.off_white

}


class NutritionFact(@ColorRes val backgroundColor: Int,
                    val title: String,
                    val value: CharSequence,
                    val colorInit: Int? = null,
                    override val layout: Int,
                    override val variable: Int = BR.model
) : AutobindedViewModel



class NutritionGroup(val title: String,
                     val list: List<AutobindedViewModel>,
                     override val layout: Int = if (!FeatureFlippingConfig.isScoreInnitEnabled()) R.layout.product_details_nutrition_legacy else R.layout.product_details_nutrition,
                     override val variable: Int = BR.model) : AutobindedViewModel

class InnitNutritionExplanationViewModel(override val layout: Int = R.layout.innit_nutrition_explanation_view,
                                         override val variable: Int = BR.model,
                                         private val onInnitNutritionExplanationClicked: (() -> Unit)?) : AutobindedViewModel {
    fun onClick() {
        onInnitNutritionExplanationClicked?.invoke()
    }
}