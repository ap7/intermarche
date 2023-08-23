package com.intermarche.moninter.ui.account.faq.detail.answer

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.faq.FAQAction
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

val FAQ_FEEDBACK = FAQAction("usabilla", "61dc01582a9f2e32cb1cfa13")

class FAQAnswerFeedbackViewModel(
    private val onFAQRedirectionClicked: ((FAQAction) -> Unit)? = null,
    override val layout: Int = R.layout.account_faq_answer_feedback,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    fun onClick() {
        onFAQRedirectionClicked?.invoke(FAQ_FEEDBACK)
    }
}
