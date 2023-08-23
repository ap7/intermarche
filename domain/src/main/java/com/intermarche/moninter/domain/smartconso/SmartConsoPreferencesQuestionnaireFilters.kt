package com.intermarche.moninter.domain.smartconso

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class SmartConsoPreferencesQuestionnaireFilters(
    var orientation: SmartConsoPreferencesFilterOrientation = SmartConsoPreferencesFilterOrientation.HORIZONTAL,
    var themesSelected: ArrayList<Int> = arrayListOf(),
    var filteredQuestionsType: SmartConsoPreferencesFilterQuestionsType = SmartConsoPreferencesFilterQuestionsType.ALL,
) : Parcelable

@Parcelize
@Keep
enum class SmartConsoPreferencesFilterOrientation : Parcelable {
    HORIZONTAL,
    VERTICAL,
}

@Parcelize
@Keep
enum class SmartConsoPreferencesFilterQuestionsType : Parcelable {
    ALL,
    ANSWERED,
    UNANSWERED,
}
