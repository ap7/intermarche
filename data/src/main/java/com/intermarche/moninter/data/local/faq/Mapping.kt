package com.intermarche.moninter.data.local.faq

import com.intermarche.moninter.data.network.faq.*
import com.intermarche.moninter.domain.faq.*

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
