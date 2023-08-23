package com.intermarche.moninter.ui.account.faq.detail.answer

import android.content.Context
import androidx.core.content.ContextCompat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.faq.FAQAction
import com.intermarche.moninter.domain.faq.FAQAnswerValues
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class FAQAnswerTextViewModel(
    val faqAnswer: FAQAnswerValues,
    private val onFAQRedirectionClicked: ((FAQAction) -> Unit)? = null,
    override val layout: Int = R.layout.account_faq_answer_text,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    fun getTextColor(context: Context) = if (faqAnswer.action != null) {
        ContextCompat.getColor(
            context,
            R.color.red,
        )
    } else {
        ContextCompat.getColor(context, R.color.default_text_color)
    }

    fun onClick() {
        faqAnswer.action?.let {
            onFAQRedirectionClicked?.invoke(it)
        }
    }
}
