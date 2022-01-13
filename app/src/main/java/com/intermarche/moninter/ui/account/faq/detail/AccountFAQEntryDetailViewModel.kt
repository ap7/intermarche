package com.intermarche.moninter.ui.account.faq.detail

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.faq.FAQAction
import com.intermarche.moninter.domain.faq.FAQAnswerValues
import com.intermarche.moninter.domain.faq.FAQQuestion
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.faq.detail.answer.FAQAnswerFeedbackViewModel
import com.intermarche.moninter.ui.account.faq.detail.answer.FAQAnswerImageViewModel
import com.intermarche.moninter.ui.account.faq.detail.answer.FAQAnswerTextViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class AccountFAQEntryDetailViewModel(
    val faqQuestion: FAQQuestion,
    private val onFAQRedirectionClicked: ((FAQAction) -> Unit)? = null,
    private val onFaqExpanded: ((String) -> Unit)? = null,
    override val layout: Int = R.layout.faq_tile_answer,
    override val variable: Int = BR.model
) : AutobindedViewModel {

    val labelQuestion = faqQuestion.label

    val answers = arrayListOf<AutobindedViewModel>().apply {
        addAll(
            faqQuestion.values.map {
                when (it.type) {
                    "image" -> {
                        FAQAnswerImageViewModel(it, onFAQRedirectionClicked)
                    }
                    else -> {
                        FAQAnswerTextViewModel(it, onFAQRedirectionClicked)
                    }
                }
            })
        if (FeatureFlippingConfig.isNpsFaqEnabled()) {
            add(FAQAnswerFeedbackViewModel(onFAQRedirectionClicked))
        }
    }.toList()

    var isTileExpanded = ObservableBoolean(false)
    var arrowRotation = ObservableFloat(0f)

    fun onClick() {
        refreshViewsStates()
        if (isTileExpanded.get()) onFaqExpanded?.invoke(faqQuestion.label)
    }

    fun refreshViewsStates() {
        isTileExpanded.set(!isTileExpanded.get())
        arrowRotation.set(if (isTileExpanded.get()) 180f else 0f)
    }
}
