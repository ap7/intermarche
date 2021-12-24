package com.intermarche.moninter.domain.score

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SmartConsoPreferencesAnsweredValue(
    val questionId: Int,
    var text: String? = null,
    var answersChosen: List<Int>? = null
) : Parcelable

fun SmartConsoPreferencesQuestion.toAnsweredValues(): SmartConsoPreferencesAnsweredValue {
    return SmartConsoPreferencesAnsweredValue(
        questionId,
        answeredValue,
        answers?.filter { it.selected }?.map { it.answerId }
    )
}
