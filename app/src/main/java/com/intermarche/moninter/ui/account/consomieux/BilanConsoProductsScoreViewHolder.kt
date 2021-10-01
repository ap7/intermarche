package com.intermarche.moninter.ui.account.consomieux

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getQuantityStringI18N
import com.intermarche.moninter.domain.product.AVOIDABLE_KEY
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

const val AVOIDABLE_CUSTOM_COLOR = "#a30000"

class BilanConsoProductsScoreViewHolder(val quantity: Int,
                                        val scoreLevel: ScoreLevel,
                                        val selected: Boolean,
                                        private val onClick: ((ScoreLevel) -> Unit)? = null,
                                        override val layout: Int = R.layout.bilan_conso_score_recap_item,
                                        override val variable: Int = BR.model) : AutobindedViewModel {

    val productScoreInnit = ProductScoreInnit(scoreLevel.min?.toFloat() ?: 0f, scoreLevel.key
            ?: "", scoreLevel).apply {
        scoreLevel?.let {
           if (it.key == AVOIDABLE_KEY) {
               it.color = AVOIDABLE_CUSTOM_COLOR
           }
        }
    }

    fun getQuantityProducts() = getQuantityStringI18N(
            R.plurals.product_list_header_results_nbr, quantity, quantity
    )

    val avoidablePictoVisibility = ObservableBoolean(scoreLevel.key == AVOIDABLE_KEY)

    fun onClick() {
        onClick?.invoke(scoreLevel)

    }

}
