package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ScoreLevel(val color: String?, val labelHeader: String?, val labelDescription: String?, val key: String?) : Parcelable
data class ScoreLevelsContainer(val levels: List<ScoreLevel> = emptyList())