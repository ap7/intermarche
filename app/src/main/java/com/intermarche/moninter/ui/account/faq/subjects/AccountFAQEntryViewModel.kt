package com.intermarche.moninter.ui.account.faq.subjects

import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.faq.FAQEntry
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class AccountFAQEntryViewModel(private val faqEntry: FAQEntry,
                               private val onFAQClicked: ((FAQEntry) -> Unit)? = null,
                               override val layout: Int = R.layout.faq_tile,
                               override val variable: Int = BR.model) : AutobindedViewModel {

    val label = faqEntry.label
    var picto = BuildConfig.CDN_URL + faqEntry.picto

    fun onFAQClicked() {
        onFAQClicked?.invoke(faqEntry)
    }

}
