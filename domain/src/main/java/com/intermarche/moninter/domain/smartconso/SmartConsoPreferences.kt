package com.intermarche.moninter.domain.smartconso

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class SmartConsoPreferences(
    val questionnaireId: Int,
    val answers: List<SmartConsoPreferencesAnsweredValue>? = emptyList(),
) : Parcelable
