package com.intermarche.moninter.domain.smartconso

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SmartConsoPreferencesQuestionnaireFilters(
    var orientation: SmartConsoPreferencesFilterOrientation = SmartConsoPreferencesFilterOrientation.HORIZONTAL,
    var themesSelected: ArrayList<Int> = arrayListOf(),
    var filteredQuestionsType: SmartConsoPreferencesFilterQuestionsType = SmartConsoPreferencesFilterQuestionsType.ALL
) : Parcelable

@Parcelize
enum class SmartConsoPreferencesFilterOrientation : Parcelable {
    HORIZONTAL,
    VERTICAL
}

@Parcelize
enum class SmartConsoPreferencesFilterQuestionsType : Parcelable {
    ALL,
    ANSWERED,
    UNANSWERED
}
