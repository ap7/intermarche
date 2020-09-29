package com.intermarche.moninter.domain.smartconso

import android.os.Parcelable
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import kotlinx.android.parcel.Parcelize

@Parcelize
data class SmartConsoPreferences(
        val questionnaireId: Int,
        val answers: List<SmartConsoPreferencesAnsweredValue>? = emptyList()
):Parcelable

