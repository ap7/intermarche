package com.intermarche.moninter.domain.product

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ScoreLevel(val color: String?, val labelHeader: String?, val labelDescription: String?, val key: String?, val min: Int?, val max: Int?) : Parcelable

@Parcelize
data class ScoreNutritionLevel(val key: String?, val color: String?, val labelHeader: String?, val labelDescription: String?) : Parcelable
data class ScoreAdditiveLevel(val key: String?, val color: String?, val labelHeader: String?, val labelDescription: String?, val labelHeaderPlural: String?)

data class ScoreLevelsContainer(val levels: List<ScoreLevel> = emptyList(), @SerializedName("chips") val nutritionLevels: List<ScoreNutritionLevel> = emptyList(), @SerializedName("additiveLevels") val additiveLevel: List<ScoreAdditiveLevel> = emptyList())
