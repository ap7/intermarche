package com.intermarche.moninter.ui.account.faq.detail.answer

import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.faq.FAQAction
import com.intermarche.moninter.domain.faq.FAQAnswerValues
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class FAQAnswerImageViewModel(private val faqAnswer: FAQAnswerValues,
                              private val onFAQRedirectionClicked: ((FAQAction) -> Unit)? = null,
                              override val layout: Int = R.layout.account_faq_answer_image,
                              override val variable: Int = BR.model) : AutobindedViewModel {

    fun onClick() {
        faqAnswer.action?.let {
            onFAQRedirectionClicked?.invoke(it)
        }
    }

    fun getImageUrl() = BuildConfig.CDN_URL + faqAnswer.value

}
