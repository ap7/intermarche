package com.intermarche.moninter.data.local.faq

import com.intermarche.moninter.data.network.faq.FAQActionJson
import com.intermarche.moninter.data.network.faq.FAQAnswerJson
import com.intermarche.moninter.data.network.faq.FAQAnswerValuesJson
import com.intermarche.moninter.data.network.faq.FAQEntryJson
import com.intermarche.moninter.data.network.faq.FAQResponseJson
import com.intermarche.moninter.domain.faq.FAQAction
import com.intermarche.moninter.domain.faq.FAQAnswerValues
import com.intermarche.moninter.domain.faq.FAQEntry
import com.intermarche.moninter.domain.faq.FAQQuestion
import com.intermarche.moninter.domain.faq.FAQResponse

internal fun FAQResponseJson.toFaq(): FAQResponse {
    return FAQResponse(faq.map { it.toFAQEntry() })
}

internal fun FAQEntryJson.toFAQEntry(): FAQEntry {
    return FAQEntry(label, picto, key, answers.map { it.toFAQAnswer() })
}

internal fun FAQAnswerJson.toFAQAnswer(): FAQQuestion {
    return FAQQuestion(type, label, values.map { it.toFAQAnswerValue() })
}

internal fun FAQAnswerValuesJson.toFAQAnswerValue(): FAQAnswerValues {
    return FAQAnswerValues(type, value, accessibility, action?.toFAQAction())
}

internal fun FAQActionJson.toFAQAction(): FAQAction {
    return FAQAction(type, value)
}
