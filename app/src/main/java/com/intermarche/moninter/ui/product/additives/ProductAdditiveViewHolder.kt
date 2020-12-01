package com.intermarche.moninter.ui.product.additives

import android.graphics.Color
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.faq.FAQAction
import com.intermarche.moninter.domain.faq.FAQQuestion
import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.ScoreAdditiveLevel
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.ui.account.faq.detail.answer.FAQAnswerImageViewModel
import com.intermarche.moninter.ui.account.faq.detail.answer.FAQAnswerTextViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProductAdditiveViewHolder(val additive: AdditiveDetail,
                                val additiveLevel: ScoreAdditiveLevel?,
                                val listenerAdditiveClick: ((detail: AdditiveDetail) -> Any?)?,
                                val listenerSeeSources: ((detail: AdditiveDetail) -> Any?)?,
                                var opened: Boolean = false,
                                override val layout: Int = R.layout.product_additive_explanation,
                                override val variable: Int = BR.model) : AutobindedViewModel {

    val title = "${additive.name?.display} (${additive.name?.code})"
    val color = Color.parseColor(additiveLevel?.color)

    val hasSources = additive.sources != null

    var isTileExpanded = ObservableBoolean(opened)
    var arrowRotation = ObservableFloat(if (opened) 180f else 0f)

    fun onClick() {
        refreshViewsStates()
        listenerAdditiveClick?.invoke(additive)
    }

    fun onSeeSources() {
        listenerSeeSources?.invoke(additive)
    }

    fun isDescriptionBlank() = additive.name?.description?.isBlank() ?: true

    fun refreshViewsStates() {
        isTileExpanded.set(!isTileExpanded.get())
        arrowRotation.set(if (isTileExpanded.get()) 180f else 0f)

    }

}
