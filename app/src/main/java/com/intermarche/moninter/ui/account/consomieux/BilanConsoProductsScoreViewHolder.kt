package com.intermarche.moninter.ui.account.consomieux

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class BilanConsoProductsScoreViewHolder(val quantity: Int,
                                        val scoreLevel: ScoreLevel,
                                        val selected: Boolean,
                                        private val onClick: ((ScoreLevel) -> Unit)? = null,
                                        override val layout: Int = R.layout.bilan_conso_score_recap_item,
                                        override val variable: Int = BR.model) : AutobindedViewModel {


    val productScoreInnit = ProductScoreInnit(scoreLevel.min?.toFloat() ?: 0f, scoreLevel.key
            ?: "", scoreLevel).apply {
        scoreLevel?.let {
           if (it.key == "avoid") {
               it.color = "#a30000"
           }
        }
    }

    val productQuantity = "$quantity produits"


    fun onClick() {
        onClick?.invoke(scoreLevel)

    }

}
